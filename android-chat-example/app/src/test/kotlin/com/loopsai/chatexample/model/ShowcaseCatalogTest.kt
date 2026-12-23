package com.loopsai.chatexample.model

import com.loopsai.chat.LoopsCartOperation
import com.loopsai.chat.LoopsCartRequest
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.chat.ShowcaseCartAdapter
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ShowcaseCatalogTest {

    private val catalog: List<Product> by lazy {
        val arr = JSONArray(File("src/main/assets/catalog/catalog.json").readText())
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val imagesArr = o.optJSONArray("images")
            Product(
                code = o.getString("code"),
                name = o.getString("name"),
                brand = o.getString("brand"),
                category = Product.Category.from(o.getString("category")),
                gender = Product.Gender.from(o.getString("gender")),
                baseImageUrl = o.getString("baseImageUrl"),
                images = if (imagesArr != null) (0 until imagesArr.length()).map { imagesArr.getString(it) } else emptyList(),
                price = o.getDouble("price"),
                currency = o.getString("currency")
            )
        }
    }

    @Test
    fun `catalog parses all 56 products`() {
        assertEquals(56, catalog.size)
    }

    @Test
    fun `every product has required AURA fields`() {
        catalog.forEach { product ->
            assertTrue(product.code.isNotEmpty())
            assertTrue(product.name.isNotEmpty())
            assertEquals("AURA", product.brand)
            assertTrue(product.price > 0)
            assertEquals("TRY", product.currency)
            assertNotNull(product.baseImageUrl)
            assertTrue(product.baseImageUrl.startsWith("/"))
        }
    }

    @Test
    fun `every product has a bundled image asset`() {
        catalog.forEach { product ->
            assertTrue(
                "missing bundled image for ${product.code}",
                File("src/main/assets/catalog/images/${product.code}.jpg").exists()
            )
        }
    }

    @Test
    fun `adapter resolves exact code and size variant for linen shirt`() {
        val adapter = newAdapter()
        var resultCode = 0
        var categorySeen: String? = null
        var currencySeen: String? = null
        adapter.onCartRequest(request("addToCart", "AURA-TOP-F01", 1)) { result ->
            assertTrue(result.success)
            val item = result.cart!!.items.first { it.productCode == "AURA-TOP-F01" }
            assertEquals("Linen Shirt", item.name)
            assertEquals(899.0, item.unitPrice!!, 0.001)
            assertTrue(item.imageUrl!!.startsWith("https://"))
            categorySeen = item.category
            currencySeen = item.currency
            resultCode++
        }
        assertEquals(1, resultCode)
        assertEquals("top", categorySeen)
        assertEquals("TRY", currencySeen)

        adapter.onCartRequest(request("addToCart", "AURA-TOP-F01-M", 1)) { result ->
            assertTrue(result.success)
            val item = result.cart!!.items.first { it.productCode == "AURA-TOP-F01-M" }
            assertEquals("M", item.size)
            assertTrue(item.imageUrl!!.startsWith("https://"))
            resultCode++
        }
        assertEquals(2, resultCode)
    }

    @Test
    fun `adapter resolves linen trousers variants`() {
        val adapter = newAdapter()
        var replies = 0
        adapter.onCartRequest(request("addToCart", "AURA-BOTTOM-M03", 2)) { result ->
            assertTrue(result.success)
            val item = result.cart!!.items.first { it.productCode == "AURA-BOTTOM-M03" }
            assertEquals("Linen Trousers", item.name)
            assertEquals(1090.0, item.unitPrice!!, 0.001)
            assertEquals("bottom", item.category)
            assertEquals(2, item.quantity)
            replies++
        }
        adapter.onCartRequest(request("addToCart", "AURA-BOTTOM-M03-M", 1)) { result ->
            assertTrue(result.success)
            assertTrue(result.cart!!.items.any { it.productCode == "AURA-BOTTOM-M03-M" && it.size == "M" })
            replies++
        }
        adapter.onCartRequest(request("updateQuantity", "AURA-BOTTOM-M03-M", 3)) { result ->
            assertTrue(result.success)
            assertEquals(3, result.cart!!.items.first { it.productCode == "AURA-BOTTOM-M03-M" }.quantity)
            replies++
        }
        assertEquals(3, replies)
    }

    @Test
    fun `checkout url matcher accepts exact checkout url`() {
        assertTrue(com.loopsai.chatexample.chat.ShowcaseCheckoutRouter.isCheckoutUrl("https://aura.loopsai.demo/checkout"))
    }

    @Test
    fun `checkout url matcher accepts trailing slash`() {
        assertTrue(com.loopsai.chatexample.chat.ShowcaseCheckoutRouter.isCheckoutUrl("https://aura.loopsai.demo/checkout/"))
    }

    @Test
    fun `checkout url matcher rejects other urls`() {
        assertTrue(!com.loopsai.chatexample.chat.ShowcaseCheckoutRouter.isCheckoutUrl("https://aura.loopsai.demo/cart"))
        assertTrue(!com.loopsai.chatexample.chat.ShowcaseCheckoutRouter.isCheckoutUrl("https://example.com/checkout"))
    }

    private fun newAdapter(): ShowcaseCartAdapter {
        val lines = mutableListOf<Bag.Line>()
        return ShowcaseCartAdapter(catalog, bagLines = lines) { block -> block() }
    }

    private fun request(operation: String, productCode: String, quantity: Int): LoopsCartRequest {
        return LoopsCartRequest(
            requestId = "test-${System.nanoTime()}",
            operation = LoopsCartOperation.entries.first { it.raw == operation },
            productCode = productCode,
            quantity = quantity
        )
    }
}
