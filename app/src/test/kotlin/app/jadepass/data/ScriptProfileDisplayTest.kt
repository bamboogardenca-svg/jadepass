package app.jadepass.data

import app.jadepass.ui.screens.ep01ZhLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Global Aa script-profile consistency for display-only labels (U2):
 * Home route-station/episode labels, Pocket Cinema story titles, Share Card Cantonese/
 * Mandarin/Tri-Bridge/shift rows, and the ep_01 onboarding station label.
 */
class ScriptProfileDisplayTest {

    @Test
    fun episodeZhLabelsResolveForAllThreeScriptProfiles() {
        val expected = mapOf(
            "ep_02" to Triple("約朋友出街", "約朋友出街", "约朋友出街"),
            "ep_03" to Triple("落錯單", "落錯單", "落错单"),
            "ep_04" to Triple("廟街夜市", "廟街夜市", "庙街夜市"),
            "ep_05" to Triple("埋單 AA 制", "埋單 AA 制", "埋单 AA 制"),
            "ep_06" to Triple("搵位飲茶", "搵位飲茶", "搵位饮茶"),
            "ep_07" to Triple("叩指禮", "叩指禮", "叩指礼"),
            "ep_08" to Triple("叫法唔同", "叫法唔同", "叫法唔同"),
            "ep_09" to Triple("平少少啦", "平少少啦", "平少少啦"),
            "ep_10" to Triple("埋單定結賬", "埋單定結賬", "埋单定结账"),
            "ep_11" to Triple("胡同早點", "胡同早點", "胡同早点"),
            "ep_12" to Triple("找車尾號", "找車尾號", "找车尾号"),
            "ep_13" to Triple("地鐵晚高峰", "地鐵晚高峰", "地铁晚高峰"),
            "ep_14" to Triple("加個微信", "加個微信", "加个微信"),
            "ep_15" to Triple("借充電寶", "借充電寶", "借充电宝"),
            "ep_16" to Triple("微糖去冰", "微糖去冰", "微糖去冰"),
            "ep_17" to Triple("便利商店", "便利商店", "便利商店"),
            "ep_18" to Triple("捷運怎麼走", "捷運怎麼走", "捷运怎么走"),
            "ep_19" to Triple("土豆是花生？", "土豆是花生？", "土豆是花生？"),
            "ep_20" to Triple("下次見！", "下次見！", "下次见！"),
            "ep_21" to Triple("過關北上", "過關北上", "过关北上"),
            "ep_22" to Triple("群組暗號", "群組暗號", "群组暗号"),
            "ep_23" to Triple("尾音魔法", "尾音魔法", "尾音魔法"),
            "ep_24" to Triple("婉拒藝術", "婉拒藝術", "婉拒艺术"),
            "ep_25" to Triple("KTV 大合唱", "KTV 大合唱", "KTV 大合唱")
        )
        val episodes = ContentRegistry.allEpisodes
        assertEquals(24, episodes.size)
        assertEquals(expected.keys, episodes.map { it.episodeId }.toSet())
        episodes.forEach { ep ->
            val (hk, tw, cn) = expected.getValue(ep.episodeId)
            assertEquals("${ep.episodeId} HK", hk, ep.resolveZhLabel(ScriptProfile.HK_TRAD))
            assertEquals("${ep.episodeId} TW", tw, ep.resolveZhLabel(ScriptProfile.TW_TRAD))
            assertEquals("${ep.episodeId} CN", cn, ep.resolveZhLabel(ScriptProfile.CN_SIMP))
        }
    }

