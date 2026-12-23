package com.loopsai.chatexample.chat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.loopsai.chatexample.screens.CheckoutActivity

object ShowcaseCheckoutRouter {
    fun isCheckoutUrl(url: String): Boolean =
        url.trimEnd('/') == ShowcaseCartAdapter.CHECKOUT_URL.trimEnd('/')

    fun handleOpenUrl(context: Context, url: String, onCloseChat: () -> Unit = {}) {
        if (isCheckoutUrl(url)) {
            onCloseChat()
            val intent = Intent(context, CheckoutActivity::class.java)
            if (context !is Activity) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } else {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }
}
