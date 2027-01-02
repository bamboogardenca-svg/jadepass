package app.jadepass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Line2To5ToneRenderingRegressionTest {

    private val lines2to5Ids = setOf("line_gz", "line_bj", "line_tw", "line_slang")

    private fun render(groups: List<WordGroup>, script: ScriptProfile): String =
        groups.joinToString("") { group ->
            group.syllables.joinToString("") { it.resolveHanzi(script) } +
                (group.trailingPunctuation ?: "")
        }

    private fun isHanzi(ch: Char): Boolean =
        ch in '\u3400'..'\u4DBF' || ch in '\u4E00'..'\u9FFF'

    private fun readingFromGroups(groups: List<WordGroup>): String =
        groups.flatMap { it.syllables }.joinToString(" ") { it.surfaceReading }

    private fun assertSameScriptShape(hk: String, sc: String, label: String) {
        assertTrue("$label HK/SC rendered length differs: $hk vs $sc", hk.length == sc.length)
        for (i in hk.indices) {
            val h = hk[i]
            val s = sc[i]
            assertTrue("$label script alignment mismatch at $i: $hk vs $sc", isHanzi(h) == isHanzi(s))
            if (!isHanzi(h)) {
                assertTrue("$label non-Hanzi char mismatch at $i: $hk vs $sc", h == s)
            }
        }
    }

    private fun assertStructuredSyllables(groups: List<WordGroup>, label: String) {
        assertTrue("$label groups must not be empty", groups.isNotEmpty())
        groups.forEach { group ->
            assertNull("$label entryUid must stay null (non-interactive)", group.entryUid)
            assertTrue("$label group must have syllables", group.syllables.isNotEmpty())
            group.syllables.forEach { syl ->
                assertFalse("$label isMasteredDemo must be false", syl.isMasteredDemo)
                assertEquals("$label hanziTw must equal hanziHk", syl.hanziHk, syl.hanziTw)
                assertTrue(
                    "$label hanziHk/hanziSc lengths differ: '${syl.hanziHk}' / '${syl.hanziSc}'",
                    syl.hanziHk.length == syl.hanziSc.length
                )
                val hkHanzi = syl.hanziHk.count { isHanzi(it) }
                val scHanzi = syl.hanziSc.count { isHanzi(it) }
                val hasLatin = syl.hanziHk.any { it in 'A'..'Z' || it in 'a'..'z' }
                val digitCount = syl.hanziHk.count { it in '0'..'9' }
                val shapeOk = when {
                    hkHanzi > 0 -> hkHanzi == 1 && scHanzi == 1 && !hasLatin && digitCount == 0
                    hasLatin -> hkHanzi == 0 && scHanzi == 0 && digitCount == 0
                    digitCount > 0 -> hkHanzi == 0 && scHanzi == 0 && digitCount == 1
                    else -> false
                }
                assertTrue("$label invalid syllable glyph shape: '${syl.hanziHk}' / '${syl.hanziSc}'", shapeOk)
                assertTrue("$label blank citation reading for '${syl.hanziHk}'", syl.citationReading.isNotBlank())
                assertTrue("$label blank surface reading for '${syl.hanziHk}'", syl.surfaceReading.isNotBlank())
                val forbidden = "，。！？、；：,.!?;:"
                assertTrue(
                    "$label citation reading contains separator: '${syl.citationReading}'",
                    syl.citationReading.none { it.isWhitespace() || it in forbidden }
                )
                assertTrue(
                    "$label surface reading contains separator: '${syl.surfaceReading}'",
                    syl.surfaceReading.none { it.isWhitespace() || it in forbidden }
                )
            }
        }
    }

    @Test
    fun allLine2To5EpisodeTurnsHavePerSyllableToneMetadataAndExactText() {
        val episodes = listOf(
            Line2Content.episodes,
            Line3Content.episodes,
            Line4Content.episodes,
            Line5Content.episodes
        ).flatten()
        assertEquals(20, episodes.size)

        var turnSets = 0
        for (episode in episodes) {
            assertTrue("${episode.episodeId} lineId", episode.lineId in lines2to5Ids)
            val lessons = listOf(episode.canto to false, episode.mando to true)
            for ((lesson, isMando) in lessons) {
                val turns = listOf(
                    Triple(lesson.turn1Groups, lesson.turn1Tts, lesson.turn1Reading),
                    Triple(lesson.turn2Groups, lesson.turn2Tts, lesson.turn2Reading)
                )
                turns.forEachIndexed { index, (groups, tts, reading) ->
                    val label = "${episode.episodeId} ${if (isMando) "mando" else "canto"} turn${index + 1}"
                    assertStructuredSyllables(groups, label)
                    val hk = render(groups, ScriptProfile.HK_TRAD)
                    val tw = render(groups, ScriptProfile.TW_TRAD)
                    val sc = render(groups, ScriptProfile.CN_SIMP)
                    assertEquals("$label TW must equal HK text", hk, tw)
                    val expectedScript =
                        if (isMando && lesson.langTag == "zh-CN") ScriptProfile.CN_SIMP
                        else ScriptProfile.HK_TRAD
                    assertEquals("$label TTS text must match content script", tts, render(groups, expectedScript))
                    assertSameScriptShape(hk, sc, label)

                    val reparsed = ToneLineParser.parse(hk, sc, reading, isMando)
                    assertFalse("$label reparse fell back: ${reparsed.issues}", reparsed.usedFallback)
                    val isManualLine2Ep06CantoTurn1 =
                        episode.episodeId == "ep_06" && !isMando && index == 0
                    if (!isManualLine2Ep06CantoTurn1) {
                        assertEquals("$label roundtrip groups", groups, reparsed.groups)
                    }
                    turnSets++
                }
            }
        }
        assertEquals(80, turnSets)
    }

    @Test
    fun allLine2To5StoryParagraphsHavePerSyllableToneMetadataAndExactText() {
        val paragraphs = listOf(
            Line2Content.stories,
            Line3Content.stories,
            Line4Content.stories,
            Line5Content.stories
        ).flatten().flatMap { it.paragraphs }
        assertEquals(24, paragraphs.size)

        var groupSets = 0
        for (paragraph in paragraphs) {
            val cantoLabel = "${paragraph.paragraphId} canto"
            val mandoLabel = "${paragraph.paragraphId} mando"
            assertStructuredSyllables(paragraph.cantoGroups, cantoLabel)
            assertStructuredSyllables(paragraph.mandoGroups, mandoLabel)

            val cantoHk = render(paragraph.cantoGroups, ScriptProfile.HK_TRAD)
            val cantoSc = render(paragraph.cantoGroups, ScriptProfile.CN_SIMP)
            val cantoTw = render(paragraph.cantoGroups, ScriptProfile.TW_TRAD)
            assertEquals("$cantoLabel TW must equal HK text", cantoHk, cantoTw)
            assertEquals("$cantoLabel canto TTS text", paragraph.cantoTts, cantoHk)
            assertSameScriptShape(cantoHk, cantoSc, cantoLabel)
            val cantoReparsed = ToneLineParser.parse(
                cantoHk,
                cantoSc,
                readingFromGroups(paragraph.cantoGroups),
                isMando = false
            )
            assertFalse("$cantoLabel reparse fell back: ${cantoReparsed.issues}", cantoReparsed.usedFallback)
            assertEquals("$cantoLabel roundtrip groups", paragraph.cantoGroups, cantoReparsed.groups)

            val mandoHk = render(paragraph.mandoGroups, ScriptProfile.HK_TRAD)
            val mandoSc = render(paragraph.mandoGroups, ScriptProfile.CN_SIMP)
            val mandoTw = render(paragraph.mandoGroups, ScriptProfile.TW_TRAD)
            assertEquals("$mandoLabel TW must equal HK text", mandoHk, mandoTw)
            val mandoExpectedScript =
                if (paragraph.mandoLangTag == "zh-TW") ScriptProfile.HK_TRAD else ScriptProfile.CN_SIMP
            assertEquals(
                "$mandoLabel mando TTS text",
                paragraph.mandoTts,
                render(paragraph.mandoGroups, mandoExpectedScript)
            )
            assertSameScriptShape(mandoHk, mandoSc, mandoLabel)
            val mandoReparsed = ToneLineParser.parse(
                mandoHk,
                mandoSc,
                readingFromGroups(paragraph.mandoGroups),
                isMando = true
            )
            assertFalse("$mandoLabel reparse fell back: ${mandoReparsed.issues}", mandoReparsed.usedFallback)
            assertEquals("$mandoLabel roundtrip groups", paragraph.mandoGroups, mandoReparsed.groups)

            groupSets += 2
        }
        assertEquals(48, groupSets)
    }

    @Test
    fun allLine2To5ReviewSidesHavePerSyllableToneMetadataAndExactText() {
        val cards = listOf(
            Line2Content.reviewCards,
            Line3Content.reviewCards,
            Line4Content.reviewCards,
            Line5Content.reviewCards
        ).flatten()
        assertEquals(32, cards.size)

        var sideCount = 0
        for (card in cards) {
            assertTrue("${card.cardKey} lineId", card.lineId in lines2to5Ids)
            val sides = listOf(card.canto to false, card.mando to true)
            for ((side, isMando) in sides) {
                val label = "${card.cardKey} ${if (isMando) "mando" else "canto"}"
                assertStructuredSyllables(side.groups, label)
                val hk = render(side.groups, ScriptProfile.HK_TRAD)
                val tw = render(side.groups, ScriptProfile.TW_TRAD)
                val sc = render(side.groups, ScriptProfile.CN_SIMP)
                assertEquals("$label TW must equal HK text", hk, tw)
                val expectedScript =
                    if (side.langTag == "zh-CN") ScriptProfile.CN_SIMP else ScriptProfile.HK_TRAD
                assertEquals("$label ttsText must match content script", side.ttsText, render(side.groups, expectedScript))
                assertSameScriptShape(hk, sc, label)

                val reparsed = ToneLineParser.parse(hk, sc, readingFromGroups(side.groups), isMando)
                assertFalse("$label reparse fell back: ${reparsed.issues}", reparsed.usedFallback)
                assertEquals("$label roundtrip groups", side.groups, reparsed.groups)
                sideCount++
            }
        }
        assertEquals(64, sideCount)
    }

    @Test
    fun line2To5KnownEdgeCasesCarryExpectedToneMetadata() {
        val ep06 = Line2Content.episodes.first { it.episodeId == "ep_06" }
        val ep06Mando = ep06.mando.turn1Groups.flatMap { it.syllables }
        assertEquals(
            listOf("zhè", "lǐ", "zuò", "mǎn", "le", "pīn", "zhuō", "xíng", "ma"),
            ep06Mando.map { it.surfaceReading }
        )
        assertEquals(AcousticTone.NEUTRAL, ep06Mando.last().tone)
        assertEquals("这里坐满了，拼桌行吗？", render(ep06.mando.turn1Groups, ScriptProfile.CN_SIMP))

        val ep11 = Line3Content.episodes.first { it.episodeId == "ep_11" }
        val erhua = ep11.mando.turn1Groups.flatMap { it.syllables }
        assertEquals("兒", erhua[6].hanziHk)
        assertEquals("儿", erhua[6].hanziSc)
        assertEquals("r", erhua[6].surfaceReading)
        assertEquals(AcousticTone.NEUTRAL, erhua[6].tone)

        val ep18 = Line4Content.episodes.first { it.episodeId == "ep_18" }
        assertTrue("ep18 turn2Reading should keep fat6 cin4*2 literal", ep18.canto.turn2Reading.contains("fat6 cin4*2"))
        val ep18Canto = ep18.canto.turn2Groups
        assertEquals(listOf("？", "，", "！"), ep18Canto.map { it.trailingPunctuation })
        val changedTone = ep18Canto.flatMap { it.syllables }.last()
        assertEquals("錢", changedTone.hanziHk)
        assertEquals("钱", changedTone.hanziSc)
        assertEquals("cin4", changedTone.citationReading)
        assertEquals("cin2", changedTone.surfaceReading)
        assertEquals(AcousticTone.RISE, changedTone.tone)
        assertFalse(changedTone.isCheckedTone)

        val m71 = Line4Content.stories.first { it.storyId == "story_midnight_711" }
            .paragraphs.first { it.paragraphId == "m7_1" }
        val shiEr = m71.mandoGroups.flatMap { it.syllables }.map { it.surfaceReading }
        assertTrue("Expected shí'èr split in $shiEr", shiEr.containsAll(listOf("shí", "èr")))

        val ep22 = Line5Content.episodes.first { it.episodeId == "ep_22" }
        val like = ep22.canto.turn1Groups.flatMap { it.syllables }.last()
        assertEquals(" Like", like.hanziHk)
        assertEquals("Like", like.surfaceReading)
        assertEquals(AcousticTone.NEUTRAL, like.tone)
        val ep22MandoSyllables = ep22.mando.turn1Groups.flatMap { it.syllables }
        val yyds = ep22MandoSyllables.single { it.hanziHk == "yyds" }
        assertEquals("yyds", yyds.surfaceReading)
        assertEquals(AcousticTone.NEUTRAL, yyds.tone)
        val digits = ep22MandoSyllables.filter { it.hanziHk == "6" }
        assertEquals(3, digits.size)
        assertEquals(listOf("liù", "liù", "liù"), digits.map { it.surfaceReading })
        assertEquals(listOf(AcousticTone.FALL, AcousticTone.FALL, AcousticTone.FALL), digits.map { it.tone })

        val ep23 = Line5Content.episodes.first { it.episodeId == "ep_23" }
        val quoted = ep23.mando.turn1Groups.flatMap { it.syllables }.single { it.hanziHk == "“是”" }
        assertEquals("shì", quoted.surfaceReading)
        assertEquals(AcousticTone.FALL, quoted.tone)
        assertEquals("你知道嗎，一個“是”字換個語氣詞，感覺差好遠！", render(ep23.mando.turn1Groups, ScriptProfile.HK_TRAD))

        val revSaijat = Line5Content.reviewCards.first { it.cardKey == "rev_saijat" }
        val singleYyds = revSaijat.mando.groups.single().syllables.single()
        assertEquals("yyds", singleYyds.hanziHk)
        assertEquals(AcousticTone.NEUTRAL, singleYyds.tone)
        assertEquals("yyds", render(revSaijat.mando.groups, ScriptProfile.CN_SIMP))
    }
}