    @Test
    fun pocketStoryTitlesResolveForAllThreeScriptProfiles() {
        val expected = mapOf(
            "story_rainy_tram" to Triple("夜晚十一點電車", "夜晚十一點電車", "夜晚十一点电车"),
            "story_night_photo" to Triple("廟街嘅舊相", "廟街嘅舊相", "庙街嘅旧相"),
            "story_last_ferry" to Triple("天星小輪兩邊", "天星小輪兩邊", "天星小轮两边"),
            "story_tea_tapping" to Triple("叩指禮嘅秘密", "叩指禮嘅秘密", "叩指礼嘅秘密"),
            "story_receipt_fortune" to Triple("發票中獎", "發票中獎", "发票中奖"),
            "story_wrong_gate_dumplings" to Triple("走錯胡同", "走錯胡同", "走错胡同"),
            "story_powerbank_rescue" to Triple("百分之一電量", "百分之一電量", "百分之一电量"),
            "story_night_market_rain" to Triple("夜市小雨", "夜市小雨", "夜市小雨"),
            "story_midnight_711" to Triple("半夜便利店", "半夜便利店", "半夜便利店"),
            "story_border_14_mins" to Triple("十四分鐘", "十四分鐘", "十四分钟"),
            "story_ktv_finale" to Triple("五站大合唱", "五站大合唱", "五站大合唱")
        )
        val stories = ContentRegistry.allStories
        assertEquals(11, stories.size)
        assertEquals(expected.keys, stories.map { it.storyId }.toSet())
        stories.forEach { story ->
            val (hk, tw, cn) = expected.getValue(story.storyId)
            assertEquals("${story.storyId} HK", hk, story.resolveTitleZh(ScriptProfile.HK_TRAD))
            assertEquals("${story.storyId} TW", tw, story.resolveTitleZh(ScriptProfile.TW_TRAD))
            assertEquals("${story.storyId} CN", cn, story.resolveTitleZh(ScriptProfile.CN_SIMP))
        }
    }

