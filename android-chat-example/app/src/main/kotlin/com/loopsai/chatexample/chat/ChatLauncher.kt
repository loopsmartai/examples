package com.loopsai.chatexample.chat

import android.content.Context
import android.content.ContextWrapper
import androidx.fragment.app.FragmentActivity
import com.loopsai.chatexample.data.AppState

/** How the store UI presents the SDK chat. */
enum class ChatPresentation { BOTTOM_SHEET, FULL_SCREEN }

/** Switch this to [ChatPresentation.FULL_SCREEN] to present [ChatActivity] instead. */
val CHAT_PRESENTATION = ChatPresentation.BOTTOM_SHEET

/**
 * Single entry point the store UI uses to present the SDK chat. Marks the chat as
 * opened (so the persistent FAB can appear) and presents it according to
 * [CHAT_PRESENTATION] — [ChatSheetFragment] or [ChatActivity].
 */
fun launchChat(context: Context, intent: ChatIntent, seedProduct: Map<String, String>? = null) {
    AppState.chatOpenedOnce = true
    val host = context.hostFragmentActivity()
    if (CHAT_PRESENTATION == ChatPresentation.BOTTOM_SHEET && host != null) {
        ChatSheetFragment.show(host, intent, seedProduct)
    } else {
        context.startActivity(ChatActivity.newIntent(context, intent, seedProduct))
    }
}

private fun Context.hostFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.hostFragmentActivity()
    else -> null
}
