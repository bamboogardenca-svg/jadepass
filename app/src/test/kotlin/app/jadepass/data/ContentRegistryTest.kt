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
        assertEquals(11, stories.size)
        assertEquals(stories.size, stories.map { it.storyId }.toSet().size)

        val cards = ContentRegistry.allReviewCards
        assertEquals(39, cards.size)
        assertEquals(cards.size, cards.map { it.cardKey }.toSet().size)
        val sides = cards.flatMap { listOf(it.canto, it.mando) }
        assertEquals(78, sides.size)

        val shares = ContentRegistry.allShareCards
        assertEquals(28, shares.size)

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
        val episodes = ContentRegistry.allEpisodes.filter { it.lineId in lines2to5 }
        assertEquals(20, episodes.size)
        episodes.forEach { ep ->
            assertNotNull("${ep.episodeId} canto.turn1ClipId", ep.canto.turn1ClipId)
            assertNotNull("${ep.episodeId} canto.turn2ClipId", ep.canto.turn2ClipId)
            assertNotNull("${ep.episodeId} mando.turn1ClipId", ep.mando.turn1ClipId)
            assertNotNull("${ep.episodeId} mando.turn2ClipId", ep.mando.turn2ClipId)
            assertNotNull("${ep.episodeId} canto.bridgeTurn1ClipId", ep.canto.bridgeTurn1ClipId)
            assertNotNull("${ep.episodeId} canto.bridgeTurn2ClipId", ep.canto.bridgeTurn2ClipId)
            assertNotNull("${ep.episodeId} mando.bridgeTurn1ClipId", ep.mando.bridgeTurn1ClipId)
            assertNotNull("${ep.episodeId} mando.bridgeTurn2ClipId", ep.mando.bridgeTurn2ClipId)
        }
    }

    @Test
    fun lineOneEpisodesHaveAllSixteenExplicitTurnClipIds() {
        assertEquals(listOf("ep_02", "ep_03", "ep_04", "ep_05"), SeedContent.episodes.map { it.episodeId })
        val expected = buildSet<String> {
            listOf("02", "04", "05").forEach { num ->
                add("ep${num}_t1_yue"); add("ep${num}_t2_yue")
                add("ep${num}_t1_cmn"); add("ep${num}_t2_cmn")
            }
            // ep03 existing changed-tone IDs are preserved (Mandarin turn 2 uses the bridge clip).
            add("ep03_t1_yue"); add("ep03_t2_yue")
            add("ep03_t1_cmn"); add("ep03_t2_cmn_bridge")
        }
        assertEquals(16, expected.size)

        val actual = mutableSetOf<String>()
        SeedContent.episodes.forEach { ep ->
            listOf(ep.canto, ep.mando).forEach { data ->
                assertTrue("${ep.episodeId} canto/mando turn1ClipId missing", !data.turn1ClipId.isNullOrBlank())
                assertTrue("${ep.episodeId} canto/mando turn2ClipId missing", !data.turn2ClipId.isNullOrBlank())
                assertTrue("${ep.episodeId} bridgeTurn1ClipId missing", !data.bridgeTurn1ClipId.isNullOrBlank())
                assertTrue("${ep.episodeId} bridgeTurn2ClipId missing", !data.bridgeTurn2ClipId.isNullOrBlank())
                actual += listOf(data.turn1ClipId!!, data.turn2ClipId!!, data.bridgeTurn1ClipId!!, data.bridgeTurn2ClipId!!)
            }
        }
        assertEquals(expected, actual)

        val ep03 = SeedContent.episodesById.getValue("ep_03")
        assertEquals("ep03_t1_yue", ep03.canto.turn1ClipId)
        assertEquals("ep03_t2_yue", ep03.canto.turn2ClipId)
        assertEquals("ep03_t1_cmn", ep03.canto.bridgeTurn1ClipId)
        assertEquals("ep03_t2_cmn_bridge", ep03.canto.bridgeTurn2ClipId)
    }

    @Test
    fun lineOneStoryParagraphsHaveAllSixteenExplicitClipIds() {
        assertEquals(3, StoryContent.stories.size)
        val paragraphs = StoryContent.stories.flatMap { it.paragraphs }
        assertEquals(8, paragraphs.size)

        val expected = buildSet<String> {
            listOf("rt_1", "rt_2", "rt_3", "np_1", "np_2", "np_3", "lf_1", "lf_2").forEach { pid ->
                add("story_${pid}_yue"); add("story_${pid}_cmn")
            }
        }
        assertEquals(16, expected.size)

        val actual = mutableSetOf<String>()
        paragraphs.forEach { p ->
            assertTrue("${p.paragraphId} cantoClipId missing", !p.cantoClipId.isNullOrBlank())
            assertTrue("${p.paragraphId} mandoClipId missing", !p.mandoClipId.isNullOrBlank())
            actual += p.cantoClipId!!
            actual += p.mandoClipId!!
        }
        assertEquals(expected, actual)
    }

    @Test
    fun lineOneReviewCardsAndShareCardsHaveExplicitClipIds() {
        assertEquals(7, SeedContent.reviewCards.size)
        val reviewIds = mutableListOf<String>()
        SeedContent.reviewCards.forEach { card ->
            assertTrue("${card.cardKey} canto clipId missing", !card.canto.clipId.isNullOrBlank())
            assertTrue("${card.cardKey} mando clipId missing", !card.mando.clipId.isNullOrBlank())
            reviewIds += card.canto.clipId!!
            reviewIds += card.mando.clipId!!
        }
        assertEquals(14, reviewIds.size)
        val revMgoi = SeedContent.reviewCards.first { it.cardKey == "rev_mgoi" }
        assertEquals("rev_mgoi_yue", revMgoi.canto.clipId)
        // The Mandarin side is the bundled 麻烦你 clip, NOT the historical rev_mgoi_cmn alias.
        assertEquals("rev_mgoi_mafanni_cmn", revMgoi.mando.clipId)
        assertFalse(reviewIds.contains("rev_mgoi_cmn"))

        assertEquals(4, SeedContent.shareCards.size)
        SeedContent.shareCards.forEachIndexed { idx, card ->
            assertTrue("shareCard[$idx] cantoClipId missing", !card.cantoClipId.isNullOrBlank())
            assertTrue("shareCard[$idx] mandoClipId missing", !card.mandoClipId.isNullOrBlank())
        }
    }

    @Test
    fun soundLabOptionsUseTheEightExplicitL0PromptClips() {
        assertEquals(4, SeedContent.soundDrillsCanto.size)
        assertEquals(4, SeedContent.soundDrillsMando.size)
        val drills = SeedContent.soundDrillsCanto + SeedContent.soundDrillsMando
        val expectedByDrill = mapOf(
            "c_check_baat" to "l0_baat3",
            "c_check_sik" to "l0_sik6",
            "c_pinjam" to "l0_dip2",
            "c_nl" to "l0_nei5",
            "m_sandhi_33" to "l0_nihao",
            "m_sandhi_bu" to "l0_bushi",
            "m_sandhi_yi" to "l0_yibei",
            "m_half3" to "l0_beijing"
        )
        assertEquals(expectedByDrill.keys, drills.map { it.drillId }.toSet())

        val optionCount = drills.sumOf { it.options.size }
        assertEquals(16, optionCount)
        val usedClipIds = mutableSetOf<String>()
        drills.forEach { drill ->
            assertEquals(2, drill.options.size)
            val expected = expectedByDrill.getValue(drill.drillId)
            drill.options.forEach { opt ->
                assertTrue("${drill.drillId}.${opt.id} clipId blank", opt.clipId.isNotBlank())
                assertFalse("${drill.drillId}.${opt.id} legacy sl_opt fallback", opt.clipId.startsWith("sl_"))
                assertEquals("${drill.drillId}.${opt.id} must use the shared l0 prompt clip", expected, opt.clipId)
                usedClipIds += opt.clipId
            }
        }
        assertEquals(expectedByDrill.values.toSet(), usedClipIds)
        assertEquals(8, usedClipIds.size)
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
