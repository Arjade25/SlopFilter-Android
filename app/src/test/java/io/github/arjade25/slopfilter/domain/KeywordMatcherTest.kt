package io.github.arjade25.slopfilter.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeywordMatcherTest {

    private fun hit(keyword: String, caption: String?, vararg tags: String) =
        KeywordMatcher.matches(keyword, caption, tags.toSet())

    @Test fun `ai does not match inside said`() {
        assertFalse(hit("ai", "She said hi to the train"))
        assertFalse(hit("ai", "Training day, plain and simple"))
        assertTrue(hit("ai", "Made this with AI, enjoy"))
        assertTrue(hit("ai", "AI"))
        assertTrue(hit("ai", "(ai)"))
    }

    @Test fun `plain keyword matches a whole hashtag but not a longer one`() {
        assertTrue(hit("ai", "nothing here", "ai"))
        assertFalse(hit("ai", "nothing here", "aiart"))
    }

    @Test fun `trailing star is a prefix match`() {
        assertTrue(hit("ai*", "x", "aiart"))
        assertTrue(hit("ai*", "aigenerated cat"))
        assertFalse(hit("ai*", "said hello"))
    }

    @Test fun `hash keyword matches that exact hashtag only`() {
        assertFalse(hit("#aiart", "I love aiart"))
        assertTrue(hit("#aiart", "x", "AIArt"))
        assertFalse(hit("#aiart", "x", "aiartwork"))
        assertTrue(hit("#aiart*", "x", "aiartwork"))
        assertFalse(hit("#", "x", "aiart"))
        assertFalse(hit("#*", "x", "aiart"))
    }

    @Test fun `case, spacing and full-width forms are normalised`() {
        assertTrue(hit("  AI   Generated ", "Watch this ai\ngenerated cat"))
        assertTrue(hit("ai", "ＡＩ art")) // full-width letters, NFKC
    }

    @Test fun `emoji and punctuation are word boundaries`() {
        assertTrue(hit("ai", "🤖ai🤖"))
        assertTrue(hit("ai", "❤️ai")) // variation selector after the heart is not a letter
        assertTrue(hit("ai", "so-called-ai!"))
        assertFalse(hit("ai", "ai_art")) // underscore joins words, as in hashtags
    }

    @Test fun `non-Latin scripts and combining marks`() {
        assertTrue(hit("एआई", "यह वीडियो एआई से बना है"))
        assertTrue(hit("हिंदी", "हिंदी गाना"))
        assertFalse(hit("क", "कि")) // vowel sign belongs to the letter before it
        assertTrue(hit("#हिंदी", "x", "हिंदी"))
        assertTrue(hit("2024", "best of 2024!"))
        assertFalse(hit("202", "best of 2024!"))
    }

    @Test fun `empty keywords never match`() {
        assertFalse(hit("", "anything"))
        assertFalse(hit("   ", "anything"))
        assertFalse(hit("*", "anything"))
    }
}
