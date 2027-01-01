package app.jadepass.data

import org.json.JSONException
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {

    private fun fullSnapshot(): BackupSnapshot = BackupSnapshot(
        exportedAtUtcMillis = 1_767_225_600_000L,
        prefs = StoredPrefs(
            primaryTrack = StudyTrack.MANDO,
            display = DisplaySettings(
                themeMode = ThemeMode.PAPER_TEA,
                rubyMode = RubyDisplayMode.ROMANIZATION_ONLY,
                toneMode = ToneDisplayMode.CVD_SAFE,
                script = ScriptProfile.TW_TRAD,
                slowAudio = true,
                quietMode = true,
                autoPlayAudio = false,
                readingTextSize = ReadingTextSize.EXTRA_LARGE
            ),
            hasOnboarded = true,
            companionName = "JADE_OWL",
            equippedAccessoryId = "acc_hat",
            equippedSkinId = "skin_lantern",
            hideRankings = true,
            activeLineId = "line_tw",
            hasUsedDictLongPress = true,
            hasUsedSlowLongPress = true,
            newCardQuotaDate = "2026-12-31",
            newCardsStudiedToday = 7,
            extraNewCardsGranted = 5,
            activeStudyDates = setOf("2026-12-31", "2026-12-25", "2026-12-30"),
            quietModeSessions = 4
        ),
        cards = listOf(
            FsrsCardEntity(
                cardKey = "rev_mgoi_yue",
                entryUid = "entry_mgoi",
                trackId = "yue",
                stability = 12.5,
                difficulty = 5.25,
                elapsedDays = 3.0,
                scheduledDays = 10L,
                reps = 4,
                lapses = 1,
                phase = "REVIEW",
                lastReviewUtcMillis = 1_700_000_000_000L,
                dueUtcMillis = 1_700_003_600_000L
            ),
            FsrsCardEntity(
                cardKey = "rev_mgoi_cmn",
                entryUid = "entry_mgoi",
                trackId = "cmn",
                stability = 0.0,
                difficulty = 0.0,
                elapsedDays = 0.0,
                scheduledDays = 0L,
                reps = 0,
                lapses = 0,
                phase = "NEW",
                lastReviewUtcMillis = null,
                dueUtcMillis = 1_700_000_000_000L
            )
        ),
        reviewLogs = listOf(
            ReviewLogEntity(
                id = 0,
                cardKey = "rev_mgoi_yue",
                reviewedAtUtcMillis = 1_700_000_000_000L,
                rating = 3,
                elapsedMillis = 4_200L,
                schedulerVersion = "fsrs-6"
            ),
            ReviewLogEntity(
                id = 0,
                cardKey = "rev_mgoi_cmn",
                reviewedAtUtcMillis = 1_700_000_100_000L,
                rating = 1,
                elapsedMillis = 0L,
                schedulerVersion = "fsrs-5"
            )
        ),
        savedWords = listOf(
            SavedWordEntity("entry_mgoi", 1_700_000_200_000L),
            SavedWordEntity("entry_tudou", 1_700_000_300_000L)
        ),
        lessonProgress = listOf(
            LessonProgressEntity("ep_02", 1_700_000_400_000L),
            LessonProgressEntity("ep_09", 1_700_000_500_000L)
        )
    )

    @Test
    fun encodeParseRoundTripPreservesAllFields() {
        val encoded = BackupJson.encode(fullSnapshot())

        // formatVersion stays 1 and activeStudyDates are emitted sorted.
        val rawRoot = JSONObject(encoded)
        assertEquals(1, rawRoot.getInt("formatVersion"))
        val datesArr = rawRoot.getJSONArray("activeStudyDates")
        assertEquals(listOf("2026-12-25", "2026-12-30", "2026-12-31"), (0 until datesArr.length()).map { datesArr.getString(it) })

        val parsed = BackupJson.parse(encoded)
        assertEquals(1, parsed.formatVersion)
        assertEquals(1_767_225_600_000L, parsed.exportedAtUtcMillis)
        assertEquals("MANDO", parsed.primaryTrack)
        assertTrue(parsed.hasOnboarded)
        assertEquals("JADE_OWL", parsed.companionName)
        assertEquals("acc_hat", parsed.equippedAccessoryId)
        assertEquals("skin_lantern", parsed.equippedSkinId)
        assertTrue(parsed.hasHideRankings)
        assertTrue(parsed.hideRankings)
        assertEquals("line_tw", parsed.activeLineId)
        assertTrue(parsed.hasUsedDictLongPress)
        assertTrue(parsed.hasUsedSlowLongPress)
        assertEquals("2026-12-31", parsed.newCardQuotaDate)
        assertEquals(7, parsed.newCardsStudiedToday)
        assertEquals(5, parsed.extraNewCardsGranted)
        assertEquals(setOf("2026-12-25", "2026-12-30", "2026-12-31"), parsed.activeStudyDates)
        assertTrue(parsed.hasQuietModeSessions)
        assertEquals(4, parsed.quietModeSessions)

        val display = parsed.display
        assertNotNull(display)
        assertEquals(
            ParsedDisplay(
                themeMode = "PAPER_TEA",
                rubyMode = "ROMANIZATION_ONLY",
                toneMode = "CVD_SAFE",
                script = "TW_TRAD",
                slowAudio = true,
                quietMode = true,
                autoPlayAudio = false,
                readingTextSize = "EXTRA_LARGE"
            ),
            display
        )

        assertEquals(2, parsed.cards.size)
        assertEquals(fullSnapshot().cards[0], parsed.cards[0])
        assertEquals(fullSnapshot().cards[1], parsed.cards[1])
        assertNull(parsed.cards[1].lastReviewUtcMillis)

        assertEquals(2, parsed.reviewLogs.size)
        assertEquals("rev_mgoi_yue", parsed.reviewLogs[0].cardKey)
        assertEquals(3, parsed.reviewLogs[0].rating)
        assertEquals(4_200L, parsed.reviewLogs[0].elapsedMillis)
        assertEquals("fsrs-6", parsed.reviewLogs[0].schedulerVersion)
        assertEquals("fsrs-5", parsed.reviewLogs[1].schedulerVersion)

        assertEquals(2, parsed.savedWords.size)
        assertEquals(SavedWordEntity("entry_mgoi", 1_700_000_200_000L), parsed.savedWords[0])
        assertEquals(2, parsed.lessonProgress.size)
        assertEquals(LessonProgressEntity("ep_09", 1_700_000_500_000L), parsed.lessonProgress[1])
    }

    @Test
    fun minimalVersionOneBackupParsesWithDefaults() {
        val parsed = BackupJson.parse("""{"formatVersion":1}""")
        assertEquals(1, parsed.formatVersion)
        assertEquals("", parsed.primaryTrack)
        assertFalse(parsed.hasOnboarded)
        assertEquals("", parsed.companionName)
        assertFalse(parsed.hasHideRankings)
        assertNull(parsed.activeStudyDates)
        assertFalse(parsed.hasQuietModeSessions)
        assertNull(parsed.display)
        assertTrue(parsed.cards.isEmpty())
        assertTrue(parsed.reviewLogs.isEmpty())
        assertTrue(parsed.savedWords.isEmpty())
        assertTrue(parsed.lessonProgress.isEmpty())
    }

    @Test
    fun unsupportedOrMissingFormatVersionIsRejected() {
        val v2 = assertThrows(IllegalArgumentException::class.java) {
            BackupJson.parse("""{"formatVersion":2}""")
        }
        assertEquals("Unsupported backup version: 2", v2.message)

        val missing = assertThrows(IllegalArgumentException::class.java) {
            BackupJson.parse("""{"primaryTrack":"CANTO"}""")
        }
        assertEquals("Unsupported backup version: 0", missing.message)
    }

    @Test
    fun invalidCardMetricsAreRejected() {
        fun backupWithCard(cardJson: String) = """{"formatVersion":1,"fsrsCards":[$cardJson]}"""

        val base = """{"cardKey":"k","entryUid":"e","trackId":"yue","stability":1.0,"difficulty":1.0,""" +
            """"elapsedDays":1.0,"scheduledDays":1,"reps":1,"lapses":0,"phase":"REVIEW","dueUtcMillis":1}"""

        val badStability = assertThrows(IllegalArgumentException::class.java) {
            BackupJson.parse(backupWithCard(base.replace("\"stability\":1.0", "\"stability\":-0.5")))
        }
        assertEquals("Invalid stability in backup", badStability.message)

        val nonFiniteStability = assertThrows(IllegalArgumentException::class.java) {
            BackupJson.parse(backupWithCard(base.replace("\"stability\":1.0", "\"stability\":\"NaN\"")))
        }
        assertEquals("Invalid stability in backup", nonFiniteStability.message)

        val badDifficulty = assertThrows(IllegalArgumentException::class.java) {
            BackupJson.parse(backupWithCard(base.replace("\"difficulty\":1.0", "\"difficulty\":-1.0")))
        }
        assertEquals("Invalid difficulty in backup", badDifficulty.message)

        val badElapsed = assertThrows(IllegalArgumentException::class.java) {
            BackupJson.parse(backupWithCard(base.replace("\"elapsedDays\":1.0", "\"elapsedDays\":-2.0")))
        }
        assertEquals("Invalid elapsedDays in backup", badElapsed.message)

        // Malformed non-numeric text is rejected during double parsing.
        assertThrows(JSONException::class.java) {
            BackupJson.parse(backupWithCard(base.replace("\"stability\":1.0", "\"stability\":\"abc\"")))
        }
        // Missing required card fields are rejected too.
        assertThrows(JSONException::class.java) {
            BackupJson.parse(backupWithCard("""{"cardKey":"k"}"""))
        }
    }

    @Test
    fun cardNumericClampsAndLegacyDefaultsArePreserved() {
        val raw = """{
            "formatVersion": 1,
            "fsrsCards": [{
                "cardKey":"rev_a_yue","entryUid":"e","trackId":"yue",
                "stability":2.0,"difficulty":3.0,"elapsedDays":4.0,
                "scheduledDays":-5,"reps":-2,"lapses":-3,"phase":"REVIEW",
                "lastReviewUtcMillis":null,"dueUtcMillis":10
            }],
            "reviewLogs": [{
                "cardKey":"rev_a_yue","reviewedAtUtcMillis":99,"rating":4,"elapsedMillis":-8
            }]
        }"""
        val parsed = BackupJson.parse(raw)
        val card = parsed.cards.single()
        assertEquals(0L, card.scheduledDays)
        assertEquals(0, card.reps)
        assertEquals(0, card.lapses)
        assertNull(card.lastReviewUtcMillis)
        val log = parsed.reviewLogs.single()
        assertEquals(0L, log.elapsedMillis)
        assertEquals("fsrs-6", log.schedulerVersion)
    }

    @Test
    fun reviewLogRatingMustBeOneThroughFour() {
        fun backupWithRating(rating: Int) =
            """{"formatVersion":1,"reviewLogs":[{"cardKey":"k","reviewedAtUtcMillis":1,"rating":$rating,"elapsedMillis":1}]}"""

        listOf(0, 5, -1).forEach { bad ->
            val ex = assertThrows(IllegalArgumentException::class.java) {
                BackupJson.parse(backupWithRating(bad))
            }
            assertEquals("Invalid rating $bad in reviewLogs", ex.message)
        }
        listOf(1, 2, 3, 4).forEach { good ->
            assertEquals(good, BackupJson.parse(backupWithRating(good)).reviewLogs.single().rating)
        }
    }

    @Test
    fun backupSizeCapAllowsExactlyTwentyMegabytesAndRejectsOneByteMore() {
        val twentyMb = 20L * 1024L * 1024L
        assertEquals(twentyMb, BackupJson.MAX_BACKUP_BYTES)
        BackupJson.requireWithinSizeLimit(twentyMb)

        val ex = assertThrows(IllegalStateException::class.java) {
            BackupJson.requireWithinSizeLimit(twentyMb + 1L)
        }
        assertEquals("Backup file exceeds 20 MB safety limit", ex.message)
    }

    @Test
    fun activeStudyDatesAreSanitizedAndAbsentArrayIsDistinguishedFromEmpty() {
        val raw = """{
            "formatVersion": 1,
            "activeStudyDates": ["2026-12-31", " 2026-12-30 ", "not-a-date", "", "2026-13-40", 123, "2026-12-25"]
        }"""
        assertEquals(
            setOf("2026-12-31", "2026-12-30", "2026-12-25"),
            BackupJson.parse(raw).activeStudyDates
        )

        assertEquals(emptySet<String>(), BackupJson.parse("""{"formatVersion":1,"activeStudyDates":[]}""").activeStudyDates)
        assertNull(BackupJson.parse("""{"formatVersion":1}""").activeStudyDates)
    }

    @Test
    fun restoreDisplaySettingsFallsBackToCurrentForInvalidOrMissingFields() {
        val current = DisplaySettings(
            themeMode = ThemeMode.PAPER_TEA,
            rubyMode = RubyDisplayMode.FSRS_FADE,
            toneMode = ToneDisplayMode.COLOR,
            script = ScriptProfile.HK_TRAD,
            slowAudio = true,
            quietMode = true,
            autoPlayAudio = false,
            readingTextSize = ReadingTextSize.LARGE
        )
        val raw = ParsedDisplay(
            themeMode = "NOT_A_THEME",
            rubyMode = "",
            toneMode = "CVD_SAFE",
            script = "NOT_A_SCRIPT",
            slowAudio = null,
            quietMode = false,
            autoPlayAudio = true,
            readingTextSize = "NOT_A_SIZE"
        )
        val restored = restoreDisplaySettings(current, raw)
        assertEquals(ThemeMode.PAPER_TEA, restored.themeMode)
        assertEquals(RubyDisplayMode.FSRS_FADE, restored.rubyMode)
        assertEquals(ToneDisplayMode.CVD_SAFE, restored.toneMode)
        assertEquals(ScriptProfile.HK_TRAD, restored.script)
        assertTrue(restored.slowAudio)
        assertFalse(restored.quietMode)
        assertTrue(restored.autoPlayAudio)
        assertEquals(ReadingTextSize.LARGE, restored.readingTextSize)

        val extraLarge = restoreDisplaySettings(
            current,
            raw.copy(themeMode = "NIGHT_MARKET", readingTextSize = "EXTRA_LARGE", script = "CN_SIMP")
        )
        assertEquals(ThemeMode.NIGHT_MARKET, extraLarge.themeMode)
        assertEquals(ReadingTextSize.EXTRA_LARGE, extraLarge.readingTextSize)
        assertEquals(ScriptProfile.CN_SIMP, extraLarge.script)
    }

    @Test
    fun planPrefsRestoreAppliesDisplayAfterPrimaryTrack() {
        val current = StoredPrefs(
            primaryTrack = StudyTrack.CANTO,
            display = DisplaySettings(script = ScriptProfile.HK_TRAD, readingTextSize = ReadingTextSize.STANDARD),
            hasOnboarded = true,
            companionName = "TRAM_CAT",
            equippedAccessoryId = "acc_tea",
            equippedSkinId = "skin_jade",
            hideRankings = true,
            activeLineId = "line_hk",
            hasUsedDictLongPress = true,
            newCardQuotaDate = "2026-12-30",
            newCardsStudiedToday = 8,
            extraNewCardsGranted = 2,
            activeStudyDates = setOf("2026-12-30"),
            quietModeSessions = 3
        )
        val parsed = BackupJson.parse(
            """{
                "formatVersion": 1,
                "primaryTrack": "MANDO",
                "hasOnboarded": false,
                "companionName": "  ",
                "equippedAccessoryId": "acc_hat",
                "hideRankings": false,
                "activeLineId": "",
                "hasUsedDictLongPress": false,
                "newCardQuotaDate": "",
                "newCardsStudiedToday": 1,
                "extraNewCardsGranted": 1,
                "display": {"script": "TW_TRAD", "readingTextSize": "EXTRA_LARGE"},
                "activeStudyDates": ["2026-12-25"]
            }"""
        )
        val restored = planPrefsRestore(current, parsed)
        // setPrimaryTrack(MANDO) would force CN_SIMP, then display restore sets TW_TRAD.
        assertEquals(StudyTrack.MANDO, restored.primaryTrack)
        assertEquals(ScriptProfile.TW_TRAD, restored.display.script)
        assertEquals(ReadingTextSize.EXTRA_LARGE, restored.display.readingTextSize)
        // true-only / non-blank-only restore semantics.
        assertTrue(restored.hasOnboarded)
        assertEquals("TRAM_CAT", restored.companionName)
        assertEquals("acc_hat", restored.equippedAccessoryId)
        assertEquals("skin_jade", restored.equippedSkinId)
        assertFalse(restored.hideRankings)
        assertEquals("line_hk", restored.activeLineId)
        assertTrue(restored.hasUsedDictLongPress)
        assertEquals("2026-12-30", restored.newCardQuotaDate)
        assertEquals(8, restored.newCardsStudiedToday)
        assertEquals(2, restored.extraNewCardsGranted)
        assertEquals(setOf("2026-12-25"), restored.activeStudyDates)
    }

    @Test
    fun planPrefsRestoreQuietModeSessionsOverridesDisplayDeltaWhenBackedUp() {
        val backedUp = BackupJson.parse(
            """{"formatVersion":1,"display":{"quietMode":true},"quietModeSessions":5}"""
        )
        val restored = planPrefsRestore(
            StoredPrefs(display = DisplaySettings(quietMode = false), quietModeSessions = 2),
            backedUp
        )
        assertTrue(restored.display.quietMode)
        // updateDisplay would increment 2 -> 3, then backed-up 5 overwrites it (no double count).
        assertEquals(5, restored.quietModeSessions)
    }

    @Test
    fun planPrefsRestoreQuietModeToggleCountsDeltaOnlyWhenCountMissing() {
        val quietOnNoCount = BackupJson.parse(
            """{"formatVersion":1,"display":{"quietMode":true}}"""
        )
        val onFromOff = planPrefsRestore(
            StoredPrefs(display = DisplaySettings(quietMode = false), quietModeSessions = 2),
            quietOnNoCount
        )
        assertTrue(onFromOff.display.quietMode)
        assertEquals(3, onFromOff.quietModeSessions)

        val onFromOn = planPrefsRestore(
            StoredPrefs(display = DisplaySettings(quietMode = true), quietModeSessions = 2),
            quietOnNoCount
        )
        assertEquals(2, onFromOn.quietModeSessions)

        val quietOff = BackupJson.parse(
            """{"formatVersion":1,"display":{"quietMode":false}}"""
        )
        val offFromOn = planPrefsRestore(
            StoredPrefs(display = DisplaySettings(quietMode = true), quietModeSessions = 2),
            quietOff
        )
        assertFalse(offFromOn.display.quietMode)
        assertEquals(2, offFromOn.quietModeSessions)

        val noDisplayMissingCount = BackupJson.parse("""{"formatVersion":1}""")
        val untouched = planPrefsRestore(
            StoredPrefs(display = DisplaySettings(quietMode = false), quietModeSessions = 2),
            noDisplayMissingCount
        )
        assertEquals(2, untouched.quietModeSessions)
        assertFalse(untouched.display.quietMode)
    }

    @Test
    fun planPrefsRestoreClampsBackedUpQuotaAndQuietCounts() {
        val parsed = BackupJson.parse(
            """{
                "formatVersion":1,
                "newCardQuotaDate":"2026-12-31",
                "newCardsStudiedToday":-4,
                "extraNewCardsGranted":-2,
                "quietModeSessions":-9
            }"""
        )
        val restored = planPrefsRestore(StoredPrefs(), parsed)
        assertEquals("2026-12-31", restored.newCardQuotaDate)
        assertEquals(0, restored.newCardsStudiedToday)
        assertEquals(0, restored.extraNewCardsGranted)
        assertEquals(0, restored.quietModeSessions)
    }
}
