package io.github.arjade25.slopfilter.domain

/**
 * Turns the flat list of texts on Instagram's Reels screen into a [ReelSnapshot].
 *
 * Instagram changes its view ids often, so every rule here is a heuristic.
 * The Debug screen shows the raw texts, so these rules can be tuned on a real phone.
 */
object ReelTextParser {

    private val HANDLE_ID_HINTS = listOf("username", "author", "owner", "profile_name", "clips_author")
    private val CAPTION_ID_HINTS = listOf("caption", "description", "clips_caption")
    private val AI_LABEL_TEXTS = listOf("ai info", "made with ai", "ai-generated", "ai generated")
    private val AD_TEXTS = setOf("sponsored", "ad", "paid partnership")

    private val HANDLE_REGEX = Regex("^@?[A-Za-z0-9._]{2,30}$")
    // \p{M} keeps vowel signs, so a Hindi tag like #हिंदी is read whole.
    private val HASHTAG_REGEX = Regex("#([\\p{L}\\p{N}\\p{M}_\\u200C\\u200D]+)")

    fun parse(nodes: List<NodeText>): ReelSnapshot {
        val texts = nodes.mapNotNull { n ->
            val value = n.text?.takeIf { it.isNotBlank() } ?: n.contentDescription?.takeIf { it.isNotBlank() }
            value?.let { n.viewId.orEmpty().lowercase() to it.trim() }
        }

        val handle = texts.firstOrNull { (id, value) ->
            HANDLE_ID_HINTS.any { id.contains(it) } && HANDLE_REGEX.matches(value)
        }?.second?.let(::normalizeHandle)

        val caption = texts
            .filter { (id, _) -> CAPTION_ID_HINTS.any { id.contains(it) } }
            .maxByOrNull { it.second.length }
            ?.second

        val hashtags = texts
            .flatMap { (_, value) -> HASHTAG_REGEX.findAll(value).map { it.groupValues[1].lowercase() }.toList() }
            .toSet()

        val hasAiLabel = texts.any { (_, value) ->
            val lower = value.lowercase()
            AI_LABEL_TEXTS.any { lower.contains(it) }
        }

        val isAd = texts.any { (_, value) -> value.lowercase() in AD_TEXTS }

        return ReelSnapshot(handle, caption, hashtags, hasAiLabel, isAd)
    }

    private val REELS_ID_HINTS = listOf("clips", "reel")

    /** True when the screen looks like Instagram's Reels viewer, judged by view ids. */
    fun looksLikeReels(nodes: List<NodeText>): Boolean =
        nodes.any { n -> n.viewId?.lowercase()?.let { id -> REELS_ID_HINTS.any { id.contains(it) } } == true }

    fun normalizeHandle(raw: String): String = raw.trim().removePrefix("@").lowercase()
}
