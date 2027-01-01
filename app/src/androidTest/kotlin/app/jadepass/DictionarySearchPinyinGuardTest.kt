package app.jadepass

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.jadepass.data.DictSearchEntry
import app.jadepass.data.DictionaryMeta
import app.jadepass.data.ThemeMode
import app.jadepass.ui.screens.DictionarySearchScreen
import app.jadepass.ui.theme.JadePassTheme
import app.jadepass.vm.JadePassUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * B2.3b instrumentation smoke (A2.3): search rows must not present a Cantonese-only
 * row's character-by-character Mandarin pinyin as an unflagged Mandarin reading, while
 * rows with a real/equivalent pinyin still show it. Rendered with fake state/results —
 * no dictionary.db, Room, network or ViewModel dependency.
 */
@RunWith(AndroidJUnit4::class)
class DictionarySearchPinyinGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun smokeEntry(
        entryUid: String,
        tradHk: String,
        jyutping: String,
        pinyinMark: String,
        english: String,
        regionTag: String = "HK",
        mandarinEquivHk: String? = null,
        mandarinEquivSc: String? = null
    ) = DictSearchEntry(
        entryUid = entryUid,
        tradHk = tradHk,
        tradTw = tradHk,
        simpCn = tradHk,
        jyutping = jyutping,
        pinyinMark = pinyinMark,
        english = english,
        pos = "noun",
        regionTag = regionTag,
        registerTag = "",
        mandarinEquivHk = mandarinEquivHk,
        mandarinEquivSc = mandarinEquivSc,
        bridgeShift = null,
        editorialNote = ""
    )

    private fun setSearchContent(entries: List<DictSearchEntry>) {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                DictionarySearchScreen(
                    state = JadePassUiState(
                        dictMeta = DictionaryMeta(rowCount = 151_023),
                        searchQuery = "",
                        searchResults = entries
                    ),
                    onQueryChange = {},
                    onFilterChange = {},
                    onOpenEntry = {},
                    onToggleSave = {},
                    onOpenAa = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun cantoneseOnlyRowHidesUnflaggedMandarinPinyin() {
        // Mirrors raw dictionary.db row yue_0482cb69ce: 凍檸茶 has pinyin_mark "dòng níng chá"
        // but no Mandarin equivalent, so only Jyutping may appear unflagged.
        setSearchContent(
            listOf(
                smokeEntry(
                    entryUid = "yue_0482cb69ce",
                    tradHk = "凍檸茶",
                    jyutping = "dung3 ling4 caa4",
                    pinyinMark = "dòng níng chá",
                    english = "iced lemon tea"
                )
            )
        )

        composeRule.onNodeWithText("凍檸茶").assertIsDisplayed()
        composeRule.onNodeWithText("iced lemon tea").assertIsDisplayed()
        composeRule.onNodeWithText("dung3 ling4 caa4", substring = true).assertIsDisplayed()

        composeRule.onNodeWithText("dòng", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("níng", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("literal reading", substring = true, ignoreCase = true)
            .assertDoesNotExist()
    }

    @Test
    fun rowWithRealMandarinEquivalentShowsBothReadings() {
        // Mirrors curated row yue_zau2bing1: 走冰 has real Mandarin equivalent 去冰 + pinyin "qùbīng".
        setSearchContent(
            listOf(
                smokeEntry(
                    entryUid = "yue_zau2bing1",
                    tradHk = "走冰",
                    jyutping = "zau2 bing1",
                    pinyinMark = "qùbīng",
                    english = "no ice",
                    mandarinEquivHk = "去冰",
                    mandarinEquivSc = "去冰"
                )
            )
        )

        composeRule.onNodeWithText("走冰").assertIsDisplayed()
        composeRule.onNodeWithText("zau2 bing1", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("qùbīng", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("literal reading", substring = true, ignoreCase = true)
            .assertDoesNotExist()
    }

    @Test
    fun panChineseRowWithRealPinyinShowsItUnflagged() {
        // Mirrors dictionary.db row cmn_a2d94bc486: 你好 is Pan-Chinese with jyutping + real pinyin.
        setSearchContent(
            listOf(
                smokeEntry(
                    entryUid = "cmn_a2d94bc486",
                    tradHk = "你好",
                    jyutping = "nei5 hou2",
                    pinyinMark = "nǐ hǎo",
                    english = "hello",
                    regionTag = "Pan-Chinese"
                )
            )
        )

        composeRule.onNodeWithText("你好").assertIsDisplayed()
        composeRule.onNodeWithText("nei5 hou2", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("nǐ hǎo", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("literal reading", substring = true, ignoreCase = true)
            .assertDoesNotExist()
    }

    @Test
    fun rowWithoutJyutpingLabelsPinyinAsLiteralReading() {
        // When only a character-by-character Mandarin reading exists, it must be explicitly labeled.
        setSearchContent(
            listOf(
                smokeEntry(
                    entryUid = "yue_no_jyutping",
                    tradHk = "唔",
                    jyutping = "",
                    pinyinMark = "wú",
                    english = "not"
                )
            )
        )

        composeRule.onNodeWithText("唔").assertIsDisplayed()
        composeRule.onNodeWithText("literal reading: wú").assertIsDisplayed()
    }
}
