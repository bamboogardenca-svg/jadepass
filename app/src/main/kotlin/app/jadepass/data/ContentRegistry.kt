package app.jadepass.data

/**
 * Unified multi-line registry aggregating Line 1 (Hong Kong) through Line 5 (Cross-Border & Slang).
 *
 * Unfinished audio packs stay OUT of [activeLineIds] so release bundles NEVER ship silent audio,
 * while keeping all Kotlin content compile-verified and ready to flip ON per wave!
 *
 * Flip a line ON inside [activeLineIds] once its VoxCPM2 / verified .ogg pack merges and passes
 * `verify_kotlin_sync.py` + `check_audio_pack.py --strict`.
 */
object ContentRegistry {
    /** All 5 city lines active: 310/310 clipIds (284 unique Opus .ogg files) bundled offline across 25 episodes, 11 stories, 39 review cards (78/78 sides), and 26/28 share cards fully offline (2 Line-1 Cantonese sides still use TTS). */
    val activeLineIds: Set<String> = setOf("line_hk", "line_gz", "line_bj", "line_tw", "line_slang")

    val line1DidYouKnowEp01 = DidYouKnowPill(
        pillId = "dyk_ep01",
        title = "Why Hong Kong skips \"一杯\"",
        body = "In a busy cha chaan teng, locals just say 凍檸茶，唔該 (iced lemon tea, please) — speed counts! In Mandarin cafés, adding 一杯 (yì bēi, one cup) sounds natural and warm.",
        tag = "Culture"
    )

    val allLines: List<CityLine> = listOf(
        CityLine(
            lineId = "line_hk",
            lineNumber = 1,
            cityEn = "Hong Kong",
            cityShort = "Hong Kong",
            cityZh = "香港",
            subtitle = "Cha Chaan Teng & Temple St.",
            primaryLangTag = "zh-HK",
            defaultLens = StudyTrack.CANTO,
            guestSpeakerId = "A1_male_clear",
            guestName = "Wing",
            recommendationTag = "Start here",
            episodeIds = listOf("ep_01", "ep_02", "ep_03", "ep_04", "ep_05"),
            masterStampLabel = "Line 1 Master",
            masterStampGlyph = "玉"
        ),
        CityLine(
            lineId = "line_gz",
            lineNumber = 2,
            cityEn = "Guangzhou",
            cityShort = "Guangzhou",
            cityZh = "廣州",
            subtitle = "Yum Cha & Old Arcades",
            primaryLangTag = "zh-HK",
            defaultLens = StudyTrack.CANTO,
            guestSpeakerId = "G1_uncle_bo",
            guestName = "Uncle Bo · 波叔",
            recommendationTag = "HK vs GZ",
            episodeIds = listOf("ep_06", "ep_07", "ep_08", "ep_09", "ep_10"),
            masterStampLabel = "GZ Pass",
            masterStampGlyph = "茶"
        ),
        CityLine(
            lineId = "line_bj",
            lineNumber = 3,
            cityEn = "Beijing",
            cityShort = "Beijing",
            cityZh = "北京",
            subtitle = "Hutongs & Subway Life",
            primaryLangTag = "zh-CN",
            defaultLens = StudyTrack.MANDO,
            guestSpeakerId = "B1_auntie_zhang",
            guestName = "Auntie Zhang · 張姨",
            recommendationTag = "Mandarin 1st",
            episodeIds = listOf("ep_11", "ep_12", "ep_13", "ep_14", "ep_15"),
            masterStampLabel = "BJ Pass",
            masterStampGlyph = "北"
        ),
        CityLine(
            lineId = "line_tw",
            lineNumber = 4,
            cityEn = "Taipei",
            cityShort = "Taipei",
            cityZh = "台北",
            subtitle = "Night Market & 7-ELEVEN",
            primaryLangTag = "zh-TW",
            defaultLens = StudyTrack.MANDO,
            guestSpeakerId = "T1_xiao_lin",
            guestName = "Xiao Lin · 小林",
            recommendationTag = "CN vs TW",
            episodeIds = listOf("ep_16", "ep_17", "ep_18", "ep_19", "ep_20"),
            masterStampLabel = "TW Pass",
            masterStampGlyph = "台"
        ),
        CityLine(
            lineId = "line_slang",
            lineNumber = 5,
            cityEn = "Cross-Border",
            cityShort = "Cross-Border",
            cityZh = "深港",
            subtitle = "Slang, Particles & KTV",
            primaryLangTag = "zh-HK",
            defaultLens = StudyTrack.BRIDGE,
            guestSpeakerId = "A1_male_clear",
            guestName = "All-Star Chat",
            recommendationTag = "Finale",
            episodeIds = listOf("ep_21", "ep_22", "ep_23", "ep_24", "ep_25"),
            masterStampLabel = "5-City Master",
            masterStampGlyph = "通"
        )
    )