    @Test
    fun shareCardsResolveCantoMandoThirdAndShiftRowsForAllProfiles() {
        val cards = ContentRegistry.allShareCards
        assertEquals(28, cards.size)
        val byLabel = cards.associateBy { it.lineLabel }

        val expectedRows = mapOf(
            "LINE 01 · MK" to ShareRows("佢食緊嘢", "佢食紧嘢", "他在吃東西", "他在吃东西"),
            "LINE 01 · HK" to ShareRows("畀本書你", "畀本书你", "給你一本書", "给你一本书"),
            "LINE 01 · CAFÉ" to ShareRows("凍檸茶，走冰！", "冻柠茶，走冰！", "冰檸檬茶，去冰！", "冰柠檬茶，去冰！"),
            "LINE 01 · BILL" to ShareRows("埋單，唔該晒！", "埋单，唔该晒！", "買單，謝謝！", "买单，谢谢！"),
            "GZ · 走 (zau2) = HOLD" to ShareRows("走辣 / 走甜", "走辣 / 走甜", "不要辣 / 不加糖", "不要辣 / 不加糖"),
            "GZ · FIND" to ShareRows("搵朋友", "搵朋友", "找朋友", "找朋友"),
            "GZ · SLEEP" to ShareRows("瞓覺", "瞓觉", "睡覺", "睡觉"),
            "GZ · THANKS" to ShareRows("唔該 vs 多謝", "唔该 vs 多谢", "謝謝", "谢谢"),
            "ORDER FLIP · 先 (sin1)" to ShareRows("叫蝦餃先", "叫虾饺先", "先點蝦餃", "先点虾饺"),
            "HK ↔ GZ" to ShareRows("雪櫃", "雪柜", "冰箱", "冰箱"),
            "BJ · SLANG SHOCK" to ShareRows("尿袋 (HK slang)", "尿袋 (HK slang)", "充電寶", "充电宝"),
            "BJ · POLITE POWER" to ShareRows("你", "你", "您", "您"),
            "BJ · SUBWAY" to ShareRows("借借", "借借", "讓一下兒", "让一下儿"),
            "BJ · DEAL!" to ShareRows("得！", "得！", "行！", "行！"),
            "BJ · AMAZING" to ShareRows("好正！", "好正！", "絕了！", "绝了！"),
            "BJ · INCLUSIVE WE" to ShareRows("我哋", "我哋", "咱們", "咱们"),
            "TRIPLE FALSE FRIEND" to ShareRows("薯仔 (potato)", "薯仔 (potato)", "土豆 (potato)", "土豆 (potato)"),
            "TRANSIT NAME" to ShareRows("地鐵", "地铁", "地鐵", "地铁"),
            "YOU'RE WELCOME" to ShareRows("唔使客氣", "唔使客气", "不客氣", "不客气"),
            "VIDEO SWAP" to ShareRows("條片", "条片", "視頻", "视频"),
            "TRANSIT CARD" to ShareRows("八達通", "八达通", "交通卡", "交通卡"),
            "MEAL BOX" to ShareRows("飯盒", "饭盒", "盒飯", "盒饭"),
            "GOAT SLANG" to ShareRows("世一", "世一", "yyds", "yyds"),
            "PARTICLE MAGIC" to ShareRows("係咩？/ 係囉", "系咩？/ 系啰", "是嗎 / 是啊", "是吗 / 是啊"),
            "NUMBER CODE" to ShareRows("拜拜", "拜拜", "88 / 666", "88 / 666"),
            "SOFT \"NO\"" to ShareRows("考慮下先", "考虑下先", "我考慮考慮", "我考虑考虑"),
            "WARM RESPECT" to ShareRows("辛苦喇", "辛苦喇", "辛苦了", "辛苦了"),
            "BORDER HOP" to ShareRows("搭高鐵 14 分鐘", "搭高铁 14 分钟", "坐高鐵 14 分鐘", "坐高铁 14 分钟")
        )
        assertEquals(expectedRows.keys, byLabel.keys)
        byLabel.forEach { (lineLabel, card) ->
            val expected = expectedRows.getValue(lineLabel)
            assertEquals("$lineLabel HK canto", expected.cantoHk, card.resolveCantoText(ScriptProfile.HK_TRAD))
            assertEquals("$lineLabel TW canto", expected.cantoHk, card.resolveCantoText(ScriptProfile.TW_TRAD))
            assertEquals("$lineLabel CN canto", expected.cantoCn, card.resolveCantoText(ScriptProfile.CN_SIMP))
            assertEquals("$lineLabel HK mando", expected.mandoHk, card.resolveMando(ScriptProfile.HK_TRAD))
            assertEquals("$lineLabel TW mando", expected.mandoHk, card.resolveMando(ScriptProfile.TW_TRAD))
            assertEquals("$lineLabel CN mando", expected.mandoCn, card.resolveMando(ScriptProfile.CN_SIMP))
            assertEquals("$lineLabel shifts HK", card.shifts, card.resolveShifts(ScriptProfile.HK_TRAD))
            assertEquals("$lineLabel shifts TW", card.shifts, card.resolveShifts(ScriptProfile.TW_TRAD))
        }

        val expectedThird = mapOf(
            "TRIPLE FALSE FRIEND" to Pair("土豆 (TW = peanut; 花生 = peanut)", "土豆 (TW = peanut; 花生 = peanut)"),
            "TRANSIT NAME" to Pair("捷運", "捷运"),
            "YOU'RE WELCOME" to Pair("不會！", "不会！"),
            "VIDEO SWAP" to Pair("影片", "影片"),
            "TRANSIT CARD" to Pair("悠遊卡", "悠游卡"),
            "MEAL BOX" to Pair("便當", "便当")
        )
        val triCards = cards.filter { it.isTriBridge }
        assertEquals(expectedThird.keys, triCards.map { it.lineLabel }.toSet())
        triCards.forEach { card ->
            val (hant, sc) = expectedThird.getValue(card.lineLabel)
            assertEquals("${card.lineLabel} third HK", hant, card.resolveThirdText(ScriptProfile.HK_TRAD))
            assertEquals("${card.lineLabel} third TW", hant, card.resolveThirdText(ScriptProfile.TW_TRAD))
            assertEquals("${card.lineLabel} third CN", sc, card.resolveThirdText(ScriptProfile.CN_SIMP))
        }
        cards.filterNot { it.isTriBridge }.forEach { card ->
            assertNull("${card.lineLabel} unexpected thirdText", card.resolveThirdText(ScriptProfile.CN_SIMP))
        }

        val expectedShiftHk = mapOf(
            "LINE 01 · MK" to listOf(
                "他/她/它 (tā) → 佢 (keoi5) = he / she / it",
                "在 V (zài) → V 緊 (gan2) = doing",
                "東西 (dōngxi) → 嘢 (je5) = thing / stuff"
            ),
            "LINE 01 · HK" to listOf(
                "給 (gěi) → 畀 (bei2) = give",
                "Double-object flip",
                "gěi → géi (tone sandhi)"
            ),
            "LINE 01 · CAFÉ" to listOf(
                "冰 (bīng) → 凍 (dung3) = cold / iced",
                "去冰 (qùbīng) → 走冰 (zau2 bing1) = no ice",
                "檸 (ning4 → ling4) = lemon"
            ),
            "LINE 01 · BILL" to listOf(
                "買單 (mǎidān) → 埋單 (maai4 daan1) = pay the bill",
                "唔該 (m4 goi1) = thanks (service)",
                "晒 (saai3) = completely (intensifier)"
            ),
            "GZ · SLEEP" to listOf(
                "瞓 (fan3) ↔ 睡 (shuì) = sleep",
                "覺 (gaau3) = sleep (in 瞓覺)"
            ),
            "TRANSIT NAME" to listOf(
                "TW 捷運 (jiéyùn) = MRT",
                "HK/CN 地鐵 (dei6 tit3 / dìtiě) = metro"
            ),
            "VIDEO SWAP" to listOf(
                "TW 影片 (yǐngpiàn) = video clip",
                "CN 視頻 (shìpín) = video clip",
                "HK 條片 (tiu4 pin2) = video clip"
            ),
            "MEAL BOX" to listOf(
                "TW 便當 (biàndāng) = bento",
                "HK 飯盒 (faan6 hap6) = lunchbox"
            )
        )
        val expectedShiftCn = mapOf(
            "LINE 01 · MK" to listOf(
                "他/她/它 (tā) → 佢 (keoi5) = he / she / it",
                "在 V (zài) → V 紧 (gan2) = doing",
                "东西 (dōngxi) → 嘢 (je5) = thing / stuff"
            ),
            "LINE 01 · HK" to listOf(
                "给 (gěi) → 畀 (bei2) = give",
                "Double-object flip",
                "gěi → géi (tone sandhi)"
            ),
            "LINE 01 · CAFÉ" to listOf(
                "冰 (bīng) → 冻 (dung3) = cold / iced",
                "去冰 (qùbīng) → 走冰 (zau2 bing1) = no ice",
                "柠 (ning4 → ling4) = lemon"
            ),
            "LINE 01 · BILL" to listOf(
                "买单 (mǎidān) → 埋单 (maai4 daan1) = pay the bill",
                "唔该 (m4 goi1) = thanks (service)",
                "晒 (saai3) = completely (intensifier)"
            ),
            "GZ · SLEEP" to listOf(
                "瞓 (fan3) ↔ 睡 (shuì) = sleep",
                "觉 (gaau3) = sleep (in 瞓觉)"
            ),
            "TRANSIT NAME" to listOf(
                "TW 捷运 (jiéyùn) = MRT",
                "HK/CN 地铁 (dei6 tit3 / dìtiě) = metro"
            ),
            "VIDEO SWAP" to listOf(
                "TW 影片 (yǐngpiàn) = video clip",
                "CN 视频 (shìpín) = video clip",
                "HK 条片 (tiu4 pin2) = video clip"
            ),
            "MEAL BOX" to listOf(
                "TW 便当 (biàndāng) = bento",
                "HK 饭盒 (faan6 hap6) = lunchbox"
            )
        )
        assertEquals(expectedShiftCn.keys, cards.filter { it.shiftsSc != null }.map { it.lineLabel }.toSet())
        expectedShiftHk.forEach { (lineLabel, expected) ->
            val card = byLabel.getValue(lineLabel)
            assertEquals("$lineLabel HK shifts", expected, card.resolveShifts(ScriptProfile.HK_TRAD))
        }
        expectedShiftCn.forEach { (lineLabel, expected) ->
            val card = byLabel.getValue(lineLabel)
            assertEquals("$lineLabel CN shifts", expected, card.resolveShifts(ScriptProfile.CN_SIMP))
        }
    }

