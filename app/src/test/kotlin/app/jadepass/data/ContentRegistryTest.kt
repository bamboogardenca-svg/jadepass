package app.jadepass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentRegistryTest {

    @Test
    fun allFiveLinesAreActiveWithConsistentMetadata() {
        assertEquals(
            setOf("line_hk", "line_gz", "line_bj", "line_tw", "line_slang"),
            ContentRegistry.activeLineIds
        )
        assertEquals(5, ContentRegistry.activeLines.size)
        assertEquals(5, ContentRegistry.allLines.size)
    }

    @Test
    fun allIdsAreUniqueAcrossFiveLines() {
        val episodes = ContentRegistry.allEpisodes
        assertEquals(24, episodes.size) // ep_02..ep_25 (ep_01 is onboarding stop)
        assertEquals(episodes.size, episodes.map { it.episodeId }.toSet().size)

        val allEpIds = ContentRegistry.allEpisodeIds
        assertEquals(25, allEpIds.size)
        assertEquals(allEpIds.size, allEpIds.toSet().size)

        val stories = ContentRegistry.allStories
        assertEquals(stories.size, stories.map { it.storyId }.toSet().size)
        assertTrue("Expected at least 10 stories across 5 lines", stories.size >= 10)

        val cards = ContentRegistry.allReviewCards
        assertEquals(cards.size, cards.map { it.cardKey }.toSet().size)
        assertTrue("Expected at least 30 review cards across 5 lines", cards.size >= 30)

        val shares = ContentRegistry.allShareCards
        assertTrue("Expected at least 20 share cards across 5 lines", shares.size >= 20)

        val xrays = ContentRegistry.allXRayItems
        assertEquals(26, xrays.size)
        assertEquals(xrays.size, xrays.map { it.charId }.toSet().size)

        assertEquals("Easy", StoryLevel.L1.label)
        assertEquals("Mid", StoryLevel.L2.label)
        assertEquals("Challenging", StoryLevel.L3.label)
    }

    @Test
    fun linesTwoThroughFiveHaveExplicitClipIdsOnEveryEpisodeTurn() {
        val lines2to5 = setOf("line_gz", "line_bj", "line_tw", "line_slang")
        ContentRegistry.allEpisodes.filter { it.lineId in lines2to5 }.forEach { ep ->
            assertNotNull("${ep.episodeId} canto.turn1ClipId", ep.canto.turn1ClipId)
            assertNotNull("${ep.episodeId} canto.turn2ClipId", ep.canto.turn2ClipId)
            assertNotNull("${ep.episodeId} mando.turn1ClipId", ep.mando.turn1ClipId)
            assertNotNull("${ep.episodeId} mando.turn2ClipId", ep.mando.turn2ClipId)
        }
    }

    @Test
    fun dayOneReviewUnlockStaysCalmAndRespectsProgress() {
        val day1 = ContentRegistry.unlockedReviewCards(
            completedEpisodeIds = emptySet(),
            hasOnboarded = true,
            alreadyStudiedKeys = emptySet()
        )
        assertTrue("Day-1 starter should be calm (<= 3 cards), got ${day1.size}", day1.size <= 3)

        val afterEp04 = ContentRegistry.unlockedReviewCards(
            completedEpisodeIds = setOf("ep_02", "ep_03", "ep_04"),
            hasOnboarded = true,
            alreadyStudiedKeys = emptySet()
        )
        assertTrue(afterEp04.size > day1.size)

        // Already studied card stays visible even if unlockEpisodeId isn't marked done
        val preserved = ContentRegistry.unlockedReviewCards(
            completedEpisodeIds = emptySet(),
            hasOnboarded = false,
            alreadyStudiedKeys = setOf("rev_doze")
        )
        assertTrue(preserved.any { it.cardKey == "rev_doze" })
    }

    @Test
    fun groupedStampsCoversAllFiveLinesAndTriBridgeCardExists() {
        val grouped = ContentRegistry.groupedStamps(setOf("ep_01", "ep_02"), includeInactiveLines = true)
        assertEquals(5, grouped.size)
        val hkStamps = grouped.first { it.first.lineId == "line_hk" }.second
        assertEquals(5, hkStamps.size)
        assertTrue(hkStamps[0].unlocked)
        assertTrue(hkStamps[1].unlocked)
        assertFalse(hkStamps[2].unlocked)

        val triCards = ContentRegistry.allShareCards.filter { it.isTriBridge }
        assertTrue("Expected TriBridge payload (e.g. 土豆)", triCards.isNotEmpty())
        assertTrue(triCards.any { it.cantoText.contains("薯仔") || it.mandoTextSc.contains("土豆") })
    }
}
