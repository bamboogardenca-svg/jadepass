package app.jadepass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryDisplayReadingsTest {

    private fun entry(
        uid: String,
        tradHk: String,
        jyutping: String,
        pinyinMark: String,
        regionTag: String = "HK",
        mandarinEquivHk: String? = null,
        mandarinEquivSc: String? = null
    ) = DictSearchEntry(
        entryUid = uid,
        tradHk = tradHk,
        tradTw = tradHk,
        simpCn = tradHk,
        jyutping = jyutping,
        pinyinMark = pinyinMark,
        english = "gloss",
        pos = "",
        regionTag = regionTag,
        registerTag = "",
        mandarinEquivHk = mandarinEquivHk,
        mandarinEquivSc = mandarinEquivSc,
        bridgeShift = null,
        editorialNote = ""
    )

    @Test
    fun cantoneseOnlyTingLemonTeaRowHidesUnflaggedMandarinPinyin() {
        // dictionary.db yue_0482cb69ce: 凍檸茶 has pinyin_mark "dòng níng chá" but no Mandarin equivalent.
        val readings = displayReadings(entry("yue_0482cb69ce", "凍檸茶", "dung3 ling4 caa4", "dòng níng chá"))
        assertEquals(listOf("dung3 ling4 caa4"), readings.map { it.text })
        assertTrue(readings.none { it.isLiteralReading })
        assertFalse(readings.any { it.text.contains("dòng") || it.text.contains("níng") })
    }

    @Test
    fun ngohGoiRowsNeverShowUnflaggedWuGaiButKeepRealEquivalentReading() {
        // Raw dictionary.db row yue_524354dcbf: 唔該 "wú gāi" with blank Mandarin equivalents.
        val raw = displayReadings(entry("yue_524354dcbf", "唔該", "m4 goi1", "wú gāi"))
        assertEquals(listOf("m4 goi1"), raw.map { it.text })
        assertFalse(raw.any { it.text == "wú gāi" && !it.isLiteralReading })

        // Phrase row yue_m4goi1: 唔該 has real Mandarin equivalents 麻煩你 / 謝謝 and pinyin "máfan nǐ".
        val phrase = displayReadings(
            entry(
                uid = "yue_m4goi1",
                tradHk = "唔該",
                jyutping = "m4 goi1",
                pinyinMark = "máfan nǐ",
                mandarinEquivHk = "麻煩你 / 謝謝",
                mandarinEquivSc = "麻烦你 / 谢谢"
            )
        )
        assertEquals(listOf("m4 goi1", "máfan nǐ"), phrase.map { it.text })
        assertTrue(phrase.none { it.isLiteralReading })
    }

    @Test
    fun zauBingShowsValidMandarinEquivalentOnlyWhenPresent() {
        // Curated row yue_zau2bing1: 走冰 has Mandarin equivalent 去冰 and pinyin "qùbīng".
        val curated = displayReadings(
            entry(
                uid = "yue_zau2bing1",
                tradHk = "走冰",
                jyutping = "zau2 bing1",
                pinyinMark = "qùbīng",
                mandarinEquivHk = "去冰",
                mandarinEquivSc = "去冰"
            )
        )
        assertEquals(listOf("zau2 bing1", "qùbīng"), curated.map { it.text })
        assertTrue(curated.none { it.isLiteralReading })

        // Raw dictionary.db duplicate yue_7f273d4a4d has no equivalent; "zǒu bīng" is only literal.
        val raw = displayReadings(entry("yue_7f273d4a4d", "走冰", "zau2 bing1", "zǒu bīng"))
        assertEquals(listOf("zau2 bing1"), raw.map { it.text })
        assertFalse(raw.any { it.text == "zǒu bīng" && !it.isLiteralReading })
    }

    @Test
    fun panChineseHelloKeepsBothCantoneseAndMandarinReadings() {
        // dictionary.db cmn_a2d94bc486: 你好 is Pan-Chinese with jyutping "nei5 hou2" and real pinyin "nǐ hǎo".
        val hello = displayReadings(entry("cmn_a2d94bc486", "你好", "nei5 hou2", "nǐ hǎo", regionTag = "Pan-Chinese"))
        assertEquals(listOf("nei5 hou2", "nǐ hǎo"), hello.map { it.text })
        assertTrue(hello.none { it.isLiteralReading })
    }

    @Test
    fun mandarinOnlyRowShowsPinyinAndReadinglessRowFlagsLiteralFallback() {
        val mandoOnly = displayReadings(entry("cmn_only", "什麼", "", "shénme", regionTag = "Pan-Chinese"))
        assertEquals(listOf("shénme"), mandoOnly.map { it.text })
        assertTrue(mandoOnly.none { it.isLiteralReading })

        val noCantoneseReading = displayReadings(entry("yue_no_jyutping", "唔", "", "wú"))
        assertEquals(1, noCantoneseReading.size)
        assertEquals("wú", noCantoneseReading.single().text)
        assertTrue(noCantoneseReading.single().isLiteralReading)
    }
}
