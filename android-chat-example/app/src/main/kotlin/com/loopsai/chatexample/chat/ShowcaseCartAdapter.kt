package com.loopsai.chatexample.chat

import android.os.Handler
import android.os.Looper
import com.loopsai.chat.LoopsAICartHandler
import com.loopsai.chat.LoopsCartItem
import com.loopsai.chat.LoopsCartOperation
import com.loopsai.chat.LoopsCartReason
import com.loopsai.chat.LoopsCartRequest
import com.loopsai.chat.LoopsCartResult
import com.loopsai.chat.LoopsCartSnapshot
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.model.Product

class ShowcaseCartAdapter(
    private val catalog: List<Product> = Catalog.products,
    private val maxQuantityPerLine: Int = 10,
    private val bagLines: MutableList<Bag.Line> = Bag.lines,
    private val scenarioProvider: () -> AppState.CartScenario = { AppState.CartScenario.NORMAL },
    private val delayedPoster: (Long, () -> Unit) -> Unit = { delayMs, block ->
        Handler(Looper.getMainLooper()).postDelayed(block, delayMs)
    },
    private val mainPoster: (() -> Unit) -> Unit = { block ->
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            Handler(Looper.getMainLooper()).post(block)
        }
    }
) : LoopsAICartHandler {

    companion object {
        const val CHECKOUT_URL = "https://aura.loopsai.demo/checkout"
        const val CATALOG_BASE_URL = "https://loopsai-b2c-showcase--test-loop-smart-ai.europe-west4.hosted.app"

        fun resolveImageUrl(product: Product): String {
            val url = product.baseImageUrl
            return when {
                url.startsWith("http://") || url.startsWith("https://") -> url
                url.startsWith("/") -> CATALOG_BASE_URL + url
                else -> "$CATALOG_BASE_URL/catalog/images/${product.code}.jpg"
            }
        }
    }

    override fun onCartRequest(request: LoopsCartRequest, callback: (LoopsCartResult) -> Unit) {
        val scenario = scenarioProvider()
        if (scenario == AppState.CartScenario.SLOW_NETWORK && request.operation != LoopsCartOperation.GET_CART) {
            delayedPoster(1500L) {
                callback(handle(request, scenario))
            }
        } else {
            mainPoster {
                callback(handle(request, scenario))
            }
        }
    }

    private fun handle(request: LoopsCartRequest, scenario: AppState.CartScenario): LoopsCartResult {
        val effectiveCap = if (scenario == AppState.CartScenario.LOW_STOCK_CAP) {
            minOf(maxQuantityPerLine, 2)
        } else {
            maxQuantityPerLine
        }

        return when (request.operation) {
            LoopsCartOperation.GET_CART ->
                LoopsCartResult.success(request.requestId, snapshot())

            LoopsCartOperation.ADD_TO_CART -> {
                if (scenario == AppState.CartScenario.OUT_OF_STOCK) {
                    return LoopsCartResult.failure(request.requestId, LoopsCartReason.OUT_OF_STOCK)
                }
                if (scenario == AppState.CartScenario.PRODUCT_UNAVAILABLE) {
                    return LoopsCartResult.failure(request.requestId, LoopsCartReason.PRODUCT_NOT_AVAILABLE)
                }
                val resolved = resolve(request.productCode)
                    ?: return LoopsCartResult.failure(request.requestId, LoopsCartReason.INVALID_VARIANT)
                val quantity = request.quantity ?: 1
                if (quantity < 1) {
                    return LoopsCartResult.failure(request.requestId, LoopsCartReason.INVALID_QUANTITY)
                }
                val existing = lineQuantity(resolved)
                if (existing + quantity > effectiveCap) {
                    return LoopsCartResult.failure(request.requestId, LoopsCartReason.MAX_QUANTITY)
                }
                val index = bagLines.indexOfFirst { it.id == resolved.lineId }
                if (index >= 0) {
                    bagLines[index] = bagLines[index].copy(quantity = bagLines[index].quantity + quantity)
                } else {
                    bagLines.add(Bag.Line(resolved.product, resolved.size, quantity))
                }
                LoopsCartResult.success(request.requestId, snapshot())
            }

            LoopsCartOperation.UPDATE_QUANTITY -> {
                val resolved = resolve(request.productCode)
                    ?: return LoopsCartResult.failure(request.requestId, LoopsCartReason.INVALID_VARIANT)
                val quantity = request.quantity
                if (quantity == null || quantity < 1) {
                    return LoopsCartResult.failure(request.requestId, LoopsCartReason.INVALID_QUANTITY)
                }
                if (quantity > effectiveCap) {
                    return LoopsCartResult.failure(request.requestId, LoopsCartReason.MAX_QUANTITY)
                }
                val index = bagLines.indexOfFirst { it.id == resolved.lineId }
                if (index < 0) {
                    return LoopsCartResult.failure(request.requestId, LoopsCartReason.INVALID_VARIANT)
                }
                bagLines[index] = bagLines[index].copy(quantity = quantity)
                LoopsCartResult.success(request.requestId, snapshot())
            }

            LoopsCartOperation.REMOVE_FROM_CART -> {
                val resolved = resolve(request.productCode)
                    ?: return LoopsCartResult.failure(request.requestId, LoopsCartReason.INVALID_VARIANT)
                bagLines.removeAll { it.id == resolved.lineId }
                LoopsCartResult.success(request.requestId, snapshot())
            }
        }
    }

    class ResolvedVariant(val product: Product, val size: String?) {
        val lineId: String get() = product.code + (size ?: "")
    }

    private fun resolve(productCode: String?): ResolvedVariant? {
        if (productCode.isNullOrEmpty()) return null
        catalog.firstOrNull { it.code == productCode }?.let { return ResolvedVariant(it, null) }
        for (product in catalog) {
            val prefix = product.code + "-"
            if (productCode.startsWith(prefix)) {
                val size = productCode.removePrefix(prefix)
                if (size.isNotEmpty()) return ResolvedVariant(product, size)
            }
        }
        return null
    }

    private fun lineQuantity(resolved: ResolvedVariant): Int =
        bagLines.firstOrNull { it.id == resolved.lineId }?.quantity ?: 0

    fun snapshot(): LoopsCartSnapshot {
        val items = bagLines.map { line ->
            LoopsCartItem(
                productCode = line.size?.let { "${line.product.code}-$it" } ?: line.product.code,
                quantity = line.quantity,
                name = line.product.name,
                size = line.size,
                unitPrice = line.product.price,
                lineTotal = line.product.price * line.quantity,
                currency = line.product.currency,
                brand = line.product.brand,
                category = line.product.category.raw,
                imageUrl = resolveImageUrl(line.product)
            )
        }
        val subtotal = bagLines.sumOf { it.product.price * it.quantity }
        val shippingFee = if (bagLines.isEmpty() || subtotal >= Bag.FREE_SHIPPING_THRESHOLD) 0.0 else Bag.STANDARD_SHIPPING_FEE
        return LoopsCartSnapshot(
            items = items,
            itemCount = bagLines.sumOf { it.quantity },
            subtotal = subtotal,
            total = subtotal + shippingFee,
            currency = bagLines.firstOrNull()?.product?.currency ?: catalog.firstOrNull()?.currency ?: "TRY",
            checkoutUrl = CHECKOUT_URL
        )
    }
}
