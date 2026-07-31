package com.loopsai.chatexample.chat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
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
import androidx.core.view.WindowInsetsCompat
import com.loopsai.chat.LoopsAIChat
import com.loopsai.chat.LoopsAIChatConfig
import com.loopsai.chat.LoopsAIChatContext
import com.loopsai.chat.LoopsAIChatFragment
import com.loopsai.chat.LoopsAIChatListener
import com.loopsai.chat.LoopsAnalyticsEvent
import com.loopsai.chatexample.analytics.GoogleAnalyticsForwarder
import com.loopsai.chatexample.components.AnalyticsOverlay
import com.loopsai.chatexample.data.AnalyticsLog
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.ui.theme.ChatExampleTheme

/**
 * Hosts the Loops AI SDK chat and drives it from a [ChatIntent]: builds the
 * config from [AppState] + [LoopsConfig], re-applies context once the bridge is
 * ready, fires the intent once, and forwards canonical analytics events to the
 * debug log + Google Analytics. The Android mirror of the iOS `LoopsChatContainer`.
 */
class ChatActivity : AppCompatActivity(), LoopsAIChatListener {

    companion object {
        /**
         * Build a launch intent for a [ChatIntent]. [seedProduct] seeds the current
         * product as context for entry points (e.g. the PDP FAB) whose intent does
         * not itself carry a product.
         */
        fun newIntent(
            context: Context,
            intent: ChatIntent,
            seedProduct: Map<String, String>? = null
        ): Intent = Intent(context, ChatActivity::class.java)
            .putExtras(ChatArgs.bundle(intent, seedProduct))
    }

    private var didFireIntent = false

    private val chatFragment: LoopsAIChatFragment?
        get() = supportFragmentManager.fragments.filterIsInstance<LoopsAIChatFragment>().firstOrNull()

    private val productContext: Map<String, String>?
        get() = ChatArgs.productContext(intent.extras)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val root = FrameLayout(this)
        val containerId = View.generateViewId()
        val container = FrameLayout(this).apply { id = containerId }
        root.addView(
            container,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        ViewCompat.setOnApplyWindowInsetsListener(container) { view, windowInsets ->
            val safeArea = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom)
            windowInsets
        }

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

        if (savedInstanceState != null) return

        val config = LoopsAIChatConfig(
            agentId = LoopsConfig.AGENT_ID,
            environment = LoopsConfig.environment(AppState.environment),
            initialContext = buildContext(),
            locale = AppState.locale,
            startFresh = ChatArgs.startsFresh(intent.extras)
        )

        supportFragmentManager.beginTransaction()
            .replace(containerId, LoopsAIChat.newFragment(config, this))
            .commit()
    }

    override fun finish() {
        chatFragment?.closeOverlays()
        super.finish()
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
        fireIntentIfNeeded(fragment)
    }

    override fun onAnalyticsEvent(fragment: LoopsAIChatFragment, event: LoopsAnalyticsEvent) {
        AnalyticsLog.record(event.payload)
        GoogleAnalyticsForwarder.forward(this, event)
    }

    override fun onCloseRequested(fragment: LoopsAIChatFragment) {
        finish()
    }

    override fun onOpenUrlRequested(fragment: LoopsAIChatFragment, url: String) {
        val code = Catalog.productCodeForUrl(url)
        if (code == null) {
            super<LoopsAIChatListener>.onOpenUrlRequested(fragment, url)
            return
        }
        AppState.pendingProductCode = code
        finish()
    }

    private fun fireIntentIfNeeded(fragment: LoopsAIChatFragment) {
        if (didFireIntent) return
        didFireIntent = true
        ChatArgs.fire(intent.extras, fragment)
    }
}
