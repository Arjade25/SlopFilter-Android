package io.github.arjade25.slopfilter.domain

import java.text.Normalizer

/**
 * Keyword matching, with the same rules as SlopFilter for desktop:
 *
 * - `ai` matches whole words only: "AI art" and "#ai", but not "said".
 * - `ai*` matches the start of a word, so it also matches "aiart".
 * - `#aiart` matches that exact hashtag; `#aiart*` matches any hashtag starting with it.
 * - Matching ignores case, collapses runs of spaces and applies NFKC normalisation.
 *
 * v1 used a plain substring match, which covered the wrong Reels.
 *
 * Word boundaries are judged per character cluster: combining marks (for example Devanagari
 * vowel signs), emoji variation selectors and zero-width joiners belong to the character
 * before them, so "क" does not match inside "कि" and "❤️ai" still matches `ai`.
 */
object KeywordMatcher {

    private val WHITESPACE = Regex("\\s+")

    fun normalize(raw: String): String =
        Normalizer.normalize(raw, Normalizer.Form.NFKC).trim().lowercase().replace(WHITESPACE, " ")

    /** True when [keyword] matches the caption or hashtags. Hashtags are given without the leading #. */
    fun matches(keyword: String, caption: String?, hashtags: Set<String>): Boolean {
        val k = normalize(keyword)
        if (k.isEmpty()) return false
        val tags = hashtags.map { normalize(it).removePrefix("#") }
        if (k.startsWith("#")) {
            val tag = k.substring(1)
            if (tag.endsWith("*")) {
                val prefix = tag.dropLast(1)
                return prefix.isNotEmpty() && tags.any { it.startsWith(prefix) }
            }
            return tag.isNotEmpty() && tag in tags
        }
        val haystack = (listOf(normalize(caption.orEmpty())) + tags.map { "#$it" }).joinToString(" ")
        return containsPhrase(haystack, k)
    }

    /** Whole-word phrase match on already-normalised text. A trailing * makes it a prefix match. */
    fun containsPhrase(haystack: String, keyword: String): Boolean {
        var needle = keyword
        var prefix = false
        if (needle.endsWith("*")) {
            prefix = true
            needle = needle.dropLast(1).trim()
        }
        if (needle.isEmpty()) return false

        val needleStartsWithWord = isWordBase(needle.codePointAt(0)) || isClusterPart(needle.codePointAt(0))
        val needleEndsWithWord = wordBefore(needle, needle.length)

        var from = 0
        while (from <= haystack.length) {
            val i = haystack.indexOf(needle, from)
            if (i < 0) return false
            val end = i + needle.length
            val startOk = !needleStartsWithWord || !wordBefore(haystack, i)
            val endOk = prefix || !needleEndsWithWord || !wordAt(haystack, end)
            if (startOk && endOk) return true
            from = i + 1
        }
        return false
    }

    /** Whether the cluster that ends right before [index] is a word character. */
    private fun wordBefore(s: String, index: Int): Boolean {
        var i = index
        while (i > 0) {
            val cp = s.codePointBefore(i)
            if (!isClusterPart(cp)) return isWordBase(cp)
            i -= Character.charCount(cp)
        }
        return false
    }

    /** Whether the text at [index] continues a word: a word character, or a mark joined to the word before it. */
    private fun wordAt(s: String, index: Int): Boolean {
        if (index >= s.length) return false
        val cp = s.codePointAt(index)
        return if (isClusterPart(cp)) wordBefore(s, index) else isWordBase(cp)
    }

    private fun isWordBase(cp: Int): Boolean =
        cp == '_'.code || Character.isLetter(cp) || when (Character.getType(cp).toByte()) {
            Character.DECIMAL_DIGIT_NUMBER, Character.LETTER_NUMBER, Character.OTHER_NUMBER -> true
            else -> false
        }

    /** Code points that attach to the character before them instead of standing alone. */
    private fun isClusterPart(cp: Int): Boolean =
        cp == 0x200C || cp == 0x200D || when (Character.getType(cp).toByte()) {
            Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK, Character.ENCLOSING_MARK -> true
            else -> false
        }
}
