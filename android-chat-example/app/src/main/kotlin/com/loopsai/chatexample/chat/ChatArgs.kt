package com.loopsai.chatexample.chat

import android.os.Bundle
import com.loopsai.chat.LoopsAIChatFragment

internal object ChatArgs {

    private const val EXTRA_ACTION = "action"
    private const val EXTRA_PRODUCT_CTX = "product_ctx"
    private const val EXTRA_QUERY = "query"
    private const val EXTRA_FRESH = "fresh"

    private const val ACTION_OPEN = "open"
    private const val ACTION_SUGGEST_SIZE = "suggest_size"
    private const val ACTION_VTO = "vto"
    private const val ACTION_SEARCH = "search"
    private const val ACTION_ASK = "ask"

    fun bundle(intent: ChatIntent, seedProduct: Map<String, String>? = null): Bundle {
        val productCtx: HashMap<String, String>? = when (intent) {
            is ChatIntent.VirtualTryOn -> HashMap(intent.product)
            is ChatIntent.AskAboutProduct -> HashMap(intent.product)
            else -> seedProduct?.let { HashMap(it) }
        }
        val action = when (intent) {
            ChatIntent.Open -> ACTION_OPEN
            ChatIntent.SuggestSize -> ACTION_SUGGEST_SIZE
            is ChatIntent.VirtualTryOn -> ACTION_VTO
            is ChatIntent.Search -> ACTION_SEARCH
            is ChatIntent.AskAboutProduct -> ACTION_ASK
        }
        return Bundle().apply {
            putString(EXTRA_ACTION, action)
            putBoolean(EXTRA_FRESH, intent.startsFresh)
            if (productCtx != null) putSerializable(EXTRA_PRODUCT_CTX, productCtx)
            if (intent is ChatIntent.Search) putString(EXTRA_QUERY, intent.query)
        }
    }

    @Suppress("UNCHECKED_CAST", "DEPRECATION")
    fun productContext(args: Bundle?): Map<String, String>? =
        args?.getSerializable(EXTRA_PRODUCT_CTX) as? HashMap<String, String>

    fun startsFresh(args: Bundle?): Boolean = args?.getBoolean(EXTRA_FRESH, false) ?: false

    fun fire(args: Bundle?, fragment: LoopsAIChatFragment) {
        if (args == null) return
        when (args.getString(EXTRA_ACTION)) {
            ACTION_SUGGEST_SIZE -> fragment.suggestSize()
            ACTION_VTO -> productContext(args)?.let { fragment.startVirtualTryOn(it) }
            ACTION_SEARCH -> args.getString(EXTRA_QUERY)?.let { fragment.openWithSearch(it, productsOnly = true) }
            ACTION_ASK -> productContext(args)?.let { fragment.quoteProduct(it) }
            // ACTION_OPEN: just open with context already applied.
        }
    }
}
