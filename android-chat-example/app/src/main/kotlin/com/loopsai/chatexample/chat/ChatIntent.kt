package com.loopsai.chatexample.chat

import com.loopsai.chat.LoopsProductQuestionSource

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

    /** AI product search for a query (SDK `openWithSearch`, products only). */
    data class Search(val query: String) : ChatIntent

    /** Quote the product above the input (SDK `quoteProduct`); no message is sent. */
    data class AskAboutProduct(val product: Map<String, String>) : ChatIntent

    data class AskProductQuestion(
        val question: String,
        val product: Map<String, String>,
        val source: LoopsProductQuestionSource = LoopsProductQuestionSource.PRESET
    ) : ChatIntent

    /** "Ask AI" search is a fresh context; the rest resume the last conversation. */
    val startsFresh: Boolean get() = this is Search

    val defaultEntryPoint: String
        get() = when (this) {
            Open -> "showcase_open"
            SuggestSize -> "showcase_pdp_size"
            is VirtualTryOn -> "showcase_pdp_vto"
            is Search -> "showcase_search"
            is AskAboutProduct -> "showcase_pdp_ask"
            is AskProductQuestion -> "showcase_pdp_question"
        }
}
