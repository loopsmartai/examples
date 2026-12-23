package com.loopsai.chatexample.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.loopsai.chat.LoopsAnalyticsEvent
import org.json.JSONObject

object GoogleAnalyticsForwarder {

    private const val KEY_EVENT = "event"
    private const val KEY_ECOMMERCE = "ecommerce"
    private const val KEY_ITEMS = "items"
    private const val KEY_SCHEMA_VERSION = "schema_version"

    fun forward(context: Context, event: LoopsAnalyticsEvent) {
        if (FirebaseApp.getApps(context).isEmpty()) return
        FirebaseAnalytics.getInstance(context.applicationContext)
            .logEvent(event.event, ga4Parameters(event.payload))
    }

    /**
     * Forward the app's own commerce events (add_to_cart / begin_checkout /
     * purchase). The Android SDK's [LoopsAnalyticsEvent] has an internal
     * constructor, so the host cannot build one — it maps the raw canonical
     * payload to GA4 directly here (same mapping as [forward]).
     */
    fun forwardRaw(context: Context, eventName: String, payload: JSONObject) {
        if (FirebaseApp.getApps(context).isEmpty()) return
        FirebaseAnalytics.getInstance(context.applicationContext)
            .logEvent(eventName, ga4Parameters(payload))
    }

    private fun ga4Parameters(payload: JSONObject): Bundle {
        val bundle = Bundle()
        payload.keys().forEach { key ->
            if (key == KEY_EVENT || key == KEY_ECOMMERCE || key == KEY_SCHEMA_VERSION) return@forEach
            putScalar(bundle, key, payload.opt(key))
        }
        payload.optJSONObject(KEY_ECOMMERCE)?.let { ecommerce ->
            ecommerce.keys().forEach { key ->
                if (!payload.has(key) && key != KEY_EVENT && key != KEY_SCHEMA_VERSION && key != KEY_ECOMMERCE && key != KEY_ITEMS) {
                    putScalar(bundle, key, ecommerce.opt(key))
                }
            }
            ecommerce.optJSONArray(KEY_ITEMS)?.let { items ->
                val list = ArrayList<Bundle>(items.length())
                for (index in 0 until items.length()) {
                    (items.opt(index) as? JSONObject)?.let { list.add(itemBundle(it)) }
                }
                bundle.putParcelableArrayList(FirebaseAnalytics.Param.ITEMS, list)
            }
        }
        return bundle
    }

    private fun itemBundle(item: JSONObject): Bundle {
        val bundle = Bundle()
        item.keys().forEach { key -> putScalar(bundle, key, item.opt(key)) }
        return bundle
    }

    private fun putScalar(bundle: Bundle, key: String, value: Any?) {
        when (value) {
            is String -> bundle.putString(key, value)
            is Int -> bundle.putLong(key, value.toLong())
            is Long -> bundle.putLong(key, value)
            is Double -> bundle.putDouble(key, value)
            is Boolean -> bundle.putString(key, value.toString())
        }
    }
}
