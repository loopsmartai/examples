package com.loopsai.chatexample.chat

/**
 * What to trigger once the chat bridge is ready. The SDK is presented the same
 * way for every action; only the post-`onReady` call differs. Mirror of the iOS
 * `ChatIntent`.
 */
sealed interface ChatIntent {
    /** Just open the assistant (FAB / "Ask AI" / "Open assistant"). */
    data object Open : ChatIntent

    /** Trigger size guidance (SDK `suggestSize`). */
    data object SuggestSize : ChatIntent

    /** Trigger virtual try-on for a product (SDK `startVirtualTryOn`). */
    data class VirtualTryOn(val product: Map<String, String>) : ChatIntent

    /** AI product search for a query (SDK `sendMessage`). */
    data class Search(val query: String) : ChatIntent

    /** Open with the product as context so the user can ask about it. */
    data class AskAboutProduct(val product: Map<String, String>) : ChatIntent

    /** "Ask AI" search is a fresh context; the rest resume the last conversation. */
    val startsFresh: Boolean get() = this is Search
}
