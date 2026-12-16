package io.github.arjade25.slopfilter.domain

/** One piece of on-screen text, flattened from the accessibility node tree. */
data class NodeText(
    val viewId: String?,
    val text: String?,
    val contentDescription: String?,
)

/** What SlopFilter could read about the Reel currently on screen. */
data class ReelSnapshot(
    val handle: String?,
    val caption: String?,
    val hashtags: Set<String>,
    val hasAiLabel: Boolean,
    val isAd: Boolean,
) {
    /** Stable-enough key so a revealed Reel is not covered again while it stays on screen. */
    val key: String get() = "${handle.orEmpty()}|${caption.orEmpty().take(80)}"

    val isEmpty: Boolean get() = handle == null && caption == null && hashtags.isEmpty() && !hasAiLabel
}