    @Test
    fun regionalVocabularyIsPreservedWhenScriptChanges() {
        val cards = ContentRegistry.allShareCards
        val transit = cards.first { it.lineLabel == "TRANSIT NAME" }
        assertEquals("地鐵", transit.resolveCantoText(ScriptProfile.HK_TRAD))
        assertEquals("地鐵", transit.resolveCantoText(ScriptProfile.TW_TRAD))
        assertEquals("地铁", transit.resolveCantoText(ScriptProfile.CN_SIMP))
        assertEquals("地鐵", transit.resolveMando(ScriptProfile.HK_TRAD))
        assertEquals("地铁", transit.resolveMando(ScriptProfile.CN_SIMP))
        assertEquals("捷運", transit.resolveThirdText(ScriptProfile.TW_TRAD))
        assertEquals("捷运", transit.resolveThirdText(ScriptProfile.CN_SIMP))
        assertTrue("CN profile keeps Taiwan vocabulary 捷运, not 地铁", transit.resolveThirdText(ScriptProfile.CN_SIMP) != "地铁")

        val potato = cards.first { it.lineLabel == "TRIPLE FALSE FRIEND" }
        assertEquals("薯仔 (potato)", potato.resolveCantoText(ScriptProfile.HK_TRAD))
        assertEquals("薯仔 (potato)", potato.resolveCantoText(ScriptProfile.TW_TRAD))
        assertEquals("薯仔 (potato)", potato.resolveCantoText(ScriptProfile.CN_SIMP))
        assertEquals("土豆 (potato)", potato.resolveMando(ScriptProfile.CN_SIMP))
        assertTrue(
            "CN profile keeps HK vocabulary 薯仔 in the Cantonese row",
            potato.resolveCantoText(ScriptProfile.CN_SIMP).contains("薯仔")
        )
    }