    val activeLines: List<CityLine>
        get() = allLines.filter { it.lineId in activeLineIds }

    val allEpisodes: List<ChatEpisode> by lazy {
        SeedContent.episodes + Line2Content.episodes + Line3Content.episodes + Line4Content.episodes + Line5Content.episodes
    }

    val activeEpisodes: List<ChatEpisode>
        get() = allEpisodes.filter { it.lineId in activeLineIds }

    val allEpisodesById: Map<String, ChatEpisode> by lazy {
        allEpisodes.associateBy { it.episodeId }
    }

    val allEpisodeIds: List<String> by lazy {
        allLines.flatMap { it.episodeIds }
    }

    val activeEpisodeIds: List<String>
        get() = activeLines.flatMap { it.episodeIds }

    val allStories: List<PocketStory> by lazy {
        StoryContent.stories + Line2Content.stories + Line3Content.stories + Line4Content.stories + Line5Content.stories
    }

    val activeStories: List<PocketStory>
        get() = allStories.filter { it.lineId in activeLineIds }

    val allShareCards: List<BridgeSharePayload> by lazy {
        SeedContent.shareCards + Line2Content.shareCards + Line3Content.shareCards + Line4Content.shareCards + Line5Content.shareCards
    }

    val activeShareCards: List<BridgeSharePayload>
        get() = allShareCards.filter { it.lineId in activeLineIds }

    val allReviewCards: List<ReviewCardItem> by lazy {
        SeedContent.reviewCards + Line2Content.reviewCards + Line3Content.reviewCards + Line4Content.reviewCards + Line5Content.reviewCards
    }

    val allReviewCardsByKey: Map<String, ReviewCardItem> by lazy {
        allReviewCards.associateBy { it.cardKey }
    }

    val activeReviewCards: List<ReviewCardItem>
        get() = allReviewCards.filter { it.lineId in activeLineIds }

    val allXRayItems: List<XRayLabItem> by lazy {
        StoryContent.xrayLabItems + Line2Content.xrayItems + Line5Content.xrayItems + XRayMoreContent.items
    }

    val activeXRayItems: List<XRayLabItem>
        get() = allXRayItems

    fun lineById(lineId: String): CityLine =
        allLines.firstOrNull { it.lineId == lineId } ?: allLines.first()

    /** Computes which review cards are unlocked for a learner (prevents Day-1 39-card dump!). */
    fun unlockedReviewCards(
        completedEpisodeIds: Set<String>,
        hasOnboarded: Boolean,
        alreadyStudiedKeys: Set<String> = emptySet(),
        includeInactiveLines: Boolean = false
    ): List<ReviewCardItem> {
        val pool = if (includeInactiveLines) allReviewCards else activeReviewCards
        return pool.filter { card ->
            val unlock = card.unlockEpisodeId
            card.cardKey in alreadyStudiedKeys ||
                unlock == null ||
                unlock in completedEpisodeIds ||
                (unlock == "ep_01" && hasOnboarded)
        }
    }

    /** Groups passport stamps by CityLine (includes ep_01 onboarding stop). */
    fun groupedStamps(
        completedEpisodeIds: Set<String>,
        includeInactiveLines: Boolean = false
    ): List<Pair<CityLine, List<PassportStamp>>> {
        val lines = if (includeInactiveLines) allLines else activeLines
        return lines.map { line ->
            val stamps = line.episodeIds.map { epId ->
                if (epId == "ep_01") {
                    PassportStamp(
                        stampId = "stamp_ep_01",
                        episodeId = "ep_01",
                        label = "Tea House",
                        zhGlyph = "茶",
                        unlocked = "ep_01" in completedEpisodeIds,
                        lineId = "line_hk",
                        didYouKnow = line1DidYouKnowEp01
                    )
                } else {
                    val ep = allEpisodesById[epId]
                    PassportStamp(
                        stampId = "stamp_$epId",
                        episodeId = epId,
                        label = ep?.stampLabel ?: epId,
                        zhGlyph = ep?.stampGlyph ?: "玉",
                        unlocked = epId in completedEpisodeIds,
                        lineId = line.lineId,
                        didYouKnow = ep?.didYouKnow
                    )
                }
            }
            line to stamps
        }
    }
}
