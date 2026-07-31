package com.loopsai.chatexample.data

import androidx.compose.runtime.mutableStateListOf
import org.json.JSONObject

/**
 * Captured analytics events for the in-app debug panel (Profile → Captured
 * events + the overlay). Process singleton so both the chat activity (SDK
 * bridge events) and the store UI (commerce events) feed the same list. Mirror
 * of the iOS `AnalyticsLog`.
 */
object AnalyticsLog {
    val events = mutableStateListOf<JSONObject>()

    val count: Int get() = events.size

    /** Newest first. */
    fun record(payload: JSONObject) {
        events.add(0, payload)
    }

    fun clear() {
        events.clear()
    }
}
