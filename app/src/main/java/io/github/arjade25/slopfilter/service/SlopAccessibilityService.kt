package io.github.arjade25.slopfilter.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import io.github.arjade25.slopfilter.SlopFilterApp
import io.github.arjade25.slopfilter.data.DebugEntry
import io.github.arjade25.slopfilter.data.DebugLog
import io.github.arjade25.slopfilter.domain.Decision
import io.github.arjade25.slopfilter.domain.NodeText
import io.github.arjade25.slopfilter.domain.ReelSnapshot
import io.github.arjade25.slopfilter.domain.ReelTextParser
import io.github.arjade25.slopfilter.domain.RuleEngine
import io.github.arjade25.slopfilter.domain.UserRules
import io.github.arjade25.slopfilter.overlay.OverlayController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Reads the visible Reel in Instagram and covers it when one of the user's own rules matches.
 * It never performs gestures, taps or any action inside Instagram.
 */
class SlopAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private val scanRunnable = Runnable { scan() }

    private var rules = UserRules()
    private var overlay: OverlayController? = null
    private var lastSnapshot: ReelSnapshot? = null
    private var revealedKey: String? = null
    private var lastLoggedKey: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        val repository = (application as SlopFilterApp).repository
        overlay = OverlayController(
            context = this,
            onReveal = {
                revealedKey = lastSnapshot?.key
                overlay?.hide()
            },
            onBlockCreator = { handle ->
                scope.launch(Dispatchers.IO) { repository.blockCreator(handle) }
            },
        )
        scope.launch {
            repository.rules.collect {
                rules = it
                scheduleScan()
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != INSTAGRAM_PACKAGE) return
        scheduleScan()
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        overlay?.hide()
        scope.cancel()
        super.onDestroy()
    }

    private fun scheduleScan(delayMs: Long = SCAN_DEBOUNCE_MS) {
        handler.removeCallbacks(scanRunnable)
        handler.postDelayed(scanRunnable, delayMs)
    }

    private fun scan() {
        val root = rootInActiveWindow
        if (root == null || root.packageName?.toString() != INSTAGRAM_PACKAGE) {
            overlay?.hide()
            return
        }

        val nodes = ArrayList<NodeText>()
        collectVisibleText(root, nodes, depth = 0)
        val onReels = ReelTextParser.looksLikeReels(nodes)
        val snapshot = ReelTextParser.parse(nodes)
        val decision = if (onReels) RuleEngine.evaluate(snapshot, rules) else Decision.Show
        lastSnapshot = snapshot

        if (snapshot.key != lastLoggedKey) {
            lastLoggedKey = snapshot.key
            val label = when {
                !onReels -> "Show (not the Reels screen)"
                decision is Decision.Hide -> "Hide: ${decision.reason}"
                else -> "Show"
            }
            DebugLog.record(DebugEntry(System.currentTimeMillis(), snapshot, label, nodes.toList()))
        }

        if (decision is Decision.Hide && snapshot.key != revealedKey) {
            val alreadyBlocked = snapshot.handle != null && snapshot.handle in rules.blockedHandles
            overlay?.show(decision.reason, snapshot.handle, alreadyBlocked)
            // Keep checking while covered, so the cover goes away when the user leaves Instagram.
            scheduleScan(RECHECK_WHILE_COVERED_MS)
        } else {
            overlay?.hide()
        }
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo, out: MutableList<NodeText>, depth: Int) {
        if (depth > MAX_DEPTH || !node.isVisibleToUser) return
        val text = node.text?.toString()
        val desc = node.contentDescription?.toString()
        if (!text.isNullOrBlank() || !desc.isNullOrBlank()) {
            out += NodeText(node.viewIdResourceName, text, desc)
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectVisibleText(child, out, depth + 1)
        }
    }

    companion object {
        const val INSTAGRAM_PACKAGE = "com.instagram.android"
        private const val SCAN_DEBOUNCE_MS = 200L
        private const val RECHECK_WHILE_COVERED_MS = 800L
        private const val MAX_DEPTH = 40
    }
}
