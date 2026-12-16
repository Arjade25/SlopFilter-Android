package io.github.arjade25.slopfilter.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleEngineTest {

    private fun reel(
        handle: String? = "creator",
        caption: String? = "a caption",
        hashtags: Set<String> = emptySet(),
        ai: Boolean = false,
        ad: Boolean = false,
    ) = ReelSnapshot(handle, caption, hashtags, ai, ad)

    @Test fun `blocked creator is hidden`() {
        val d = RuleEngine.evaluate(reel(handle = "slopfarm"), UserRules(blockedHandles = setOf("slopfarm")))
        assertTrue(d is Decision.Hide)
    }

    @Test fun `ai label hides only when the user turned it on`() {
        assertEquals(Decision.Show, RuleEngine.evaluate(reel(ai = true), UserRules(hideAiLabelled = false)))
        assertTrue(RuleEngine.evaluate(reel(ai = true), UserRules(hideAiLabelled = true)) is Decision.Hide)
    }

    @Test fun `keyword matches caption and hashtags case-insensitively`() {
        val rules = UserRules(keywords = setOf("Brainrot"))
        assertTrue(RuleEngine.evaluate(reel(caption = "peak BRAINROT here"), rules) is Decision.Hide)
        assertTrue(RuleEngine.evaluate(reel(caption = null, hashtags = setOf("brainrot")), rules) is Decision.Hide)
    }

    @Test fun `ads are never covered`() {
        val rules = UserRules(blockedHandles = setOf("creator"), hideAiLabelled = true)
        assertEquals(Decision.Show, RuleEngine.evaluate(reel(ai = true, ad = true), rules))
    }

    @Test fun `master switch off shows everything`() {
        val rules = UserRules(filterEnabled = false, blockedHandles = setOf("creator"))
        assertEquals(Decision.Show, RuleEngine.evaluate(reel(), rules))
    }

    @Test fun `empty snapshot is shown`() {
        val rules = UserRules(keywords = setOf("x"), hideAiLabelled = true)
        assertEquals(Decision.Show, RuleEngine.evaluate(reel(handle = null, caption = null), rules))
    }
}
