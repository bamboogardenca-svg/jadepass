package app.jadepass.social

/**
 * Locked Wave 5 incentive domain (pure JVM, 100% offline-capable):
 * - HK/TW vinyl-toy animal companions (Stages 1–5 on REAL mastery, zero empty XP)
 * - Transit Tokens spent on accessories & Smartcard skins (no pay-to-win)
 * - Skill-based badges (including Quiet Commuter!)
 * - Anti-grind Mastery Score calculator (per-session cap on raw repeats)
 * - Optional SocialBoardRepository interface (Wave 5a local-only; Wave 5b opt-in pods/cohorts)
 */

enum class CompanionType(val titleEn: String, val titleZh: String, val tagline: String) {
    TRAM_CAT("Tram Cat", "叮叮貓", "Chill Hong Kong tram-rider tabby"),
    LANTERN_FOX("Lantern Fox", "燈籠狐", "Witty Taipei night-market fox"),
    RED_PANDA("Dim Sum Panda", "點心熊貓", "Cozy tea-house foodie"),
    INK_CRANE("Ink Crane", "墨鶴", "Minimalist paper-fold calm")
}

enum class EvolutionStage(val stageNum: Int, val titleEn: String, val titleZh: String, val unlockHint: String) {
    TOURIST(1, "Tourist", "遊客", "Finish Day 1 onboarding"),
    COMMUTER(2, "Commuter", "常客", "Complete 3+ episodes"),
    LOCAL(3, "Local", "街坊", "Keep 25 review-card sides in review, or finish 2 stories + Sound Lab"),
    BRIDGE_WALKER(4, "Bridge Walker", "雙語通", "Keep 50 review-card sides in review and complete 20 cards in both Cantonese and Mandarin"),
    MASTER(5, "JadePass Master", "玉通", "Keep 70 review-card sides in review, including 30 cards in both languages, and finish 10 stories")
}

enum class CosmeticSlot { ACCESSORY, CARD_SKIN }

data class CosmeticItem(
    val itemId: String,
    val slot: CosmeticSlot,
    val label: String,
    val glyph: String,
    val tokenCost: Int
)

data class BadgeDef(
    val badgeId: String,
    val title: String,
    val zhGlyph: String,
    val criteria: String
)

data class MasterySnapshot(
    val completedEpisodes: Int,
    val completedStories: Int,
    val soundLabDone: Boolean,
    val toneDuelPasses: Int,
    val quietModeSessions: Int,
    val stableCards: Int,
    val bridgeCards: Int,
    val savedWords: Int,
    val weeklyActiveDays: Int,
    val totalGoodReviewsSession: Int,
    val newCardsToday: Int
)

data class SocialStandingRow(
    val alias: String,
    val companion: CompanionType,
    val stage: EvolutionStage,
    val weeklyScore: Int,
    val isSelf: Boolean
)

/**
 * Clean boundary isolating Wave 5b optional online Friend Pods / Cohort Boards.
 * Default Wave 5a uses [LocalOnlySocialBoardRepository] — zero accounts, zero network!
 */
interface SocialBoardRepository {
    val isOnlineEnabled: Boolean
    fun getWeeklyBoard(selfScore: Int, selfCompanion: CompanionType, selfStage: EvolutionStage, hideRankings: Boolean): List<SocialStandingRow>
}

class LocalOnlySocialBoardRepository : SocialBoardRepository {
    override val isOnlineEnabled: Boolean = false

    override fun getWeeklyBoard(
        selfScore: Int,
        selfCompanion: CompanionType,
        selfStage: EvolutionStage,
        hideRankings: Boolean
    ): List<SocialStandingRow> {
        if (hideRankings) return emptyList()
        // Honest offline ghost pacer benchmarks (explicitly labeled as Pace Benchmarks, not fake players!)
        return listOf(
            SocialStandingRow("You (Personal)", selfCompanion, selfStage, selfScore, isSelf = true),
            SocialStandingRow("Steady Pace Goal", CompanionType.LANTERN_FOX, EvolutionStage.COMMUTER, 150, isSelf = false),
            SocialStandingRow("Casual Pace Goal", CompanionType.INK_CRANE, EvolutionStage.TOURIST, 75, isSelf = false)
        ).sortedByDescending { it.weeklyScore }
    }
}

object MasteryIncentives {
    /** Anti-cramming cap for one review session (Good/Easy grades beyond 30 in a session do not score). */
    const val MAX_CREDITED_REVIEWS_PER_SESSION = 30

    // Stage thresholds. MasterySnapshot.stableCards counts stable review-card SIDES (max 78:
    // 39 paired cards x _yue/_cmn); bridgeCards counts cards whose _yue and _cmn sides are both stable (max 39).
    const val LOCAL_MIN_STABLE_SIDES = 25
    const val LOCAL_MIN_STORIES = 2
    const val BRIDGE_MIN_STABLE_SIDES = 50
    const val BRIDGE_MIN_BRIDGE_CARDS = 20
    const val MASTER_MIN_STABLE_SIDES = 70
    const val MASTER_MIN_BRIDGE_CARDS = 30
    const val MASTER_MIN_STORIES = 10

