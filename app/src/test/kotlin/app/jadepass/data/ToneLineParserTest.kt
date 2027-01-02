package app.jadepass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToneLineParserTest {

    private fun parseOk(
        hk: String,
        sc: String,
        reading: String,
        isMando: Boolean
    ): ToneLineParser.ParseResult {
        val result = ToneLineParser.parse(hk, sc, reading, isMando)
        assertFalse("Unexpected fallback for '$reading': ${result.issues}", result.usedFallback)
        return result
    }

    private fun render(groups: List<WordGroup>, script: ScriptProfile): String =
        groups.joinToString("") { group ->
            group.syllables.joinToString("") { it.resolveHanzi(script) } +
                (group.trailingPunctuation ?: "")
        }

    @Test
    fun cantoneseTonesAndCheckedFinalsMatchLineOne() {
        val result = parseOk(
            hk = "搭檯得唔得",
            sc = "搭台得唔得",
            reading = "daap3 toi4 dak1 m4 dak1",
            isMando = false
        )
        assertEquals(1, result.groups.size)
        val group = result.groups.single()
        assertNull(group.entryUid)
        assertNull(group.trailingPunctuation)
        assertEquals(listOf("daap3", "toi4", "dak1", "m4", "dak1"), group.syllables.map { it.surfaceReading })
        assertEquals(
            listOf(
                AcousticTone.MID,
                AcousticTone.LOW,
                AcousticTone.HIGH,
                AcousticTone.LOW,
                AcousticTone.HIGH
            ),
            group.syllables.map { it.tone }
        )
        assertEquals(listOf(true, false, true, false, true), group.syllables.map { it.isCheckedTone })
        assertEquals(listOf("搭", "檯", "得", "唔", "得"), group.syllables.map { it.hanziHk })
        assertEquals(listOf("搭", "台", "得", "唔", "得"), group.syllables.map { it.hanziSc })
        assertEquals(listOf("搭", "檯", "得", "唔", "得"), group.syllables.map { it.hanziTw })
        assertEquals("搭檯得唔得", render(result.groups, ScriptProfile.HK_TRAD))
        assertEquals("搭台得唔得", render(result.groups, ScriptProfile.CN_SIMP))
        assertFalse(group.syllables.any { it.isMasteredDemo })
    }

    @Test
    fun cantoneseToneFiveRisesAndToneSixIsLow() {
        val result = parseOk(
            hk = "你哋好快",
            sc = "你哋好快",
            reading = "nei5 dei6 hou2 faai3",
            isMando = false
        )
        assertEquals(
            listOf(AcousticTone.RISE, AcousticTone.LOW, AcousticTone.RISE, AcousticTone.MID),
            result.groups.single().syllables.map { it.tone }
        )
    }

    @Test
    fun cantoneseChangedToneSplitsCitationAndSurface() {
        val result = parseOk(
            hk = "罰錢！",
            sc = "罚钱！",
            reading = "fat6 cin4*2!",
            isMando = false
        )
        val group = result.groups.single()
        assertEquals("！", group.trailingPunctuation)
        assertEquals(listOf("fat6", "cin4"), group.syllables.map { it.citationReading })
        assertEquals(listOf("fat6", "cin2"), group.syllables.map { it.surfaceReading })
        assertEquals(listOf(AcousticTone.LOW, AcousticTone.RISE), group.syllables.map { it.tone })
        assertEquals(listOf(true, false), group.syllables.map { it.isCheckedTone })
        assertEquals("罰錢！", render(result.groups, ScriptProfile.HK_TRAD))
        assertEquals("罚钱！", render(result.groups, ScriptProfile.CN_SIMP))
    }

    @Test
    fun mandarinToneMarksAndNeutralTone() {
        val result = parseOk(
            hk = "這裡坐滿了，拼桌行嗎？",
            sc = "这里坐满了，拼桌行吗？",
            reading = "zhèlǐ zuò mǎn le, pīnzhuō xíng ma?",
            isMando = true
        )
        assertEquals(9, result.syllableCount)
        assertEquals(9, result.tokenCount)
        assertEquals(2, result.groups.size)
        assertEquals("，", result.groups[0].trailingPunctuation)
        assertEquals("？", result.groups[1].trailingPunctuation)
        val syllables = result.groups.flatMap { it.syllables }
        assertEquals(listOf("zhè", "lǐ", "zuò", "mǎn", "le", "pīn", "zhuō", "xíng", "ma"), syllables.map { it.surfaceReading })
        assertEquals(
            listOf(
                AcousticTone.FALL,
                AcousticTone.LOW,
                AcousticTone.FALL,
                AcousticTone.LOW,
                AcousticTone.NEUTRAL,
                AcousticTone.HIGH,
                AcousticTone.HIGH,
                AcousticTone.RISE,
                AcousticTone.NEUTRAL
            ),
            syllables.map { it.tone }
        )
        assertTrue(syllables.none { it.isCheckedTone })
        assertEquals("這裡坐滿了，拼桌行嗎？", render(result.groups, ScriptProfile.HK_TRAD))
        assertEquals("这里坐满了，拼桌行吗？", render(result.groups, ScriptProfile.CN_SIMP))
        assertEquals(
            render(result.groups, ScriptProfile.HK_TRAD),
            render(result.groups, ScriptProfile.TW_TRAD)
        )
    }

    @Test
    fun mandarinSandhiSurfaceFormsAreTrusted() {
        val bu = parseOk("不要辣", "不要辣", "búyào là", isMando = true)
        assertEquals(listOf("bú", "yào", "là"), bu.groups.single().syllables.map { it.surfaceReading })
        assertEquals(
            listOf(AcousticTone.RISE, AcousticTone.FALL, AcousticTone.FALL),
            bu.groups.single().syllables.map { it.tone }
        )

        val yi = parseOk("一定", "一定", "yídìng", isMando = true)
        assertEquals(
            listOf(AcousticTone.RISE, AcousticTone.FALL),
            yi.groups.single().syllables.map { it.tone }
        )
    }

    @Test
    fun mandarinMultiSyllableWordsApostrophesAndErhua() {
        val puEr = parseOk(
            hk = "先喝杯普洱吧，小心燙！",
            sc = "先喝杯普洱吧，小心烫！",
            reading = "xiān hē bēi pǔ'ěr ba, xiǎoxīn tàng!",
            isMando = true
        )
        assertEquals(9, puEr.syllableCount)
        assertEquals(
            listOf("xiān", "hē", "bēi", "pǔ", "ěr", "ba", "xiǎo", "xīn", "tàng"),
            puEr.groups.flatMap { it.syllables }.map { it.surfaceReading }
        )
        assertEquals(
            listOf(
                AcousticTone.HIGH,
                AcousticTone.HIGH,
                AcousticTone.HIGH,
                AcousticTone.LOW,
                AcousticTone.LOW,
                AcousticTone.NEUTRAL,
                AcousticTone.LOW,
                AcousticTone.HIGH,
                AcousticTone.FALL
            ),
            puEr.groups.flatMap { it.syllables }.map { it.tone }
        )
        assertEquals("先喝杯普洱吧，小心燙！", render(puEr.groups, ScriptProfile.HK_TRAD))
        assertEquals("先喝杯普洱吧，小心烫！", render(puEr.groups, ScriptProfile.CN_SIMP))

        val erhua = parseOk(
            hk = "得嘞！要試試豆汁兒嗎？",
            sc = "得嘞！要试试豆汁儿吗？",
            reading = "délei! yào shìshi dòuzhīr ma?",
            isMando = true
        )
        assertEquals(2, erhua.groups.size)
        val erhuaSyllables = erhua.groups.flatMap { it.syllables }
        assertEquals(listOf("dé", "lei", "yào", "shì", "shi", "dòu", "zhī", "r", "ma"), erhuaSyllables.map { it.surfaceReading })
        assertEquals("兒", erhuaSyllables[7].hanziHk)
        assertEquals("儿", erhuaSyllables[7].hanziSc)
        assertEquals(AcousticTone.NEUTRAL, erhuaSyllables[7].tone)
        assertEquals("得嘞！要試試豆汁兒嗎？", render(erhua.groups, ScriptProfile.HK_TRAD))
        assertEquals("得嘞！要试试豆汁儿吗？", render(erhua.groups, ScriptProfile.CN_SIMP))

        val shiEr = parseOk(
            hk = "半夜十二點，台北的便利商店還亮著燈。",
            sc = "半夜十二点，台北的便利商店还亮着灯。",
            reading = "bànyè shí'èr diǎn, Táiběi de biànlì shāngdiàn hái liàng zhe dēng.",
            isMando = true
        )
        val shiErSyllables = shiEr.groups.flatMap { it.syllables }
        assertEquals(16, shiErSyllables.size)
        assertEquals(listOf("shí", "èr"), shiErSyllables.subList(2, 4).map { it.surfaceReading })
        assertEquals(listOf("Tái", "běi"), shiErSyllables.subList(5, 7).map { it.surfaceReading })
        assertEquals("半夜十二點，台北的便利商店還亮著燈。", render(shiEr.groups, ScriptProfile.HK_TRAD))
        assertEquals("半夜十二点，台北的便利商店还亮着灯。", render(shiEr.groups, ScriptProfile.CN_SIMP))
    }

    @Test
    fun mandarinAmbiguousSegmentationUsesToneMarkAndSyllableConstraints() {
        val result = parseOk(
            hk = "姑娘參觀",
            sc = "姑娘参观",
            reading = "gūniang cānguān",
            isMando = true
        )
        assertEquals(
            listOf("gū", "niang", "cān", "guān"),
            result.groups.single().syllables.map { it.surfaceReading }
        )
        assertEquals(
            listOf(AcousticTone.HIGH, AcousticTone.NEUTRAL, AcousticTone.HIGH, AcousticTone.HIGH),
            result.groups.single().syllables.map { it.tone }
        )
    }

    @Test
    fun punctuationSplitsClausesAndPreservesExactText() {
        val result = parseOk(
            hk = "爽快！叫一籠蝦餃定燒賣先？",
            sc = "爽快！叫一笼虾饺定烧卖先？",
            reading = "song2 faai3! giu3 jat1 lung4 haa1 gaau2 ding6 siu1 maai2 sin1?",
            isMando = false
        )
        assertEquals(2, result.groups.size)
        assertEquals("！", result.groups[0].trailingPunctuation)
        assertEquals("？", result.groups[1].trailingPunctuation)
        assertTrue(result.groups.all { it.entryUid == null })
        assertEquals("爽快！叫一籠蝦餃定燒賣先？", render(result.groups, ScriptProfile.HK_TRAD))
        assertEquals("爽快！叫一笼虾饺定烧卖先？", render(result.groups, ScriptProfile.CN_SIMP))

        val doublePunctuation = parseOk("係咩？！", "系咩？！", "hai6 me1?!", isMando = false)
        assertEquals(1, doublePunctuation.groups.size)
        assertEquals("？！", doublePunctuation.groups.single().trailingPunctuation)
    }

    @Test
    fun latinLoanwordsSpacesDigitsAndQuotesArePreserved() {
        val like = parseOk(
            hk = "呢間奶茶世一！大家快啲加一俾個 Like！",
            sc = "呢间奶茶世一！大家快啲加一俾个 Like！",
            reading = "ni1 gaan1 naai5 caa4 sai3 jat1! daai6 gaa1 faai3 di1 gaa1 jat1 bei2 go3 Like!",
            isMando = false
        )
        val likeSyllables = like.groups.flatMap { it.syllables }
        assertEquals(15, likeSyllables.size)
        assertEquals(2, like.groups.size)
        val likeSyllable = likeSyllables.last()
        assertEquals(" Like", likeSyllable.hanziHk)
        assertEquals(" Like", likeSyllable.hanziSc)
        assertEquals("Like", likeSyllable.citationReading)
        assertEquals("Like", likeSyllable.surfaceReading)
        assertEquals(AcousticTone.NEUTRAL, likeSyllable.tone)
        assertEquals("呢間奶茶世一！大家快啲加一俾個 Like！", render(like.groups, ScriptProfile.HK_TRAD))
        assertEquals("呢间奶茶世一！大家快啲加一俾个 Like！", render(like.groups, ScriptProfile.CN_SIMP))

        val yydsAndNumbers = parseOk(
            hk = "這家奶茶yyds！大家快刷666！",
            sc = "这家奶茶yyds！大家快刷666！",
            reading = "zhè jiā nǎichá yyds! dàjiā kuài shuā liù liù liù!",
            isMando = true
        )
        val mandoSyllables = yydsAndNumbers.groups.flatMap { it.syllables }
        assertEquals(12, mandoSyllables.size)
        val yyds = mandoSyllables[4]
        assertEquals("yyds", yyds.hanziHk)
        assertEquals("yyds", yyds.hanziSc)
        assertEquals("yyds", yyds.citationReading)
        assertEquals("yyds", yyds.surfaceReading)
        assertEquals(AcousticTone.NEUTRAL, yyds.tone)
        val digits = mandoSyllables.subList(9, 12)
        assertEquals(listOf("6", "6", "6"), digits.map { it.hanziHk })
        assertEquals(listOf("6", "6", "6"), digits.map { it.hanziSc })
        assertEquals(listOf("liù", "liù", "liù"), digits.map { it.citationReading })
        assertEquals(listOf(AcousticTone.FALL, AcousticTone.FALL, AcousticTone.FALL), digits.map { it.tone })
        assertEquals("這家奶茶yyds！大家快刷666！", render(yydsAndNumbers.groups, ScriptProfile.HK_TRAD))
        assertEquals("这家奶茶yyds！大家快刷666！", render(yydsAndNumbers.groups, ScriptProfile.CN_SIMP))

        val standalone = parseOk("yyds", "yyds", "yyds", isMando = true)
        assertEquals(1, standalone.groups.single().syllables.size)
        assertEquals(AcousticTone.NEUTRAL, standalone.groups.single().syllables.single().tone)
        assertEquals("yyds", render(standalone.groups, ScriptProfile.HK_TRAD))
    }

    @Test
    fun curlyQuotesAttachToAdjacentSyllablesAndStayInVisibleText() {
        val single = parseOk(
            hk = "你知道嗎，一個“是”字換個語氣詞，感覺差好遠！",
            sc = "你知道吗，一个“是”字换个语气词，感觉差好远！",
            reading = "nǐ zhīdào ma, yí gè \"shì\" zì huàn gè yǔqìcí, gǎnjué chā hǎo yuǎn!",
            isMando = true
        )
        val syllables = single.groups.flatMap { it.syllables }
        val quoted = syllables.single { it.surfaceReading == "shì" && it.hanziHk.contains("是") }
        assertEquals("“是”", quoted.hanziHk)
        assertEquals("“是”", quoted.hanziSc)
        assertEquals(AcousticTone.FALL, quoted.tone)
        assertEquals("你知道嗎，一個“是”字換個語氣詞，感覺差好遠！", render(single.groups, ScriptProfile.HK_TRAD))
        assertEquals("你知道吗，一个“是”字换个语气词，感觉差好远！", render(single.groups, ScriptProfile.CN_SIMP))

        val phrase = parseOk(
            hk = "你學得好快啊！再來句“是啦”收尾就滿分！",
            sc = "你学得好快啊！再来句“是啦”收尾就满分！",
            reading = "nǐ xué de hǎo kuài a! zài lái jù \"shì la\" shōuwěi jiù mǎnfēn!",
            isMando = true
        )
        val phraseSyllables = phrase.groups.flatMap { it.syllables }
        val quotedStart = phraseSyllables.single { it.surfaceReading == "shì" && it.hanziHk.contains("是") }
        val quotedEnd = phraseSyllables.single { it.surfaceReading == "la" }
        assertEquals("“是", quotedStart.hanziHk)
        assertEquals("啦”", quotedEnd.hanziHk)
        assertEquals("你學得好快啊！再來句“是啦”收尾就滿分！", render(phrase.groups, ScriptProfile.HK_TRAD))
        assertEquals("你学得好快啊！再来句“是啦”收尾就满分！", render(phrase.groups, ScriptProfile.CN_SIMP))
    }

    @Test
    fun simplifiedAndTraditionalVariantsResolvePerSyllable() {
        val result = parseOk(
            hk = "電話出發",
            sc = "电话出发",
            reading = "din6 waa2 ceot1 faat3",
            isMando = false
        )
        val syllables = result.groups.single().syllables
        assertEquals(listOf("電", "話", "出", "發"), syllables.map { it.hanziHk })
        assertEquals(listOf("电", "话", "出", "发"), syllables.map { it.hanziSc })
        assertEquals(listOf("電", "話", "出", "發"), syllables.map { it.hanziTw })
        assertEquals(listOf("電", "話", "出", "發"), syllables.map { it.resolveHanzi(ScriptProfile.HK_TRAD) })
        assertEquals(listOf("電", "話", "出", "發"), syllables.map { it.resolveHanzi(ScriptProfile.TW_TRAD) })
        assertEquals(listOf("电", "话", "出", "发"), syllables.map { it.resolveHanzi(ScriptProfile.CN_SIMP) })
        assertEquals("電話出發", render(result.groups, ScriptProfile.HK_TRAD))
        assertEquals("电话出发", render(result.groups, ScriptProfile.CN_SIMP))
    }

    @Test
    fun emptyAndUnparseableReadingsUseDocumentedIgnoredOrFallbackPath() {
        val blankText = ToneLineParser.parse("", "", "", isMando = false)
        assertTrue(blankText.groups.isEmpty())
        assertFalse(blankText.usedFallback)

        val blankReading = ToneLineParser.parse("你好", "你好", "", isMando = false)
        assertTrue(blankReading.usedFallback)
        assertEquals(1, blankReading.groups.size)
        assertEquals(1, blankReading.groups.single().syllables.size)
        assertEquals(AcousticTone.MID, blankReading.groups.single().syllables.single().tone)
        assertEquals("你好", render(blankReading.groups, ScriptProfile.HK_TRAD))
        assertEquals("你好", render(blankReading.groups, ScriptProfile.CN_SIMP))

        val countMismatch = ToneLineParser.parse("你好", "你好", "nǐ hǎo ma", isMando = true)
        assertTrue(countMismatch.usedFallback)
        assertEquals("你好", render(countMismatch.groups, ScriptProfile.HK_TRAD))

        val unparseable = ToneLineParser.parse("你好", "你好", "???", isMando = true)
        assertTrue(unparseable.usedFallback)
        assertEquals("你好", render(unparseable.groups, ScriptProfile.HK_TRAD))

        val lengthMismatch = ToneLineParser.parse("你好", "你", "nǐ hǎo", isMando = true)
        assertTrue(lengthMismatch.usedFallback)
        assertEquals("你好", render(lengthMismatch.groups, ScriptProfile.HK_TRAD))
        assertEquals("你", render(lengthMismatch.groups, ScriptProfile.CN_SIMP))
    }

    @Test
    fun pinyinToneDigitsAreSupportedAlongsideToneMarks() {
        val result = parseOk(
            hk = "你好",
            sc = "你好",
            reading = "ni3 hao3",
            isMando = true
        )
        val syllables = result.groups.single().syllables
        assertEquals(listOf("ni", "hao"), syllables.map { it.surfaceReading })
        assertEquals(listOf(AcousticTone.LOW, AcousticTone.LOW), syllables.map { it.tone })

        val fifth = parseOk("嗎", "吗", "ma5", isMando = true)
        assertEquals(AcousticTone.NEUTRAL, fifth.groups.single().syllables.single().tone)
    }
}
