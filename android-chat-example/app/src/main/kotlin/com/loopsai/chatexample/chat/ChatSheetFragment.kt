package com.loopsai.chatexample.chat

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.FragmentActivity
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.loopsai.chat.LoopsAIChat
import com.loopsai.chat.LoopsAIChatConfig
import com.loopsai.chat.LoopsAIChatContext
import com.loopsai.chat.LoopsAIChatFragment
import com.loopsai.chat.LoopsAIChatListener
import com.loopsai.chat.LoopsAnalyticsEvent
import com.loopsai.chatexample.R
import com.loopsai.chatexample.analytics.GoogleAnalyticsForwarder
import com.loopsai.chatexample.components.AnalyticsOverlay
import com.loopsai.chatexample.data.AnalyticsLog
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.ui.theme.ChatExampleTheme

class ChatSheetFragment : BottomSheetDialogFragment(), LoopsAIChatListener {

    companion object {
        private const val TAG = "loopsai_chat_sheet"
        private const val STATE_FIRED = "intent_fired"

        fun show(activity: FragmentActivity, intent: ChatIntent, seedProduct: Map<String, String>? = null) {
            val manager = activity.supportFragmentManager
            if (manager.isStateSaved || manager.findFragmentByTag(TAG) != null) return
            ChatSheetFragment()
                .apply { arguments = ChatArgs.bundle(intent, seedProduct) }
                .show(manager, TAG)
        }
    }

    private var didFireIntent = false

    private val chatFragment: LoopsAIChatFragment?
        get() = childFragmentManager.findFragmentById(R.id.chatContainer) as? LoopsAIChatFragment

    override fun getTheme(): Int = R.style.Theme_ChatExample_ChatSheet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        didFireIntent = savedInstanceState?.getBoolean(STATE_FIRED) == true
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_chat_sheet, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.closeButton).setOnClickListener { dismiss() }

        view.findViewById<ComposeView>(R.id.analyticsOverlay).setContent {
            ChatExampleTheme {
                if (AppState.showAnalyticsOverlay) {
                    AnalyticsOverlay(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
        }

        val restored = chatFragment
        if (restored != null) {
            restored.listener = this
            return
        }

        val config = LoopsAIChatConfig(
            agentId = LoopsConfig.AGENT_ID,
            environment = LoopsConfig.environment(AppState.environment),
            initialContext = buildContext(),
            locale = AppState.locale,
            startFresh = ChatArgs.startsFresh(arguments),
            showCloseButton = false
        )

        childFragmentManager.beginTransaction()
            .replace(R.id.chatContainer, LoopsAIChat.newFragment(config, this))
            .commit()
    }

    override fun onStart() {
        super.onStart()
        val sheetDialog = dialog as? BottomSheetDialog ?: return
        sheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.updateLayoutParams { height = ViewGroup.LayoutParams.MATCH_PARENT }
        sheetDialog.behavior.apply {
            skipCollapsed = true
            state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_FIRED, didFireIntent)
    }

    override fun onDismiss(dialog: DialogInterface) {
        chatFragment?.closeOverlays()
        super.onDismiss(dialog)
    }

    private fun buildContext(): LoopsAIChatContext? {
        val product = ChatArgs.productContext(arguments)
        val user = AppState.userContext
        if (product == null && user == null) return null
        return LoopsAIChatContext(productContext = product, userContext = user)
    }

    override fun onReady(fragment: LoopsAIChatFragment) {
        ChatArgs.productContext(arguments)?.let {
            fragment.updateContext(LoopsAIChatContext(productContext = it, userContext = AppState.userContext))
        }
        if (didFireIntent) return
        didFireIntent = true
        ChatArgs.fire(arguments, fragment)
    }

    override fun onAnalyticsEvent(fragment: LoopsAIChatFragment, event: LoopsAnalyticsEvent) {
        AnalyticsLog.record(event.payload)
        context?.let { GoogleAnalyticsForwarder.forward(it, event) }
    }

    override fun onCloseRequested(fragment: LoopsAIChatFragment) {
        fragment.closeOverlays()
        dismiss()
    }

    override fun onOpenUrlRequested(fragment: LoopsAIChatFragment, url: String) {
        val code = Catalog.productCodeForUrl(url)
        if (code == null) {
            super<LoopsAIChatListener>.onOpenUrlRequested(fragment, url)
            return
        }
        AppState.pendingProductCode = code
        fragment.closeOverlays()
        dismiss()
    }
}
