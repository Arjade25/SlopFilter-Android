package io.github.arjade25.slopfilter.domain

/** The rules the user wrote. Only these can hide a Reel automatically. */
data class UserRules(
    val filterEnabled: Boolean = true,
    val hideAiLabelled: Boolean = false,
    val blockedHandles: Set<String> = emptySet(),
    val keywords: Set<String> = emptySet(),
)

sealed interface Decision {
    data object Show : Decision
    data class Hide(val reason: String) : Decision
}

object RuleEngine {

    fun evaluate(reel: ReelSnapshot, rules: UserRules): Decision {
        if (!rules.filterEnabled || reel.isEmpty) return Decision.Show
        // Ads are never covered.
        if (reel.isAd) return Decision.Show

        reel.handle?.let { handle ->
            if (handle in rules.blockedHandles) return Decision.Hide("@$handle is on your blocklist")
        }

        if (rules.hideAiLabelled && reel.hasAiLabel) {
            return Decision.Hide("Instagram labels this Reel as AI")
        }

        val haystack = buildString {
            append(reel.caption.orEmpty().lowercase())
            reel.hashtags.forEach { append(" #").append(it) }
        }
        rules.keywords.firstOrNull { keyword ->
            val k = keyword.trim().lowercase()
            k.isNotEmpty() && haystack.contains(k)
        }?.let { return Decision.Hide("Matches your keyword \"$it\"") }

        return Decision.Show
    }
}
