package app.jadepass.social

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MasteryIncentivesTest {

    @Test
    fun masteryScoreCapsDailyReviewsToPreventGrinding() {
        val thirty = MasterySnapshot(
            completedEpisodes = 2, completedStories = 1, soundLabDone = true,
            toneDuelPasses = 0, quietModeSessions = 0, stableCards = 5,
            bridgeCards = 0, savedWords = 2, weeklyActiveDays = 3,
            totalGoodReviewsSession = 30, newCardsToday = 2
        )
        val hundred = thirty.copy(totalGoodReviewsSession = 100)
        assertEquals(
            MasteryIncentives.computeMasteryScore(thirty),
            MasteryIncentives.computeMasteryScore(hundred)
        )
    }

    @Test
    fun evolutionStageReflectsRealMasteryMilestones() {
        val tourist = MasterySnapshot(1, 0, false, 0, 0, 0, 0, 0, 1, 0, 0)
        val commuter = tourist.copy(completedEpisodes = 4)
        val local = commuter.copy(completedStories = 2, soundLabDone = true)
        val bridge = local.copy(stableCards = 50, bridgeCards = 20)
        val master = bridge.copy(stableCards = 70, bridgeCards = 30, completedStories = 10)

        assertEquals(EvolutionStage.TOURIST, MasteryIncentives.computeStage(tourist))
        assertEquals(EvolutionStage.COMMUTER, MasteryIncentives.computeStage(commuter))
        assertEquals(EvolutionStage.LOCAL, MasteryIncentives.computeStage(local))
        assertEquals(EvolutionStage.BRIDGE_WALKER, MasteryIncentives.computeStage(bridge))
        assertEquals(EvolutionStage.MASTER, MasteryIncentives.computeStage(master))
        assertEquals(EvolutionStage.COMMUTER, MasteryIncentives.nextStage(EvolutionStage.TOURIST))
        assertEquals(EvolutionStage.LOCAL, MasteryIncentives.nextStage(EvolutionStage.COMMUTER))
        assertEquals(null, MasteryIncentives.nextStage(EvolutionStage.MASTER))
    }

    @Test
    fun stageBoundariesMatchReachableSideAndBridgeCounts() {
        val blank = MasterySnapshot(0, 0, false, 0, 0, 0, 0, 0, 0, 0, 0)

        // LOCAL: 25 stable sides, or 2 stories + Sound Lab.
        assertEquals(EvolutionStage.TOURIST, MasteryIncentives.computeStage(blank.copy(stableCards = 24)))
        assertEquals(EvolutionStage.LOCAL, MasteryIncentives.computeStage(blank.copy(stableCards = 25)))
        assertEquals(
            EvolutionStage.TOURIST,
            MasteryIncentives.computeStage(blank.copy(completedStories = 1, soundLabDone = true))
        )
        assertEquals(
            EvolutionStage.LOCAL,
            MasteryIncentives.computeStage(blank.copy(completedStories = 2, soundLabDone = true))
        )

        // BRIDGE_WALKER: 50 stable sides AND 20 bridge cards (both sides stable).
        assertEquals(
            EvolutionStage.LOCAL,
            MasteryIncentives.computeStage(blank.copy(stableCards = 49, bridgeCards = 20))
        )
        assertEquals(
            EvolutionStage.LOCAL,
            MasteryIncentives.computeStage(blank.copy(stableCards = 50, bridgeCards = 19))
        )
        assertEquals(
            EvolutionStage.BRIDGE_WALKER,
            MasteryIncentives.computeStage(blank.copy(stableCards = 50, bridgeCards = 20))
        )

        // MASTER: 70 stable sides AND 30 bridge cards AND 10 stories.
        assertEquals(
            EvolutionStage.BRIDGE_WALKER,
            MasteryIncentives.computeStage(blank.copy(stableCards = 69, bridgeCards = 30, completedStories = 10))
        )
        assertEquals(
            EvolutionStage.BRIDGE_WALKER,
            MasteryIncentives.computeStage(blank.copy(stableCards = 70, bridgeCards = 29, completedStories = 10))
        )
        assertEquals(
            EvolutionStage.BRIDGE_WALKER,
            MasteryIncentives.computeStage(blank.copy(stableCards = 70, bridgeCards = 30, completedStories = 9))
        )
        assertEquals(
            EvolutionStage.MASTER,
            MasteryIncentives.computeStage(blank.copy(stableCards = 70, bridgeCards = 30, completedStories = 10))
        )

        // Reachable content maxima (78 sides / 39 cards / 11 stories) clear MASTER.
        val maxed = blank.copy(stableCards = 78, bridgeCards = 39, completedStories = 11)
        assertEquals(EvolutionStage.MASTER, MasteryIncentives.computeStage(maxed))
    }

    @Test
    fun stageHintsStateSideAndBridgeThresholdsInPlainEnglish() {
        assertEquals(
            "Keep 25 review-card sides in review, or finish 2 stories + Sound Lab",
            EvolutionStage.LOCAL.unlockHint
        )
        assertEquals(
            "Keep 50 review-card sides in review and complete 20 cards in both Cantonese and Mandarin",
            EvolutionStage.BRIDGE_WALKER.unlockHint
        )
        assertEquals(
            "Keep 70 review-card sides in review, including 30 cards in both languages, and finish 10 stories",
            EvolutionStage.MASTER.unlockHint
        )
    }

    @Test
    fun quietCommuterBadgeNeverPenalizesQuietUsers() {
        val quietUser = MasterySnapshot(1, 0, false, 0, quietModeSessions = 2, 0, 0, 0, 1, 0, 0)
        assertTrue("b_quiet" in MasteryIncentives.earnedBadgeIds(quietUser))
    }

    @Test
    fun weeklyRhythmBonusRequiresFiveActiveDays() {
        val fourDays = MasterySnapshot(
            completedEpisodes = 0, completedStories = 0, soundLabDone = false,
            toneDuelPasses = 0, quietModeSessions = 0, stableCards = 0,
            bridgeCards = 0, savedWords = 0, weeklyActiveDays = 4,
            totalGoodReviewsSession = 0, newCardsToday = 0
        )
        val fiveDays = fourDays.copy(weeklyActiveDays = 5)
        assertEquals(0, MasteryIncentives.computeMasteryScore(fourDays))
        assertEquals(50, MasteryIncentives.computeMasteryScore(fiveDays))
    }

    @Test
    fun sessionReviewCapIsNamedForOneSessionAndStillThirty() {
        assertEquals(30, MasteryIncentives.MAX_CREDITED_REVIEWS_PER_SESSION)
        val base = MasterySnapshot(
            completedEpisodes = 0, completedStories = 0, soundLabDone = false,
            toneDuelPasses = 0, quietModeSessions = 0, stableCards = 0,
            bridgeCards = 0, savedWords = 0, weeklyActiveDays = 0,
            totalGoodReviewsSession = 30, newCardsToday = 0
        )
        assertEquals(90, MasteryIncentives.computeMasteryScore(base))
        assertEquals(90, MasteryIncentives.computeMasteryScore(base.copy(totalGoodReviewsSession = 60)))
    }

    @Test
    fun badgeCriteriaAndStageHintsUsePlainEnglish() {
        assertEquals(6, MasteryIncentives.badges.size)
        MasteryIncentives.badges.forEach { badge ->
            assertTrue("${badge.badgeId} is missing unlock criteria", badge.criteria.isNotBlank())
            assertTrue("${badge.badgeId} criteria should not mention L0", !badge.criteria.contains("L0"))
            assertTrue("${badge.badgeId} criteria should not mention Ear-Only", !badge.criteria.contains("Ear-Only"))
        }
        assertEquals(
            "Finish Sound Lab",
            MasteryIncentives.badges.first { it.badgeId == "b_sound" }.criteria
        )
        assertEquals(
            "Start a Quiet Mode session",
            MasteryIncentives.badges.first { it.badgeId == "b_quiet" }.criteria
        )
        assertEquals("Tourist", EvolutionStage.TOURIST.titleEn)
        EvolutionStage.entries.forEach { stage ->
            assertTrue(stage.titleEn.isNotBlank())
            assertTrue(stage.unlockHint.isNotBlank())
            assertTrue(!stage.unlockHint.contains("stable cards"))
        }
    }

    @Test
    fun localSocialRepoRespectsHideRankingsFocusMode() {
        val repo = LocalOnlySocialBoardRepository()
        assertEquals(false, repo.isOnlineEnabled)
        assertTrue(repo.getWeeklyBoard(100, CompanionType.TRAM_CAT, EvolutionStage.COMMUTER, hideRankings = true).isEmpty())
        val board = repo.getWeeklyBoard(100, CompanionType.TRAM_CAT, EvolutionStage.COMMUTER, hideRankings = false)
        assertEquals(3, board.size)
        assertTrue(board.any { it.isSelf })
    }
}
