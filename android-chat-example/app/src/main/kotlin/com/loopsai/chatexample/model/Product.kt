package com.loopsai.chatexample.model

/**
 * A catalog product, decoded from bundled `assets/catalog/catalog.json`.
 *
 * Each `code` is already the `productsV2` doc id + VTO `productCode`, so the
 * product is pre-registered on the Loops AI platform — pushing `code` to the
 * agent via the SDK context API is enough for VTO / size / recs / search to
 * resolve it. Mirror of the iOS `Product`.
 */
data class Product(
    val code: String,
    val name: String,
    val brand: String,
    val category: Category,
    val gender: Gender,
    val baseImageUrl: String,
    val images: List<String>,
    val price: Double,
    val currency: String
) {
    val id: String get() = code

    /** Bundled image, flattened into `assets/catalog/images/<code>.jpg`. */
    val imageAssetUri: String get() = "file:///android_asset/catalog/images/$code.jpg"

    /** Display price, e.g. `"899 TRY"` / `"1,290 TRY"`. Whole-number TRY. */
    val formattedPrice: String get() = "${"%,d".format(price.toInt())} $currency"

    /** Context payload pushed to the agent via the SDK (`productContext`). */
    val sdkProductContext: Map<String, String>
        get() = mapOf(
            "productCode" to code,
            "productName" to name,
            "category" to category.raw,
            "price" to price.toInt().toString(),
            "currency" to currency,
            "image" to baseImageUrl
        )

    enum class Category(val raw: String, val title: String) {
        TOP("top", "Tops"),
        BOTTOM("bottom", "Bottoms"),
        DRESS("dress", "Dresses"),
        OUTERWEAR("outerwear", "Outerwear"),
        SHOES("shoes", "Shoes"),
        ACCESSORY("accessory", "Accessories");

        companion object {
            fun from(raw: String): Category = entries.firstOrNull { it.raw == raw } ?: TOP
        }
    }

    enum class Gender(val raw: String, val title: String) {
        FEMALE("female", "Women"),
        MALE("male", "Men"),
        UNISEX("unisex", "Unisex");

        companion object {
            fun from(raw: String): Gender = entries.firstOrNull { it.raw == raw } ?: UNISEX
        }
    }
}
