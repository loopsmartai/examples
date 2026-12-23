package com.loopsai.chatexample.chat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.loopsai.chat.LoopsAIChat
import com.loopsai.chat.LoopsAIChatConfig
import com.loopsai.chat.LoopsAIChatContext
import com.loopsai.chat.LoopsAIChatFragment
import com.loopsai.chat.LoopsAIChatListener
import com.loopsai.chat.LoopsAnalyticsEvent
import com.loopsai.chat.LoopsHeaderAction
import com.loopsai.chat.LoopsHeaderLayout
import com.loopsai.chat.LoopsProductQuestion
import com.loopsai.chat.LoopsProductQuestionSource
import com.loopsai.chatexample.R
import com.loopsai.chatexample.analytics.GoogleAnalyticsForwarder
import com.loopsai.chatexample.components.AnalyticsOverlay
import com.loopsai.chatexample.data.AnalyticsLog
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.data.ChatConfigOverrides
import com.loopsai.chatexample.data.ChatPresentation
import com.loopsai.chatexample.ui.theme.ChatExampleTheme

/**
 * Hosts the Loops AI SDK chat and drives it from a [ChatIntent]: builds the
 * config from [AppState] + [LoopsConfig], re-applies context once the bridge is
 * ready, fires the intent once, and forwards canonical analytics events to the
 * debug log + Google Analytics. The Android mirror of the iOS `LoopsChatContainer`.
 */
open class ChatActivity : AppCompatActivity(), LoopsAIChatListener {

    companion object {
        private const val EXTRA_ACTION = "action"
        private const val EXTRA_PRODUCT_CTX = "product_ctx"
        private const val EXTRA_QUERY = "query"
        private const val EXTRA_FRESH = "fresh"
        private const val EXTRA_ENTRY_POINT = "entry_point"
        private const val EXTRA_QUESTION = "question"
        private const val EXTRA_QUESTION_SOURCE = "question_source"
        private const val EXTRA_SHOW_CLOSE = "show_close"
        private const val EXTRA_SLOT_WIDTH = "slot_width"
        private const val EXTRA_LAYOUT_LEFT = "layout_left"
        private const val EXTRA_LAYOUT_RIGHT = "layout_right"
        private const val EXTRA_AGENT_PATH = "agent_path"

        private const val ACTION_OPEN = "open"
        private const val ACTION_SUGGEST_SIZE = "suggest_size"
        private const val ACTION_VTO = "vto"
        private const val ACTION_SEARCH = "search"
        private const val ACTION_ASK = "ask"
        private const val ACTION_PRODUCT_QUESTION = "product_question"
        private const val FRAGMENT_TAG = "loopsai_chat"

        /**
         * Build a launch intent for a [ChatIntent]. [seedProduct] seeds the current
         * product as context for entry points (e.g. the PDP FAB) whose intent does
         * not itself carry a product.
         */
        fun newIntent(
            context: Context,
            intent: ChatIntent,
            seedProduct: Map<String, String>? = null,
            entryPoint: String? = null,
            presentation: ChatPresentation = ChatPresentation.FULL_SCREEN,
            overrides: ChatConfigOverrides = ChatConfigOverrides()
        ): Intent {
            val productCtx: HashMap<String, String>? = when (intent) {
                is ChatIntent.VirtualTryOn -> HashMap(intent.product)
                is ChatIntent.AskAboutProduct -> HashMap(intent.product)
                is ChatIntent.AskProductQuestion -> HashMap(intent.product)
                else -> seedProduct?.let { HashMap(it) }
            }
            val action = when (intent) {
                ChatIntent.Open -> ACTION_OPEN
                ChatIntent.SuggestSize -> ACTION_SUGGEST_SIZE
                is ChatIntent.VirtualTryOn -> ACTION_VTO
                is ChatIntent.Search -> ACTION_SEARCH
                is ChatIntent.AskAboutProduct -> ACTION_ASK
                is ChatIntent.AskProductQuestion -> ACTION_PRODUCT_QUESTION
            }
            val target = if (presentation == ChatPresentation.SHEET) ChatSheetActivity::class.java else ChatActivity::class.java
            return Intent(context, target).apply {
                overrides.showCloseButton?.let { putExtra(EXTRA_SHOW_CLOSE, it) }
                overrides.closeButtonSlotWidthDp?.let { putExtra(EXTRA_SLOT_WIDTH, it) }
                overrides.headerLayout?.let { layout ->
                    putExtra(EXTRA_LAYOUT_LEFT, layout.left.map { it.name }.toTypedArray())
                    putExtra(EXTRA_LAYOUT_RIGHT, layout.right.map { it.name }.toTypedArray())
                }
                overrides.agentPath?.let { putExtra(EXTRA_AGENT_PATH, it) }
                putExtra(EXTRA_ACTION, action)
                putExtra(EXTRA_FRESH, intent.startsFresh)
                putExtra(EXTRA_ENTRY_POINT, entryPoint ?: intent.defaultEntryPoint)
                if (productCtx != null) putExtra(EXTRA_PRODUCT_CTX, productCtx)
                if (intent is ChatIntent.Search) putExtra(EXTRA_QUERY, intent.query)
                if (intent is ChatIntent.AskProductQuestion) {
                    putExtra(EXTRA_QUESTION, intent.question)
                    putExtra(EXTRA_QUESTION_SOURCE, intent.source.name)
                }
            }
        }
    }

