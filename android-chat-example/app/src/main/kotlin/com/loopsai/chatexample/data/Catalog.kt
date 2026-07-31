package com.loopsai.chatexample.data

import android.content.Context
import android.net.Uri
import com.loopsai.chatexample.model.Product
import org.json.JSONArray

/**
 * Loads and indexes the bundled AURA catalog from `assets/catalog/catalog.json`.
 * Process singleton so the store UI and the (separate-activity) chat share one
 * source of truth. Mirror of the iOS `CatalogStore`.
 */
object Catalog {
    var products: List<Product> = emptyList()
        private set
    var loadError: String? = null
        private set

    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        try {
            val json = context.assets.open("catalog/catalog.json")
                .bufferedReader().use { it.readText() }
            val arr = JSONArray(json)
            products = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val imagesArr = o.optJSONArray("images")
                val images = if (imagesArr != null) {
                    (0 until imagesArr.length()).map { imagesArr.getString(it) }
                } else emptyList()
                Product(
                    code = o.getString("code"),
                    name = o.getString("name"),
                    brand = o.getString("brand"),
                    category = Product.Category.from(o.getString("category")),
                    gender = Product.Gender.from(o.getString("gender")),
                    baseImageUrl = o.getString("baseImageUrl"),
                    images = images,
                    price = o.getDouble("price"),
                    currency = o.getString("currency")
                )
            }
            loaded = true
        } catch (e: Exception) {
            loadError = "Failed to load catalog: ${e.message}"
        }
    }

    fun products(gender: Product.Gender?, category: Product.Category? = null): List<Product> =
        products.filter { product ->
            val genderMatch = gender == null ||
                product.gender == gender ||
                product.gender == Product.Gender.UNISEX
            val categoryMatch = category == null || product.category == category
            genderMatch && categoryMatch
        }

    /** Ordered category sections that actually have items for the given gender. */
    fun sections(gender: Product.Gender?): List<Pair<Product.Category, List<Product>>> =
        Product.Category.entries.mapNotNull { category ->
            val items = products(gender, category)
            if (items.isEmpty()) null else category to items
        }

    fun product(code: String): Product? = products.firstOrNull { it.code == code }

    fun productCodeForUrl(url: String): String? {
        val segment = Uri.parse(url).lastPathSegment?.lowercase() ?: return null
        return products.firstOrNull {
            it.code.lowercase() == segment || slugify(it.name) == segment
        }?.code
    }

    /** Local fuzzy search over name / category / brand. */
    fun search(query: String): List<Product> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return products.filter {
            it.name.lowercase().contains(q) ||
                it.category.raw.contains(q) ||
                it.category.title.lowercase().contains(q) ||
                it.brand.lowercase().contains(q)
        }
    }

    /** "You may also like" — same category, different product. */
    fun related(product: Product, limit: Int = 6): List<Product> =
        products.filter { it.category == product.category && it.code != product.code }.take(limit)

    private val NON_SLUG_CHARS = Regex("[^a-z0-9]+")

    private fun slugify(name: String): String =
        name.lowercase().replace(NON_SLUG_CHARS, "-").trim('-')
}
