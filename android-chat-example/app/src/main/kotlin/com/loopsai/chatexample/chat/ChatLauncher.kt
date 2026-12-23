package com.loopsai.chatexample.chat

import android.content.Context
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.ChatConfigOverrides
import com.loopsai.chatexample.data.ChatPresentation

/**
 * Single entry point the store UI uses to present the SDK chat. Marks the chat as
 * opened (so the persistent FAB can appear) and launches [ChatActivity].
 */
fun launchChat(
    context: Context,
    intent: ChatIntent,
    seedProduct: Map<String, String>? = null,
    entryPoint: String? = null,
    presentation: ChatPresentation? = null,
    overrides: ChatConfigOverrides = ChatConfigOverrides()
) {
    AppState.chatOpenedOnce = true
    val style = presentation ?: AppState.presentation
    context.startActivity(ChatActivity.newIntent(context, intent, seedProduct, entryPoint, style, overrides))
}
