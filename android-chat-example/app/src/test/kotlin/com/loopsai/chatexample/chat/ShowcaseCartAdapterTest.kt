package com.loopsai.chatexample.chat

import com.loopsai.chat.LoopsCartOperation
import com.loopsai.chat.LoopsCartReason
import com.loopsai.chat.LoopsCartRequest
import com.loopsai.chat.LoopsCartResult
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ShowcaseCartAdapterTest {

    private val sample = Product(
        code = "AURA-TOP-F01",
        name = "Linen Shirt",
        brand = "AURA",
        category = Product.Category.TOP,
        gender = Product.Gender.FEMALE,
        baseImageUrl = "/catalog/images/AURA-TOP-F01.jpg",
        images = listOf("/catalog/images/AURA-TOP-F01.jpg"),
        price = 899.0,
        currency = "TRY"
    )

    private lateinit var bagLines: MutableList<Bag.Line>
    private lateinit var adapter: ShowcaseCartAdapter

    @Before
    fun setUp() {
        bagLines = mutableListOf()
        adapter = ShowcaseCartAdapter(listOf(sample), bagLines = bagLines, mainPoster = { it() })
    }

    private fun run(request: LoopsCartRequest): LoopsCartResult {
        var result: LoopsCartResult? = null
        adapter.onCartRequest(request) { result = it }
        assertNotNull(result)
        return result!!
    }

    @Test
    fun `getCart returns an empty snapshot initially`() {
        val result = run(LoopsCartRequest("r1", LoopsCartOperation.GET_CART))
        assertTrue(result.success)
        assertEquals(0, result.cart?.items?.size)
        assertEquals(0, result.cart?.itemCount)
        assertEquals("https://aura.loopsai.demo/checkout", result.cart?.checkoutUrl)
    }

    @Test
    fun `addToCart adds units for the exact product code`() {
        val result = run(LoopsCartRequest("r2", LoopsCartOperation.ADD_TO_CART, sample.code, 2))
        assertTrue(result.success)
        assertEquals(1, bagLines.size)
        assertEquals(2, bagLines[0].quantity)
        val item = result.cart?.items?.first()
        assertEquals(sample.code, item?.productCode)
        assertEquals(2, item?.quantity)
        assertEquals(sample.price, item?.unitPrice)
        assertEquals(sample.price * 2, item?.lineTotal)
        assertEquals(sample.name, item?.name)
        assertEquals(sample.brand, item?.brand)
        assertEquals(2, result.cart?.itemCount)
    }

    @Test
    fun `cart items expose an absolute https imageUrl`() {
        val result = run(LoopsCartRequest("r3", LoopsCartOperation.ADD_TO_CART, sample.code, 1))
        val item = result.cart?.items?.first()
        assertEquals(
            "https://loopsai-b2c-showcase--test-loop-smart-ai.europe-west4.hosted.app/catalog/images/AURA-TOP-F01.jpg",
            item?.imageUrl
        )
        assertTrue(item?.imageUrl?.startsWith("https://") == true)
    }

    @Test
    fun `sized variants expose the base product imageUrl`() {
        val result = run(LoopsCartRequest("r3b", LoopsCartOperation.ADD_TO_CART, "${sample.code}-M", 1))
        assertTrue(result.success)
        val item = result.cart?.items?.first()
        assertEquals("${sample.code}-M", item?.productCode)
        assertEquals(
            "https://loopsai-b2c-showcase--test-loop-smart-ai.europe-west4.hosted.app/catalog/images/AURA-TOP-F01.jpg",
            item?.imageUrl
        )
    }

    @Test
    fun `resolveImageUrl keeps absolute urls unchanged`() {
        val absolute = sample.copy(baseImageUrl = "https://cdn.example.com/x.jpg")
        assertEquals("https://cdn.example.com/x.jpg", ShowcaseCartAdapter.resolveImageUrl(absolute))
    }

    @Test
    fun `resolveImageUrl falls back for unexpected relative values`() {
        val odd = sample.copy(baseImageUrl = "images/x.jpg")
        assertEquals(
            "https://loopsai-b2c-showcase--test-loop-smart-ai.europe-west4.hosted.app/catalog/images/AURA-TOP-F01.jpg",
            ShowcaseCartAdapter.resolveImageUrl(odd)
        )
    }

    @Test
    fun `addToCart resolves a code dash size variant`() {
        val result = run(LoopsCartRequest("r4", LoopsCartOperation.ADD_TO_CART, "${sample.code}-M", 1))
        assertTrue(result.success)
        assertEquals("M", bagLines[0].size)
        val item = result.cart?.items?.first()
        assertEquals("${sample.code}-M", item?.productCode)
        assertEquals("M", item?.size)
    }

    @Test
    fun `variant sizes are separate lines`() {
        run(LoopsCartRequest("r5", LoopsCartOperation.ADD_TO_CART, "${sample.code}-M", 1))
        run(LoopsCartRequest("r6", LoopsCartOperation.ADD_TO_CART, "${sample.code}-L", 1))
        assertEquals(2, bagLines.size)
    }

    @Test
    fun `addToCart accumulates quantity on the same variant`() {
        run(LoopsCartRequest("r7", LoopsCartOperation.ADD_TO_CART, "${sample.code}-M", 1))
        run(LoopsCartRequest("r8", LoopsCartOperation.ADD_TO_CART, "${sample.code}-M", 2))
        assertEquals(1, bagLines.size)
        assertEquals(3, bagLines[0].quantity)
    }

    @Test
    fun `addToCart rejects an unknown product code`() {
        val result = run(LoopsCartRequest("r9", LoopsCartOperation.ADD_TO_CART, "NOPE-1", 1))
        assertFalse(result.success)
        assertEquals(LoopsCartReason.INVALID_VARIANT, result.reason)
        assertTrue(bagLines.isEmpty())
    }

    @Test
    fun `addToCart rejects zero quantity`() {
        val result = run(LoopsCartRequest("r10", LoopsCartOperation.ADD_TO_CART, sample.code, 0))
        assertFalse(result.success)
        assertEquals(LoopsCartReason.INVALID_QUANTITY, result.reason)
    }

    @Test
    fun `addToCart enforces the max quantity cap`() {
        run(LoopsCartRequest("r11", LoopsCartOperation.ADD_TO_CART, sample.code, 8))
        val result = run(LoopsCartRequest("r12", LoopsCartOperation.ADD_TO_CART, sample.code, 3))
        assertFalse(result.success)
        assertEquals(LoopsCartReason.MAX_QUANTITY, result.reason)
        assertEquals(8, bagLines[0].quantity)
    }

    @Test
    fun `updateQuantity sets the line quantity`() {
        run(LoopsCartRequest("r13", LoopsCartOperation.ADD_TO_CART, "${sample.code}-M", 2))
        val result = run(LoopsCartRequest("r14", LoopsCartOperation.UPDATE_QUANTITY, "${sample.code}-M", 5))
        assertTrue(result.success)
        assertEquals(5, bagLines[0].quantity)
    }

    @Test
    fun `updateQuantity rejects missing quantity`() {
        run(LoopsCartRequest("r15", LoopsCartOperation.ADD_TO_CART, sample.code, 1))
        val result = run(LoopsCartRequest("r16", LoopsCartOperation.UPDATE_QUANTITY, sample.code, null))
        assertFalse(result.success)
        assertEquals(LoopsCartReason.INVALID_QUANTITY, result.reason)
    }

    @Test
    fun `updateQuantity enforces the max quantity cap`() {
        run(LoopsCartRequest("r17", LoopsCartOperation.ADD_TO_CART, sample.code, 1))
        val result = run(LoopsCartRequest("r18", LoopsCartOperation.UPDATE_QUANTITY, sample.code, 11))
        assertFalse(result.success)
        assertEquals(LoopsCartReason.MAX_QUANTITY, result.reason)
    }

    @Test
    fun `updateQuantity rejects a variant not in the bag`() {
        val result = run(LoopsCartRequest("r19", LoopsCartOperation.UPDATE_QUANTITY, sample.code, 2))
        assertFalse(result.success)
        assertEquals(LoopsCartReason.INVALID_VARIANT, result.reason)
    }

    @Test
    fun `removeFromCart drops the matching line`() {
        run(LoopsCartRequest("r20", LoopsCartOperation.ADD_TO_CART, "${sample.code}-M", 1))
        run(LoopsCartRequest("r21", LoopsCartOperation.ADD_TO_CART, "${sample.code}-L", 1))
        val result = run(LoopsCartRequest("r22", LoopsCartOperation.REMOVE_FROM_CART, "${sample.code}-M"))
        assertTrue(result.success)
        assertEquals(1, bagLines.size)
        assertEquals("L", bagLines[0].size)
        assertEquals(1, result.cart?.items?.size)
    }

    @Test
    fun `removeFromCart rejects an unknown product code`() {
        val result = run(LoopsCartRequest("r23", LoopsCartOperation.REMOVE_FROM_CART, "NOPE-1"))
        assertFalse(result.success)
        assertEquals(LoopsCartReason.INVALID_VARIANT, result.reason)
    }

    @Test
    fun `snapshot totals reflect the bag`() {
        run(LoopsCartRequest("r24", LoopsCartOperation.ADD_TO_CART, sample.code, 3))
        val result = run(LoopsCartRequest("r25", LoopsCartOperation.GET_CART))
        assertEquals(3, result.cart?.itemCount)
        assertEquals(sample.price * 3, result.cart?.subtotal)
        assertEquals(sample.price * 3, result.cart?.total)
    }

    @Test
    fun `snapshot adds standard shipping fee below free shipping threshold`() {
        run(LoopsCartRequest("r26", LoopsCartOperation.ADD_TO_CART, sample.code, 1))
        val snap = adapter.snapshot()
        assertEquals(sample.price, snap.subtotal)
        assertEquals(sample.price + Bag.STANDARD_SHIPPING_FEE, snap.total)
    }

    @Test
    fun `outOfStock scenario returns OUT_OF_STOCK on addToCart`() {
        val oosAdapter = ShowcaseCartAdapter(
            listOf(sample),
            bagLines = bagLines,
            scenarioProvider = { AppState.CartScenario.OUT_OF_STOCK },
            mainPoster = { it() }
        )
        var result: LoopsCartResult? = null
        oosAdapter.onCartRequest(LoopsCartRequest("r27", LoopsCartOperation.ADD_TO_CART, sample.code, 1)) { result = it }
        assertFalse(result!!.success)
        assertEquals(LoopsCartReason.OUT_OF_STOCK, result!!.reason)
    }

    @Test
    fun `lowStockCap scenario enforces max quantity of 2`() {
        val capAdapter = ShowcaseCartAdapter(
            listOf(sample),
            bagLines = bagLines,
            scenarioProvider = { AppState.CartScenario.LOW_STOCK_CAP },
            mainPoster = { it() }
        )
        var ok: LoopsCartResult? = null
        var blocked: LoopsCartResult? = null
        capAdapter.onCartRequest(LoopsCartRequest("r28", LoopsCartOperation.ADD_TO_CART, sample.code, 2)) { ok = it }
        capAdapter.onCartRequest(LoopsCartRequest("r29", LoopsCartOperation.ADD_TO_CART, sample.code, 1)) { blocked = it }
        assertTrue(ok!!.success)
        assertFalse(blocked!!.success)
        assertEquals(LoopsCartReason.MAX_QUANTITY, blocked!!.reason)
    }

    @Test
    fun `productUnavailable scenario returns PRODUCT_NOT_AVAILABLE on addToCart`() {
        val unavailableAdapter = ShowcaseCartAdapter(
            listOf(sample),
            bagLines = bagLines,
            scenarioProvider = { AppState.CartScenario.PRODUCT_UNAVAILABLE },
            mainPoster = { it() }
        )
        var result: LoopsCartResult? = null
        unavailableAdapter.onCartRequest(LoopsCartRequest("r30", LoopsCartOperation.ADD_TO_CART, sample.code, 1)) { result = it }
        assertFalse(result!!.success)
        assertEquals(LoopsCartReason.PRODUCT_NOT_AVAILABLE, result!!.reason)
    }
}
