package io.github.arjade25.slopfilter.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReelTextParserTest {

    private val reelsScreen = listOf(
        NodeText("com.instagram.android:id/clips_viewer_view_pager", null, "Reels"),
        NodeText("com.instagram.android:id/clips_author_username", "@Slop.Farm_99", null),
        NodeText("com.instagram.android:id/clips_caption_component", "Cat saves the city #AIart #Brainrot", null),
        NodeText("com.instagram.android:id/label", "AI info", null),
    )

    @Test fun `reads handle caption hashtags and ai label`() {
        val s = ReelTextParser.parse(reelsScreen)
        assertEquals("slop.farm_99", s.handle)
        assertEquals("Cat saves the city #AIart #Brainrot", s.caption)
        assertEquals(setOf("aiart", "brainrot"), s.hashtags)
        assertTrue(s.hasAiLabel)
        assertFalse(s.isAd)
        assertTrue(ReelTextParser.looksLikeReels(reelsScreen))
    }

    @Test fun `reads hindi hashtags whole`() {
        val s = ReelTextParser.parse(listOf(
            NodeText("com.instagram.android:id/clips_caption_component", "नया गाना #हिंदी #AIart", null),
        ))
        assertEquals(setOf("हिंदी", "aiart"), s.hashtags)
    }

    @Test fun `detects sponsored reels`() {
        val s = ReelTextParser.parse(reelsScreen + NodeText(null, "Sponsored", null))
        assertTrue(s.isAd)
    }

    @Test fun `home feed is not the reels screen`() {
        val feed = listOf(NodeText("com.instagram.android:id/row_feed_photo_profile_name", "friend", null))
        assertFalse(ReelTextParser.looksLikeReels(feed))
    }
}
