package com.loopsai.chatexample.chat

import com.loopsai.chat.LoopsEnvironment
import com.loopsai.chatexample.BuildConfig
import com.loopsai.chatexample.data.AppState

object LoopsConfig {
    const val PLACEHOLDER_AGENT_ID = "YOUR_AGENT_ID"

    val AGENT_ID: String = BuildConfig.LOOPS_AGENT_ID.trim().ifEmpty { PLACEHOLDER_AGENT_ID }

    val chatHostUrl: String? = BuildConfig.LOOPS_CHAT_HOST_URL.trim()
        .takeIf { it.startsWith("https://") || it.startsWith("http://") }

    fun environment(env: AppState.Env): LoopsEnvironment = when (env) {
        AppState.Env.PRODUCTION -> LoopsEnvironment.Production
        AppState.Env.CUSTOM -> chatHostUrl?.let { LoopsEnvironment.Custom(it) } ?: LoopsEnvironment.Production
    }
}
