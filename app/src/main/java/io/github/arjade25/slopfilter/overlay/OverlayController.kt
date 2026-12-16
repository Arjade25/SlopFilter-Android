package io.github.arjade25.slopfilter.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * A branded, tap-to-reveal cover drawn by the accessibility service itself
 * (TYPE_ACCESSIBILITY_OVERLAY, so no "draw over other apps" permission is needed).
 *
 * It covers the top part of the screen only, so the user can still swipe to the next Reel
 * and reach Instagram's bottom bar.
 */
class OverlayController(
    private val context: Context,
    private val onReveal: () -> Unit,
    private val onBlockCreator: (String) -> Unit,
) {
    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var root: View? = null
    private lateinit var reasonView: TextView
    private lateinit var blockButton: Button
    private var currentHandle: String? = null

    val isShowing: Boolean get() = root != null

    fun show(reason: String, handle: String?, alreadyBlocked: Boolean) {
        currentHandle = handle
        if (root == null) {
            val view = buildView()
            windowManager.addView(view, layoutParams())
            root = view
        }
        reasonView.text = reason
        blockButton.visibility = if (handle != null && !alreadyBlocked) View.VISIBLE else View.GONE
        blockButton.text = "Block @$handle"
    }

    fun hide() {
        root?.let { runCatching { windowManager.removeView(it) } }
        root = null
    }

    private fun layoutParams(): WindowManager.LayoutParams {
        val height = (context.resources.displayMetrics.heightPixels * COVER_FRACTION).toInt()
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP }
    }

    private fun buildView(): View {
        val pad = dp(24)
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply { setColor(0xF51E1B4B.toInt()) }
            isClickable = true // swallow taps so they don't reach the covered Reel
        }
        layout.addView(text("SlopFilter covered this Reel", 22f, 0xFFFDE68A.toInt()))
        reasonView = text("", 16f, 0xFFFFFFFF.toInt())
        layout.addView(reasonView)
        layout.addView(text("Swipe below this panel for the next Reel", 13f, 0xB3FFFFFF.toInt()))
        layout.addView(Button(context).apply {
            text = "Show it anyway"
            setOnClickListener { onReveal() }
        })
        blockButton = Button(context).apply {
            setOnClickListener { currentHandle?.let(onBlockCreator) }
        }
        layout.addView(blockButton)
        return layout
    }

    private fun text(value: String, sizeSp: Float, color: Int) = TextView(context).apply {
        text = value
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(0, dp(6), 0, dp(6))
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), context.resources.displayMetrics).toInt()

    private companion object {
        const val COVER_FRACTION = 0.75f
    }
}
