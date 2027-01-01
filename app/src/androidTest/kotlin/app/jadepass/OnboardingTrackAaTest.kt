package app.jadepass

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.jadepass.data.StudyTrack
import app.jadepass.data.ThemeMode
import app.jadepass.ui.screens.OnboardingTrackScreen
import app.jadepass.ui.theme.JadePassTheme
import app.jadepass.vm.JadePassUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * B2.3b instrumentation smoke: the onboarding track picker exposes an "Aa" button that
 * invokes onOpenAa (A2.2). Rendered with fake JadePassUiState; no onboarding DataStore.
 */
@RunWith(AndroidJUnit4::class)
class OnboardingTrackAaTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun freshOnboardingTrackPickerAaButtonInvokesOnOpenAa() {
        var aaOpened = 0
        var pickedTrack: StudyTrack? = null
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                OnboardingTrackScreen(
                    state = JadePassUiState(
                        primaryTrack = StudyTrack.CANTO,
                        hasOnboarded = false
                    ),
                    onBack = null,
                    onOpenAa = { aaOpened++ },
                    onPickTrack = { pickedTrack = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Where should we start?").assertIsDisplayed()
        val aaButton = composeRule.onNodeWithContentDescription("Reading display settings")
        aaButton.assertIsDisplayed()
        aaButton.assertHasClickAction()
        composeRule.onNodeWithText("Aa").assertIsDisplayed()

        aaButton.performClick()
        composeRule.waitForIdle()

        assertEquals(1, aaOpened)
        assertNull("Opens Aa only; must not pick a track", pickedTrack)
    }

    @Test
    fun returningTrackPickerAaButtonInvokesOnOpenAa() {
        var aaOpened = 0
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                OnboardingTrackScreen(
                    state = JadePassUiState(
                        primaryTrack = StudyTrack.MANDO,
                        hasOnboarded = true
                    ),
                    onBack = {},
                    onOpenAa = { aaOpened++ },
                    onPickTrack = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Switch primary track").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Reading display settings")
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()
        composeRule.waitForIdle()

        assertEquals(1, aaOpened)
    }

    @Test
    fun trackPickerOmitsAaButtonWhenNoCallbackIsProvided() {
        composeRule.setContent {
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                OnboardingTrackScreen(
                    state = JadePassUiState(
                        primaryTrack = StudyTrack.BRIDGE,
                        hasOnboarded = false
                    ),
                    onBack = null,
                    onOpenAa = null,
                    onPickTrack = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Where should we start?").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Reading display settings").assertDoesNotExist()
        composeRule.onNodeWithText("Aa").assertDoesNotExist()
    }
}
