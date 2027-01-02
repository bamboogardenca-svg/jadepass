package app.jadepass

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.jadepass.data.ContentRegistry
import app.jadepass.data.DictFilter
import app.jadepass.data.StudyTrack
import app.jadepass.data.ThemeMode
import app.jadepass.ui.screens.DictionarySearchScreen
import app.jadepass.ui.screens.LessonChatScreen
import app.jadepass.ui.screens.PocketCinemaShelfScreen
import app.jadepass.ui.screens.RailHomeScreen
import app.jadepass.ui.screens.ReviewScreen
import app.jadepass.ui.screens.ShareCardScreen
import app.jadepass.ui.screens.ToneDuelScreen
import app.jadepass.ui.screens.XRayLabScreen
import app.jadepass.ui.theme.JadePassTheme
import app.jadepass.vm.JadePassUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * U3 accessibility semantics smoke: tab/segment controls expose selected state and
 * Role.Tab, the Share Card progress capsule exposes a description while keeping the
 * visible "Card N of M" text, and play/pause indicators expose Playing state.
 * Rendered with fake state and no-op callbacks; no ViewModel, Room or audio.
 */
@RunWith(AndroidJUnit4::class)
class U3AccessibilitySemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun tabNode(label: String) =
        composeRule.onNode(
            hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        )

    private fun assertTabSelected(label: String) {
        tabNode(label)
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
    }

    private fun assertTabNotSelected(label: String) {
        tabNode(label).assertIsNotSelected()
    }

    @Test
    fun railHomeMetroStripExposesTabRoleAndSelection() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                RailHomeScreen(
                    state = JadePassUiState(activeLineId = "line_hk"),
                    onOpenTracks = {},
                    onOpenAa = {},
                    onOpenPass = {},
                    onOpenSoundLab = {},
                    onReplayEp1 = {},
                    onOpenEpisode = {},
                    onLockedTap = {}
                )
            }
        }
        composeRule.waitForIdle()

        assertTabSelected("Hong Kong 0/5")
        assertTabNotSelected("Guangzhou 0/5")
    }

    @Test
    fun lessonChatSwitchboardExposesTabSelectionAndPlayingState() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                LessonChatScreen(
                    state = JadePassUiState(
                        activeEpisodeId = "ep_02",
                        peekLens = StudyTrack.CANTO,
                        chatTurn = 1,
                        playingId = "t1"
                    ),
                    onBack = {},
                    onToggleSlow = {},
                    onOpenAa = {},
                    onWordTap = {},
                    onPlayAudio = { _, _, _, _, _ -> },
                    onChooseReply = {},
                    onResetChat = {},
                    onSetPeekLens = {},
                    onNextEpisode = {},
                    onGoReview = {}
                )
            }
        }
        composeRule.waitForIdle()

        assertTabSelected("Cantonese")
        assertTabNotSelected("Mandarin")
        composeRule.onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Playing")
        ).assertCountEquals(1)
    }

    @Test
    fun reviewCityFilterChipsExposeTabSelection() {
        val firstCardKey = ContentRegistry.allReviewCards.first().cardKey
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                ReviewScreen(
                    state = JadePassUiState(
                        primaryTrack = StudyTrack.CANTO,
                        sessionCardKeys = listOf(firstCardKey),
                        unlockedReviewCount = 1
                    ),
                    onToggleSlow = {},
                    onOpenAa = {},
                    onPlayAudio = { _, _, _, _ -> },
                    onFlip = {},
                    onToggleBridge = {},
                    onGrade = {},
                    onStartPracticeAhead = {},
                    onReset = {},
                    onBackHome = {}
                )
            }
        }
        composeRule.waitForIdle()

        assertTabSelected("All due")
    }

    @Test
    fun shareCardFilterThemeToggleAndCapsuleProgressExposeSemantics() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                ShareCardScreen(
                    state = JadePassUiState(),
                    onPageChanged = {},
                    onSetCardDark = {},
                    onPlayAudio = { _, _, _, _ -> },
                    onExportBitmap = {}
                )
            }
        }
        composeRule.waitForIdle()

        assertTabSelected("All")
        assertTabSelected("Card: Dark")
        assertTabNotSelected("Card: Light")

        // Visible header text stays intact and the capsule adds its own progress description.
        composeRule.onNodeWithText("Card 1 of 28").assertExists()
        composeRule.onNodeWithContentDescription("Share card 1 of 28").assertExists()
    }

    @Test
    fun pocketCinemaShelfFilterChipsExposeTabSelection() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                PocketCinemaShelfScreen(
                    state = JadePassUiState(),
                    onOpenAa = {},
                    onOpenStory = {},
                    onOpenXRayLab = {}
                )
            }
        }
        composeRule.waitForIdle()

        assertTabSelected("All")
        assertTabNotSelected("Easy")
    }

    @Test
    fun toneDuelVoiceRangeAndToneTabsExposeTabSelection() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                ToneDuelScreen(
                    state = JadePassUiState(primaryTrack = StudyTrack.CANTO),
                    onBack = {},
                    onPlayAudio = { _, _, _ -> },
                    onToneDuelPassed = {},
                    onQuietBypass = {},
                    onShowNotice = {}
                )
            }
        }
        composeRule.waitForIdle()

        assertTabSelected("Mid")
        assertTabNotSelected("Low")
        assertTabSelected("T1 High (55)")
        assertTabNotSelected("T2 Rising (25)")
    }

    @Test
    fun dictionaryFilterChipsExposeTabSelection() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                DictionarySearchScreen(
                    state = JadePassUiState(searchQuery = "", searchFilter = DictFilter.ALL),
                    onQueryChange = {},
                    onFilterChange = {},
                    onOpenEntry = {},
                    onToggleSave = {},
                    onOpenAa = {}
                )
            }
        }
        composeRule.waitForIdle()

        assertTabSelected("All")
        assertTabNotSelected("Saved")
    }

    @Test
    fun xRayPickerExposesSingleSelectedTab() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                XRayLabScreen(
                    state = JadePassUiState(),
                    onBack = {},
                    onPlayAudio = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onAllNodes(isSelected()).assertCountEquals(1)
    }
}
