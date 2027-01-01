package app.jadepass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryRomanizationTest {

    private fun roman(raw: String): DictionarySearchQuery.Plan.Romanization {
        val plan = DictionarySearchQuery.plan(raw)
        assertTrue("Expected romanization plan for '$raw' but was $plan", plan is DictionarySearchQuery.Plan.Romanization)
        return plan as DictionarySearchQuery.Plan.Romanization
    }

    @Test
    fun toneMarkedPinyinNormalizesToWholeSyllables() {
        val plan = roman("nǐ hǎo")
        assertEquals(listOf("ni", "hao"), plan.tokens)
        assertEquals("ni hao", plan.phrase)
        assertEquals("nihao", plan.compact)
    }

    @Test
    fun numberedPinyinAndJyutpingStripTonesWithoutSplittingLetters() {
        assertEquals(listOf("ni", "hao"), roman("ni3 hao3").tokens)
        assertEquals(listOf("nei", "hou"), roman("nei5 hou2").tokens)
        assertEquals(listOf("hai", "me"), roman("hai6 me1").tokens)
        assertEquals(listOf("zau", "laat"), roman("zau2 laat6").tokens)
        assertEquals(listOf("fan", "gaau"), roman("fan3 gaau3").tokens)
        assertEquals(listOf("gei", "do"), roman("gei2 do1").tokens)
    }

    @Test
    fun tonelessJyutpingKeepsSyllableOrder() {
        val plan = roman("zau bing")
        assertEquals(listOf("zau", "bing"), plan.tokens)
        assertEquals("zau bing", plan.phrase)
        assertEquals("zau bing", plan.exactKey)
    }

    @Test
    fun concatenatedPinyinIsSplitIntoValidSyllables() {
        val plan = roman("qùbīng")
        assertEquals(listOf("qu", "bing"), plan.tokens)
        assertEquals("qu bing", plan.phrase)
        assertEquals("qubing", plan.compact)
    }

    @Test
    fun englishQueriesStayInEnglishFtsPath() {
        val plan = DictionarySearchQuery.plan("no ice")
        assertTrue("Expected English plan but was $plan", plan is DictionarySearchQuery.Plan.English)
        val english = plan as DictionarySearchQuery.Plan.English
        assertEquals(listOf("no", "ice"), english.words)
        assertEquals("\"no\"* AND \"ice\"*", english.ftsQuery)

        assertEquals("\"dumplings\"*", DictionarySearchQuery.plan("dumplings").let {
            (it as DictionarySearchQuery.Plan.English).ftsQuery
        })
        assertEquals(listOf("thank", "you"), (DictionarySearchQuery.plan("thank you") as DictionarySearchQuery.Plan.English).words)
        assertEquals(listOf("lemon", "tea"), (DictionarySearchQuery.plan("lemon tea") as DictionarySearchQuery.Plan.English).words)
        assertEquals(listOf("hello"), (DictionarySearchQuery.plan("hello") as DictionarySearchQuery.Plan.English).words)
    }

    @Test
    fun hanziQueriesUseUnigramBigramFtsPath() {
        val plan = DictionarySearchQuery.plan("走辣")
        assertTrue(plan is DictionarySearchQuery.Plan.Hanzi)
        val hanzi = plan as DictionarySearchQuery.Plan.Hanzi
        assertEquals("走辣", hanzi.hanzi)
        assertEquals("\"走辣\"", hanzi.ftsQuery)

        val three = DictionarySearchQuery.plan("凍檸茶") as DictionarySearchQuery.Plan.Hanzi
        assertEquals("\"凍檸\" AND \"檸茶\"", three.ftsQuery)
    }

    @Test
    fun plainReadingNormalizesStoredReadingsForSupplementMatching() {
        assertEquals("zau laat", DictionarySearchQuery.plainReading("zau2 laat6"))
        assertEquals("bu yao la", DictionarySearchQuery.plainReading("bú yào là"))
        assertEquals("nei hou", DictionarySearchQuery.plainReading("nei5 hou2"))
        assertEquals("nǐ hǎo", DictionarySearchQuery.exactReadingKey("  Nǐ   Hǎo "))
    }

    @Test
    fun bridgeFilterLabelIsPlainEnglish() {
        assertEquals("HK/GZ word swaps", DictFilter.BRIDGE.label)
    }
}