    val cosmetics: List<CosmeticItem> = listOf(
        CosmeticItem("acc_tea", CosmeticSlot.ACCESSORY, "Iced Lemon Tea", "檸", 0),
        CosmeticItem("acc_phones", CosmeticSlot.ACCESSORY, "Studio Headphones", "♪", 40),
        CosmeticItem("acc_shades", CosmeticSlot.ACCESSORY, "HK Sunglasses", "墨", 65),
        CosmeticItem("acc_boba", CosmeticSlot.ACCESSORY, "Bubble Tea Cup", "珠", 90),
        CosmeticItem("acc_fan", CosmeticSlot.ACCESSORY, "Folding Paper Fan", "扇", 120),
        CosmeticItem("skin_jade", CosmeticSlot.CARD_SKIN, "Classic Jade", "玉", 0),
        CosmeticItem("skin_mongkok", CosmeticSlot.CARD_SKIN, "Rainy Mong Kok", "旺", 80),
        CosmeticItem("skin_taipei", CosmeticSlot.CARD_SKIN, "Taipei Lantern", "燈", 100),
        CosmeticItem("skin_paper", CosmeticSlot.CARD_SKIN, "Paper Tea House", "紙", 60)
    )

    val badges: List<BadgeDef> = listOf(
        BadgeDef("b_line1", "5-Stop Explorer", "線", "Complete 5+ episodes"),
        BadgeDef("b_sound", "Tone Ear", "音", "Finish Sound Lab"),
        BadgeDef("b_reader", "Night Reader", "讀", "Finish a Pocket Cinema story"),
        BadgeDef("b_duel", "Pitch Tracer", "調", "Pass a Tone Duel drill"),
        BadgeDef("b_quiet", "Quiet Commuter", "靜", "Start a Quiet Mode session"),
        BadgeDef("b_vocab", "Deck Builder", "詞", "Save 5+ words")
    )

    fun nextStage(current: EvolutionStage): EvolutionStage? =
        EvolutionStage.entries.firstOrNull { it.stageNum == current.stageNum + 1 }

    fun computeStage(snapshot: MasterySnapshot): EvolutionStage = when {
        snapshot.stableCards >= MASTER_MIN_STABLE_SIDES &&
            snapshot.bridgeCards >= MASTER_MIN_BRIDGE_CARDS &&
            snapshot.completedStories >= MASTER_MIN_STORIES -> EvolutionStage.MASTER
        snapshot.stableCards >= BRIDGE_MIN_STABLE_SIDES &&
            snapshot.bridgeCards >= BRIDGE_MIN_BRIDGE_CARDS -> EvolutionStage.BRIDGE_WALKER
        snapshot.stableCards >= LOCAL_MIN_STABLE_SIDES ||
            (snapshot.completedStories >= LOCAL_MIN_STORIES && snapshot.soundLabDone) -> EvolutionStage.LOCAL
        snapshot.completedEpisodes >= 3 -> EvolutionStage.COMMUTER
        else -> EvolutionStage.TOURIST
    }

    /**
     * Anti-grind Mastery Score formula:
     * - New cards learned: +10 each
     * - Good/Easy reviews: +3 each, strictly capped at 30 per review session (cramming cannot beat steady learners!)
     * - Episodes / Stories completed: +25 each
     * - Tone lab / duel milestones: +15 each
     * - Weekly rhythm bonus (5 of the last 7 days active): +50
     */
    fun computeMasteryScore(snapshot: MasterySnapshot): Int {
        val creditedReviews = snapshot.totalGoodReviewsSession.coerceIn(0, MAX_CREDITED_REVIEWS_PER_SESSION)
        val rhythmBonus = if (snapshot.weeklyActiveDays >= 5) 50 else 0
        val soundScore = (if (snapshot.soundLabDone) 15 else 0) + (snapshot.toneDuelPasses.coerceAtMost(10) * 15)
        return (snapshot.newCardsToday.coerceAtLeast(0) * 10) +
            (creditedReviews * 3) +
            ((snapshot.completedEpisodes + snapshot.completedStories) * 25) +
            soundScore +
            rhythmBonus
    }

    /** Transit Tokens earned strictly from real mastery milestones (100% offline!). */
    fun computeEarnedTokens(snapshot: MasterySnapshot): Int {
        return (snapshot.completedEpisodes * 20) +
            (snapshot.completedStories * 30) +
            (if (snapshot.soundLabDone) 25 else 0) +
            (snapshot.toneDuelPasses.coerceAtMost(10) * 15) +
            (snapshot.savedWords * 5) +
            (snapshot.stableCards * 4)
    }

    fun earnedBadgeIds(snapshot: MasterySnapshot): Set<String> = buildSet {
        if (snapshot.completedEpisodes >= 5) add("b_line1")
        if (snapshot.soundLabDone) add("b_sound")
        if (snapshot.completedStories >= 1) add("b_reader")
        if (snapshot.toneDuelPasses >= 1) add("b_duel")
        if (snapshot.quietModeSessions >= 1) add("b_quiet")
        if (snapshot.savedWords >= 5) add("b_vocab")
    }
}