    @Test
    fun ep01RouteStationLabelFollowsTrackLensAndScriptProfile() {
        assertEquals("茶餐廳", ep01ZhLabel(StudyTrack.CANTO, ScriptProfile.HK_TRAD))
        assertEquals("茶餐廳", ep01ZhLabel(StudyTrack.CANTO, ScriptProfile.TW_TRAD))
        assertEquals("茶餐厅", ep01ZhLabel(StudyTrack.CANTO, ScriptProfile.CN_SIMP))
        assertEquals("茶餐廳", ep01ZhLabel(StudyTrack.BRIDGE, ScriptProfile.HK_TRAD))
        assertEquals("茶餐厅", ep01ZhLabel(StudyTrack.BRIDGE, ScriptProfile.CN_SIMP))
        assertEquals("冰檸檬茶", ep01ZhLabel(StudyTrack.MANDO, ScriptProfile.HK_TRAD))
        assertEquals("冰檸檬茶", ep01ZhLabel(StudyTrack.MANDO, ScriptProfile.TW_TRAD))
        assertEquals("冰柠檬茶", ep01ZhLabel(StudyTrack.MANDO, ScriptProfile.CN_SIMP))

        val station = RailStation(
            num = "11",
            episodeId = "ep_11",
            title = "Hutong Breakfast Cart",
            zhLabel = "胡同早點",
            meta = "Ep. 11",
            zhLabelReading = "hútòng zǎodiǎn",
            zhLabelSc = "胡同早点"
        )
        assertEquals("胡同早點", station.resolveZhLabel(ScriptProfile.HK_TRAD))
        assertEquals("胡同早點", station.resolveZhLabel(ScriptProfile.TW_TRAD))
        assertEquals("胡同早点", station.resolveZhLabel(ScriptProfile.CN_SIMP))
    }

    @Test
    fun optionalTwVariantsTakePrecedenceWhenProvided() {
        val station = RailStation(
            num = "02",
            episodeId = "ep_02",
            title = "Texting a Friend",
            zhLabel = "約朋友出街",
            meta = "Ep. 02",
            zhLabelTw = "約朋友出街TW",
            zhLabelSc = "约朋友出街"
        )
        assertEquals("約朋友出街", station.resolveZhLabel(ScriptProfile.HK_TRAD))
        assertEquals("約朋友出街TW", station.resolveZhLabel(ScriptProfile.TW_TRAD))
        assertEquals("约朋友出街", station.resolveZhLabel(ScriptProfile.CN_SIMP))

        val story = ContentRegistry.allStories.first().copy(titleZhTw = "TW-TitleOverride")
        assertEquals(story.titleZh, story.resolveTitleZh(ScriptProfile.HK_TRAD))
        assertEquals("TW-TitleOverride", story.resolveTitleZh(ScriptProfile.TW_TRAD))
        assertEquals(story.titleZhSc, story.resolveTitleZh(ScriptProfile.CN_SIMP))

        val card = ContentRegistry.allShareCards.first { it.isTriBridge }.copy(
            cantoTextTw = "TW-CantoOverride",
            thirdTextTw = "TW-ThirdOverride"
        )
        assertEquals(card.cantoText, card.resolveCantoText(ScriptProfile.HK_TRAD))
        assertEquals("TW-CantoOverride", card.resolveCantoText(ScriptProfile.TW_TRAD))
        assertEquals(card.thirdText, card.resolveThirdText(ScriptProfile.HK_TRAD))
        assertEquals("TW-ThirdOverride", card.resolveThirdText(ScriptProfile.TW_TRAD))
    }

    private data class ShareRows(
        val cantoHk: String,
        val cantoCn: String,
        val mandoHk: String,
        val mandoCn: String
    )
}
