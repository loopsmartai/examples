package com.loopsai.chatexample.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.loopsai.chat.LoopsAIChat
import com.loopsai.chatexample.analytics.GoogleAnalyticsForwarder
import com.loopsai.chatexample.chat.LoopsConfig
import com.loopsai.chatexample.model.Product
import org.json.JSONArray
import org.json.JSONObject

/**
 * App-wide demo state: environment, locale, user context, and commerce
 * analytics. Process singleton, Compose-observable. Mirror of the iOS
 * `AppState`.
 */
object AppState {
    enum class Env(val title: String) {
        PRODUCTION("Production"),
        CUSTOM("Custom host");

        val subtitle: String
            get() = when (this) {
                PRODUCTION -> "chat.loopsai.com"
                CUSTOM -> LoopsConfig.chatHostUrl ?: "—"
            }
    }

    var environment by mutableStateOf(if (LoopsConfig.chatHostUrl != null) Env.CUSTOM else Env.PRODUCTION)
    var locale by mutableStateOf("en")
    var chatOpenedOnce by mutableStateOf(false)
    var showAnalyticsOverlay by mutableStateOf(false)
    var pendingProductCode by mutableStateOf<String?>(null)

    var userId by mutableStateOf("")
    var firstName by mutableStateOf("")
    var email by mutableStateOf("")

    val localeOptions = listOf("en", "tr")

    /** `userContext` payload, or `null` when nothing is set. */
    val userContext: Map<String, String>?
        get() {
            val context = buildMap {
                if (userId.isNotBlank()) put("userId", userId)
                if (firstName.isNotBlank()) put("firstName", firstName)
                if (email.isNotBlank()) put("email", email)
            }
            return context.ifEmpty { null }
        }

    /**
     * Wipe all demo + SDK data: clears the bag, captured events, user context,
     * and resets the SDK (warm WebViews, native session, web-runtime data).
     */
    fun resetAllData(context: Context) {
        userId = ""
        firstName = ""
        email = ""
        showAnalyticsOverlay = false
        AnalyticsLog.clear()
        Bag.clear()
        LoopsAIChat.resetAllData(context)
    }

    // MARK: - Commerce analytics (the app's own events; mirrors the web dispatcher)

    fun track(context: Context, event: String, params: JSONObject) {
        params.put("event", event)
        params.put("channel", "android")
        params.put("schema_version", "1.0")
        params.put("loops_agent_id", LoopsConfig.AGENT_ID)
        AnalyticsLog.record(params)
        GoogleAnalyticsForwarder.forwardRaw(context, event, params)
    }

    fun trackAddToCart(context: Context, product: Product, size: String?) =
        track(context, "add_to_cart", ecommerce(listOf(item(product, size, 1)), product.price))

    fun trackBeginCheckout(context: Context, lines: List<Bag.Line>, total: Double) =
        track(context, "begin_checkout", ecommerce(lines.map { item(it.product, it.size, it.quantity) }, total))

    fun trackPurchase(context: Context, lines: List<Bag.Line>, total: Double, transactionId: String) {
        val params = ecommerce(lines.map { item(it.product, it.size, it.quantity) }, total)
        params.put("transaction_id", transactionId)
        track(context, "purchase", params)
    }

    private fun item(product: Product, size: String?, quantity: Int): JSONObject {
        val dict = JSONObject()
            .put("item_id", product.code)
            .put("item_name", product.name)
            .put("item_category", product.category.raw)
            .put("price", product.price.toInt())
            .put("quantity", quantity)
        if (size != null) dict.put("item_variant", size)
        return dict
    }

    private fun ecommerce(items: List<JSONObject>, value: Double): JSONObject {
        val itemsArray = JSONArray().apply { items.forEach { put(it) } }
        return JSONObject()
            .put("currency", "TRY")
            .put("value", value.toInt())
            .put("ecommerce", JSONObject().put("items", itemsArray))
    }
}
