package com.loopsai.chatexample.chat

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ChatSheetActivity : ChatActivity() {
    override val isSheet = true

    private lateinit var scrim: View
    private lateinit var sheet: LinearLayout
    private lateinit var grabber: View
    private var dismissing = false

    private val density get() = resources.displayMetrics.density

    override fun mountChatContainer(root: FrameLayout, container: FrameLayout) {
        scrim = View(this).apply {
            setBackgroundColor(Color.argb(102, 0, 0, 0))
            alpha = 0f
            setOnClickListener { dismissChat() }
        }
        root.addView(scrim, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))

        val radius = 12 * density
        sheet = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            isClickable = true
            clipToOutline = true
            visibility = View.INVISIBLE
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadii = floatArrayOf(radius, radius, radius, radius, 0f, 0f, 0f, 0f)
            }
            addView(container, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        }
        root.addView(sheet, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        padForSystemInsets(container)
        grabber = grabberArea()
        root.addView(grabber, FrameLayout.LayoutParams(MATCH_PARENT, (14 * density).toInt()))

        val sheetGap = (10 * density).toInt()
        val bars = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val top = insets.getInsets(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()).top
            (sheet.layoutParams as FrameLayout.LayoutParams).topMargin = top + sheetGap
            (grabber.layoutParams as FrameLayout.LayoutParams).topMargin = top + sheetGap
            sheet.requestLayout()
            grabber.requestLayout()
            val system = insets.getInsets(bars)
            WindowInsetsCompat.Builder(insets)
                .setInsets(bars, Insets.of(system.left, 0, system.right, system.bottom))
                .build()
        }

        sheet.post {
            sheet.translationY = sheet.height.toFloat()
            grabber.translationY = sheet.height.toFloat()
            sheet.visibility = View.VISIBLE
            settle(0f, 1f)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val fragment = chatFragment
                if (fragment != null && fragment.hasOpenWebOverlay) {
                    fragment.closeOverlays()
                } else {
                    dismissChat()
                }
            }
        })
    }

    override fun dismissChat() {
        if (dismissing) return
        dismissing = true
        settle(sheet.height.toFloat(), 0f) { finish() }
    }

    private fun settle(translationY: Float, scrimAlpha: Float, onEnd: (() -> Unit)? = null) {
        sheet.animate()
            .translationY(translationY)
            .setDuration(280)
            .setInterpolator(DecelerateInterpolator(2f))
            .withEndAction { onEnd?.invoke() }
            .start()
        grabber.animate().translationY(translationY).setDuration(280).setInterpolator(DecelerateInterpolator(2f)).start()
        scrim.animate().alpha(scrimAlpha).setDuration(280).start()
    }

    // iOS-style grabber: floats over the sheet's top edge without adding
    // height; the thin strip below it is the drag handle.
    @SuppressLint("ClickableViewAccessibility")
    private fun grabberArea(): View {
        val dragArea = (14 * density).toInt()
        return FrameLayout(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setOnTouchListener(DragToDismiss())
            addView(
                View(this@ChatSheetActivity).apply {
                    background = GradientDrawable().apply {
                        setColor(Color.rgb(199, 199, 204))
                        cornerRadius = 2.5f * density
                    }
                },
                FrameLayout.LayoutParams((36 * density).toInt(), (5 * density).toInt(), Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM)
                    .apply { bottomMargin = dragArea - (11 * density).toInt() }
            )
        }
    }


    private inner class DragToDismiss : View.OnTouchListener {
        private var startY = 0f
        private var tracker: VelocityTracker? = null

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startY = event.rawY
                    tracker = VelocityTracker.obtain().also { it.addMovement(event) }
                    sheet.animate().cancel()
                }
                MotionEvent.ACTION_MOVE -> {
                    tracker?.addMovement(event)
                    val offset = (event.rawY - startY).coerceAtLeast(0f)
                    sheet.translationY = offset
                    grabber.translationY = offset
                    scrim.alpha = 1f - offset / sheet.height
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    tracker?.addMovement(event)
                    tracker?.computeCurrentVelocity(1000)
                    val velocity = tracker?.yVelocity ?: 0f
                    tracker?.recycle()
                    tracker = null
                    if (sheet.translationY > sheet.height * 0.25f || velocity > 1200 * density) dismissChat() else settle(0f, 1f)
                }
            }
            return true
        }
    }
}