    protected open val isSheet = false

    protected var chatFragment: LoopsAIChatFragment? = null
    private var didFireIntent = false
    private val cartAdapter by lazy {
        ShowcaseCartAdapter(scenarioProvider = { AppState.cartScenario })
    }
    private val activeCartHandler
        get() = if (AppState.cartScenario == AppState.CartScenario.HANDLER_DETACHED) null else cartAdapter
    private val bagListener: () -> Unit = {
        if (activeCartHandler != null) {
            chatFragment?.notifyCartUpdated(cartAdapter.snapshot())
        }
    }

    @Suppress("UNCHECKED_CAST", "DEPRECATION")
    private val productContext: Map<String, String>?
        get() = intent.getSerializableExtra(EXTRA_PRODUCT_CTX) as? HashMap<String, String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val fragment = chatFragment
                if (fragment != null && fragment.hasOpenWebOverlay) {
                    fragment.closeOverlays()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        val root = FrameLayout(this)
        val container = FrameLayout(this).apply { id = R.id.chat_container }
        mountChatContainer(root, container)

        // Debug overlay: a top strip (wrap-content) so it never blocks chat input.
        val overlay = ComposeView(this).apply {
            setContent {
                ChatExampleTheme {
                    if (AppState.showAnalyticsOverlay) {
                        AnalyticsOverlay(
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
        root.addView(
            overlay,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT)
                .apply { gravity = Gravity.TOP }
        )
        setContentView(root)
        WindowCompat.getInsetsController(window, root).isAppearanceLightStatusBars = !isSheet

        Bag.addListener(bagListener)

        if (savedInstanceState != null) {
            val existing = supportFragmentManager.findFragmentByTag(FRAGMENT_TAG) as? LoopsAIChatFragment
            chatFragment = existing
            existing?.cartHandler = activeCartHandler
            return
        }

        val searchQuery = if (intent.getStringExtra(EXTRA_ACTION) == ACTION_SEARCH) {
            intent.getStringExtra(EXTRA_QUERY)?.takeIf { it.isNotBlank() }
        } else {
            null
        }
        val productQuestion = if (intent.getStringExtra(EXTRA_ACTION) == ACTION_PRODUCT_QUESTION) {
            val question = intent.getStringExtra(EXTRA_QUESTION)?.takeIf { it.isNotBlank() }
            val product = productContext
            if (question != null && product != null) {
                val source = intent.getStringExtra(EXTRA_QUESTION_SOURCE)
                    ?.let { raw -> LoopsProductQuestionSource.entries.firstOrNull { it.name == raw } }
                    ?: LoopsProductQuestionSource.PRESET
                LoopsProductQuestion(question = question, product = product, source = source)
            } else {
                null
            }
        } else {
            null
        }
        val config = LoopsAIChatConfig(
            agentId = LoopsConfig.AGENT_ID + (intent.getStringExtra(EXTRA_AGENT_PATH)?.let { "/$it" } ?: ""),
            environment = LoopsConfig.environment(AppState.environment),
            initialContext = buildContext(),
            locale = AppState.locale,
            showCloseButton = intent.getBooleanExtra(EXTRA_SHOW_CLOSE, true),
            closeButtonSlotWidthDp = intent.getIntExtra(EXTRA_SLOT_WIDTH, 36),
            headerLayout = headerLayout(),
            startFresh = intent.getBooleanExtra(EXTRA_FRESH, false),
            productQuestion = productQuestion,
            entryPoint = intent.getStringExtra(EXTRA_ENTRY_POINT),
            initialSearchQuery = searchQuery,
            initialSearchProductsOnly = true
        )

        val fragment = LoopsAIChat.newFragment(config, this, activeCartHandler)
        chatFragment = fragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.chat_container, fragment, FRAGMENT_TAG)
            .commit()
    }

    override fun onDestroy() {
        Bag.removeListener(bagListener)
        super.onDestroy()
    }

    protected open fun mountChatContainer(root: FrameLayout, container: FrameLayout) {
        root.addView(
            container,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        padForSystemInsets(container)
    }

    protected fun padForSystemInsets(container: View) {
        ViewCompat.setOnApplyWindowInsetsListener(container) { target, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            target.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }
    }

    protected open fun dismissChat() {
        finish()
    }

    private fun headerLayout(): LoopsHeaderLayout? {
        val left = intent.getStringArrayExtra(EXTRA_LAYOUT_LEFT) ?: return null
        val right = intent.getStringArrayExtra(EXTRA_LAYOUT_RIGHT).orEmpty()
        return LoopsHeaderLayout(
            left = left.map { LoopsHeaderAction.valueOf(it) },
            right = right.map { LoopsHeaderAction.valueOf(it) }
        )
    }

    private fun buildContext(): LoopsAIChatContext? {
        val product = productContext
        val user = AppState.userContext
        if (product == null && user == null) return null
        return LoopsAIChatContext(productContext = product, userContext = user)
    }

    // MARK: - LoopsAIChatListener

    override fun onReady(fragment: LoopsAIChatFragment) {
        productContext?.let {
            fragment.updateContext(LoopsAIChatContext(productContext = it, userContext = AppState.userContext))
        }
        if (activeCartHandler != null) {
            fragment.notifyCartUpdated(cartAdapter.snapshot())
        }
        fireIntentIfNeeded(fragment)
    }

    override fun onAnalyticsEvent(fragment: LoopsAIChatFragment, event: LoopsAnalyticsEvent) {
        AnalyticsLog.record(event.payload)
        GoogleAnalyticsForwarder.forward(this, event)
    }

    override fun onCloseRequested(fragment: LoopsAIChatFragment) {
        dismissChat()
    }

    override fun onOpenUrlRequested(fragment: LoopsAIChatFragment, url: String) {
        if (ShowcaseCheckoutRouter.isCheckoutUrl(url)) {
            ShowcaseCheckoutRouter.handleOpenUrl(this, url) { dismissChat() }
        } else {
            super.onOpenUrlRequested(fragment, url)
        }
    }

    private fun fireIntentIfNeeded(fragment: LoopsAIChatFragment) {
        if (didFireIntent) return
        didFireIntent = true
        when (intent.getStringExtra(EXTRA_ACTION)) {
            ACTION_SUGGEST_SIZE -> fragment.suggestSize()
            ACTION_VTO -> productContext?.let { fragment.startVirtualTryOn(it) }
            ACTION_SEARCH -> Unit
            ACTION_ASK -> productContext?.let { fragment.quoteProduct(it) }
        }
    }
}
