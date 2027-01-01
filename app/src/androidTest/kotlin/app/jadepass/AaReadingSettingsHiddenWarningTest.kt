package app.jadepass

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.jadepass.data.DisplaySettings
import app.jadepass.data.RubyDisplayMode
import app.jadepass.data.StudyTrack
import app.jadepass.data.ThemeMode
import app.jadepass.ui.components.AaReadingSettingsSheet
import app.jadepass.ui.theme.JadePassTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * B2.3b instrumentation smoke: selecting "No reading" (RubyDisplayMode.HIDDEN) in Aa
 * must never apply silently — a confirmation dialog is shown, Cancel keeps the prior
 * mode, and confirming applies HIDDEN exactly once.
 *
 * Renders the real sheet with fake Compose state; no ViewModel, DataStore or database.
 */
@RunWith(AndroidJUnit4::class)
class AaReadingSettingsHiddenWarningTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val warningText = "Hides reading — you can switch back in Aa anytime"

    private fun setAaSheet(
        initial: DisplaySettings,
        state: androidx.compose.runtime.MutableState<DisplaySettings>,
        applied: MutableList<DisplaySettings>
    ) {
        state.value = initial
        composeRule.setContent {
            val current = state.value
            JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                AaReadingSettingsSheet(
                    display = current,
                    peekLens = StudyTrack.CANTO,
                    onUpdate = { transform ->
                        val next = transform(state.value)
                        applied += next
                        state.value = next
                    },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun selectingNoReadingShowsWarningAndCancelKeepsPriorMode() {
        val state = mutableStateOf(DisplaySettings(rubyMode = RubyDisplayMode.FSRS_FADE))
        val applied = mutableListOf<DisplaySettings>()
        setAaSheet(DisplaySettings(rubyMode = RubyDisplayMode.FSRS_FADE), state, applied)

        composeRule.onNodeWithText("Reading Display").assertIsDisplayed()

        composeRule.onNodeWithText("No reading").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Warning dialog is shown and the hidden mode has not been applied yet.
        composeRule.onNodeWithText("Hide readings?").assertIsDisplayed()
        composeRule.onNodeWithText(warningText).assertIsDisplayed()
        assertTrue("Selecting No reading must not apply HIDDEN before confirmation", applied.isEmpty())
        assertEquals(RubyDisplayMode.FSRS_FADE, state.value.rubyMode)

        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(warningText).assertDoesNotExist()
        composeRule.onNodeWithText("Reading Display").assertIsDisplayed()
        assertTrue("Cancel must not apply any display change", applied.isEmpty())
        assertEquals(RubyDisplayMode.FSRS_FADE, state.value.rubyMode)
    }

    @Test
    fun confirmingHiddenAppliesHiddenOnceAndDismissesWarning() {
        val initial = DisplaySettings(rubyMode = RubyDisplayMode.ALWAYS)
        val state = mutableStateOf(initial)
        val applied = mutableListOf<DisplaySettings>()
        setAaSheet(initial, state, applied)

        composeRule.onNodeWithText("No reading").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(warningText).assertIsDisplayed()
        assertTrue(applied.isEmpty())
        assertEquals(RubyDisplayMode.ALWAYS, state.value.rubyMode)

        composeRule.onNodeWithText("Hide readings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(warningText).assertDoesNotExist()
        assertEquals(1, applied.size)
        assertEquals(RubyDisplayMode.HIDDEN, applied.single().rubyMode)
        assertEquals(initial.copy(rubyMode = RubyDisplayMode.HIDDEN), state.value)
    }
}
