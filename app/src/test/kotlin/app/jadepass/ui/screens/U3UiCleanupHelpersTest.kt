package app.jadepass.ui.screens

import app.jadepass.data.ChatHistoryItem
import app.jadepass.data.ChatLessonData
import app.jadepass.data.ChatReplyOption
import app.jadepass.data.ContentRegistry
import app.jadepass.data.ScriptProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class U3UiCleanupHelpersTest {

    @Test
    fun lockedEpisodeMessageZeroPadsBothEpisodeNumbers() {
        assertEquals("Complete Ep. 06 first to unlock Ep. 07", lockedEpisodeMessage("07"))
        assertEquals("Complete Ep. 01 first to unlock Ep. 02", lockedEpisodeMessage("02"))
        assertEquals("Complete Ep. 09 first to unlock Ep. 10", lockedEpisodeMessage("10"))
        for (n in 2..25) {
            val station = n.toString().padStart(2, '0')
            val previous = (n - 1).toString().padStart(2, '0')
            assertEquals(
                "Complete Ep. $previous first to unlock Ep. $station",
                lockedEpisodeMessage(station)
            )
        }
    }

    @Test
    fun lockedEpisodeMessageHandlesMalformedStationNumbersSafely() {
        assertEquals("Complete the previous episode first to unlock Ep. abc", lockedEpisodeMessage("abc"))
        assertEquals("Complete the previous episode first to unlock Ep. ", lockedEpisodeMessage(""))
        assertEquals("Complete the previous episode first to unlock Ep. 07x", lockedEpisodeMessage("07x"))
        assertEquals("Complete the previous episode first to unlock Ep. 01", lockedEpisodeMessage("01"))
        assertEquals("Complete the previous episode first to unlock Ep. 00", lockedEpisodeMessage("0"))
    }

    @Test
    fun sanitizeTtsFallbackTextStripsLeadingLabelsAndParentheticals() {
        assertEquals(
            "麻烦你 / 谢谢.",
            sanitizeTtsFallbackText("Mandarin: 麻烦你 (máfan nǐ) / 谢谢 (xièxie).")
        )
        assertEquals("不會!.", sanitizeTtsFallbackText("TW: 不會! (CN: 不客气)."))
        assertEquals("唔使客氣.", sanitizeTtsFallbackText("Cantonese: 唔使客氣 (m4 sai2 haak3 hei3)."))
        assertEquals("唔該!", sanitizeTtsFallbackText("HK: 唔該! (m4 goi1)"))
        assertEquals("不好", sanitizeTtsFallbackText("CN: 不好"))
        assertEquals("不好", sanitizeTtsFallbackText("cn: 不好"))
        assertEquals("不會", sanitizeTtsFallbackText("TW: CN: 不會"))
        assertEquals("薯仔", sanitizeTtsFallbackText("薯仔 (potato)"))
        assertEquals("土豆", sanitizeTtsFallbackText("土豆 (potato)"))
        assertEquals("土豆", sanitizeTtsFallbackText("土豆 (TW = peanut; 花生 = peanut)"))
        assertEquals("不會！", sanitizeTtsFallbackText("TW: 不會！（不客氣）"))
        assertEquals("佢食緊嘢", sanitizeTtsFallbackText("佢食緊嘢"))
        assertEquals("", sanitizeTtsFallbackText("   "))
        // Unmatched/only-parenthetical input falls back to the trimmed original.
        assertEquals("(only parens)", sanitizeTtsFallbackText("(only parens)"))
    }

    @Test
    fun shareCardPlaybackIdUsesExplicitClipIdOrStableContentFallback() {
        assertEquals("sc_hk_eat_yue", shareCardPlaybackId("hk", "sc_hk_eat_yue", "line_hk", "佢食緊嘢"))
        assertEquals("sc_cn_eat_cmn", shareCardPlaybackId("cn", "  sc_cn_eat_cmn  ", "line_hk", "他在吃东西"))

        val fallbackA = shareCardPlaybackId("hk", null, "line_tw", "地鐵")
        val fallbackB = shareCardPlaybackId("hk", null, "line_tw", "地鐵")
        val fallbackBlank = shareCardPlaybackId("hk", " ", "line_tw", "地鐵")
        assertEquals(fallbackA, fallbackB)
        assertEquals(fallbackA, fallbackBlank)
        assertFalse(fallbackA.contains("_0_"))
        assertNotEquals(fallbackA, shareCardPlaybackId("hk", null, "line_tw", "薯仔"))
        assertNotEquals(fallbackA, shareCardPlaybackId("hk", null, "line_bj", "地鐵"))
        assertNotEquals(fallbackA, shareCardPlaybackId("cn", null, "line_tw", "地鐵"))
    }

    @Test
    fun everyShareCardUsesItsExplicitStableClipIdForAllArms() {
        val shareCards = ContentRegistry.allShareCards
        assertEquals(28, shareCards.size)
        shareCards.forEachIndexed { idx, card ->
            assertNotNull("share[$idx] cantoClipId missing", card.cantoClipId)
            assertNotNull("share[$idx] mandoClipId missing", card.mandoClipId)
            assertEquals(
                card.cantoClipId,
                shareCardPlaybackId("hk", card.cantoClipId, card.lineId, card.cantoText)
            )
            assertEquals(
                card.mandoClipId,
                shareCardPlaybackId("cn", card.mandoClipId, card.lineId, card.mandoTextSc)
            )
            if (card.isTriBridge) {
                assertNotNull("share[$idx] thirdClipId missing", card.thirdClipId)
                assertEquals(
                    card.thirdClipId,
                    shareCardPlaybackId("third", card.thirdClipId, card.lineId, card.thirdText.orEmpty())
                )
            }
        }
    }

    @Test
    fun outgoingHistoryRemapsAcrossEp03AlternativeIds() {
        val ep03 = ContentRegistry.allEpisodesById.getValue("ep_03")
        val cantoZb = ep03.canto.turn2Options.first { it.id == "zb" }
        val cantoOk = ep03.canto.turn2Options.first { it.id == "ok" }
        assertEquals("zb", resolveChatHistoryOption(historyItem(cantoZb, ep03.canto), 2, ep03, ep03.mando)?.id)
        assertEquals("sb", resolveChatHistoryOption(historyItem(cantoOk, ep03.canto), 2, ep03, ep03.mando)?.id)
    }

    @Test
    fun outgoingHistoryRemapsAcrossEp05SwappedIds() {
        val ep05 = ContentRegistry.allEpisodesById.getValue("ep_05")
        val cantoAa = ep05.canto.turn2Options.first { it.id == "aa" }
        val cantoNext = ep05.canto.turn2Options.first { it.id == "next" }
        val toMando = { opt: ChatReplyOption ->
            resolveChatHistoryOption(historyItem(opt, ep05.canto), 2, ep05, ep05.mando)
        }
        assertEquals("aa2", toMando(cantoAa)?.id)
        assertEquals("deal", toMando(cantoNext)?.id)
        assertEquals("aa", resolveChatHistoryOption(historyItem(cantoAa, ep05.canto), 2, ep05, ep05.canto)?.id)
        assertEquals("aa2", resolveChatHistoryOption(historyItem(cantoAa, ep05.canto), 2, ep05, ep05.mando)?.id)

        // The Mandarin-only AA reply has no Cantonese counterpart; keep stored text (null resolution).
        val mandoAa = ep05.mando.turn1Options.first { it.id == "aa" }
        assertNull(resolveChatHistoryOption(historyItem(mandoAa, ep05.mando), 1, ep05, ep05.canto))
    }

    @Test
    fun outgoingHistoryRemapsScriptForSameLens() {
        val ep06 = ContentRegistry.allEpisodesById.getValue("ep_06")
        val cantoYes = ep06.canto.turn1Options.first { it.id == "yes" }
        val item = historyItem(cantoYes, ep06.canto)
        val resolved = resolveChatHistoryOption(item, 1, ep06, ep06.canto)
        assertNotNull(resolved)
        assertEquals("好呀，唔該晒！", resolved!!.resolveText(ScriptProfile.HK_TRAD))
        assertEquals("好呀，唔该晒！", resolved.resolveText(ScriptProfile.CN_SIMP))
    }

    @Test
    fun everySelectableCorrectReplyResolvesAcrossEveryLensAndTurn() {
        for (episode in ContentRegistry.allEpisodes) {
            val lensPairs = listOf(episode.canto to episode.mando, episode.mando to episode.canto)
            for ((sourceData, targetData) in lensPairs) {
                for ((turn, sourceOptions) in listOf(
                    1 to sourceData.turn1Options,
                    2 to sourceData.turn2Options
                )) {
                    for (option in sourceOptions.filter { it.isCorrect }) {
                        val resolved = resolveChatHistoryOption(
                            historyItem(option, sourceData),
                            turn,
                            episode,
                            targetData
                        )
                        val isKnownUnpaired = episode.episodeId == "ep_05" &&
                            sourceData === episode.mando &&
                            turn == 1 &&
                            option.id == "aa"
                        if (isKnownUnpaired) {
                            assertNull("${episode.episodeId} t$turn mando aa has no Cantonese pair", resolved)
                        } else {
                            assertNotNull(
                                "${episode.episodeId} t$turn ${option.id} should resolve into target lens",
                                resolved
                            )
                            assertEquals(
                                "${episode.episodeId} t$turn ${option.id} correctness preserved",
                                option.isCorrect,
                                resolved!!.isCorrect
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun outgoingHistoryResolutionReturnsNullForNonOutgoingOrUnknownItems() {
        val ep06 = ContentRegistry.allEpisodesById.getValue("ep_06")
        assertNull(
            resolveChatHistoryOption(
                ChatHistoryItem(isOutgoing = false),
                1,
                ep06,
                ep06.mando
            )
        )
        assertNull(
            resolveChatHistoryOption(
                ChatHistoryItem(
                    isOutgoing = true,
                    text = "missing",
                    reading = "missing",
                    ttsText = "__missing__",
                    langTag = "zh-HK",
                    note = "",
                    english = "__missing__"
                ),
                1,
                ep06,
                ep06.mando
            )
        )
    }

    private fun historyItem(option: ChatReplyOption, data: ChatLessonData): ChatHistoryItem =
        ChatHistoryItem(
            isOutgoing = true,
            text = option.textHk,
            reading = option.reading,
            ttsText = option.ttsText,
            langTag = data.langTag,
            note = option.feedbackOrHint,
            english = option.english
        )
}
