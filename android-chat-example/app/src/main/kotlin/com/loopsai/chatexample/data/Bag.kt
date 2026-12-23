package com.loopsai.chatexample.data

import androidx.compose.runtime.mutableStateListOf
import com.loopsai.chatexample.model.Product

/**
 * A local-only demo cart (no checkout / payments). Process singleton backed by a
 * Compose snapshot list so any screen observes changes. Mirror of the iOS
 * `BagStore`.
 */
object Bag {
    const val FREE_SHIPPING_THRESHOLD = 2000.0
    const val STANDARD_SHIPPING_FEE = 79.90

    data class Line(val product: Product, val size: String?, val quantity: Int) {
        val id: String get() = product.code + (size ?: "")
    }

    val lines = mutableStateListOf<Line>()
    private val listeners = mutableListOf<() -> Unit>()

    val count: Int get() = lines.sumOf { it.quantity }
    val subtotal: Double get() = lines.sumOf { it.product.price * it.quantity }
    val isEmpty: Boolean get() = lines.isEmpty()
    val currency: String get() = lines.firstOrNull()?.product?.currency ?: "TRY"

    val shippingFee: Double
        get() = if (lines.isEmpty() || subtotal >= FREE_SHIPPING_THRESHOLD) 0.0 else STANDARD_SHIPPING_FEE

    val total: Double get() = subtotal + shippingFee

    val remainingForFreeShipping: Double
        get() = (FREE_SHIPPING_THRESHOLD - subtotal).coerceAtLeast(0.0)

    val formattedSubtotal: String get() = formatAmount(subtotal)
    val formattedShipping: String get() = if (shippingFee == 0.0) "Free" else formatAmount(shippingFee)
    val formattedTotal: String get() = formatAmount(total)

    fun formatAmount(amount: Double): String {
        val rounded = if (amount % 1.0 == 0.0) "%,d".format(amount.toInt()) else "%,.2f".format(amount)
        return "$rounded $currency"
    }

    fun addListener(listener: () -> Unit) {
        if (!listeners.contains(listener)) listeners.add(listener)
    }

    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        listeners.toList().forEach { it() }
    }

    fun add(product: Product, size: String?) {
        val index = lines.indexOfFirst { it.product.code == product.code && it.size == size }
        if (index >= 0) {
            lines[index] = lines[index].copy(quantity = lines[index].quantity + 1)
        } else {
            lines.add(Line(product, size, 1))
        }
        notifyListeners()
    }

    fun remove(line: Line) {
        lines.removeAll { it.id == line.id }
        notifyListeners()
    }

    fun setQuantity(quantity: Int, line: Line) {
        val index = lines.indexOfFirst { it.id == line.id }
        if (index < 0) return
        if (quantity <= 0) lines.removeAt(index)
        else lines[index] = lines[index].copy(quantity = quantity)
        notifyListeners()
    }

    fun seedSampleItems() {
        val picks = Catalog.products.take(2)
        picks.forEachIndexed { idx, product ->
            val size = if (idx == 0) "M" else "L"
            if (lines.none { it.product.code == product.code && it.size == size }) {
                lines.add(Line(product, size, 1))
            }
        }
        notifyListeners()
    }

    fun clear() {
        lines.clear()
        notifyListeners()
    }
}
