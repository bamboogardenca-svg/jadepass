package app.jadepass

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.jadepass.data.DictionaryMeta
import app.jadepass.data.ThemeMode
import app.jadepass.ui.components.PassSettingsSheet
import app.jadepass.ui.theme.JadePassTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * B2.3b instrumentation smoke (A3.1): the Pass sheet "About JadePass" block shows the
 * BuildConfig version, the canonical audio counts passed in as parameters, and safe
 * clickable links with plain-text URL fallbacks.
 *
 * Rendered with fake inputs; LocalUriHandler is replaced with an in-memory recorder
 * so no browser/intent/network is touched.
 */
@RunWith(AndroidJUnit4::class)
class PassSettingsAboutSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeUriHandler : UriHandler {
        val openedUris = mutableListOf<String>()
        var failure: Throwable? = null
        override fun openUri(uri: String) {
            openedUris += uri
            failure?.let { throw it }
        }
    }

    private companion object {
        const val REPO_URL = "https://github.com/bamboogardenca-svg/jadepass"
        const val PRIVACY_URL = "https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html"
    }

    private fun setPassSheet(
        uriHandler: UriHandler,
        fileCount: Int = 286,
        clipIdCount: Int = 312,
        savedCount: Int = 4
    ) {
        composeRule.setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                JadePassTheme(themeMode = ThemeMode.NIGHT_MARKET) {
                    PassSettingsSheet(
                        stamps = emptyList(),
                        savedCount = savedCount,
                        fileCount = fileCount,
                        clipIdCount = clipIdCount,
                        dictMeta = DictionaryMeta(
                            schemaVersion = 1,
                            rowCount = 151_023,
                            sha256Short = "abcd1234"
                        ),
                        completedEpisodeIds = emptySet(),
                        onOpenCompanion = {},
                        onExportBackup = {},
                        onImportBackup = {},
                        onOpenTracks = {},
                        onDismiss = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun aboutBlockShowsBuildConfigVersionAndCanonicalAudioCounts() {
        setPassSheet(FakeUriHandler(), fileCount = 286, clipIdCount = 312, savedCount = 4)

        // Current local candidate: 1.0.0-rc11 / 11 (not uploaded to Play). Keep in sync on a version bump.
        assertEquals("1.0.0-rc11", BuildConfig.VERSION_NAME)
        assertEquals(11, BuildConfig.VERSION_CODE)

        composeRule.onNodeWithText("About JadePass").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Audio Pack · 286 audio files · 312 clip IDs")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun aboutAudioCountsFollowParametersInsteadOfHardcodedDefaults() {
        setPassSheet(FakeUriHandler(), fileCount = 9, clipIdCount = 11, savedCount = 2)

        composeRule.onNodeWithText("About JadePass").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audio Pack · 9 audio files · 11 clip IDs")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Audio Pack · 286 audio files · 312 clip IDs").assertDoesNotExist()
    }

    @Test
    fun aboutLinksInvokeUriHandlerAndExposePlainTextUrlFallbacks() {
        val handler = FakeUriHandler()
        setPassSheet(handler)

        // Plain-text URL remains rendered inside the link row (TalkBack / copy fallback).
        composeRule.onNodeWithText(REPO_URL)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains(REPO_URL)
        composeRule.onNodeWithText(PRIVACY_URL)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains(PRIVACY_URL)

        composeRule.onNodeWithContentDescription(
            "Project source code on GitHub, opens in browser: $REPO_URL"
        )
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(REPO_URL), handler.openedUris)

        composeRule.onNodeWithContentDescription(
            "Privacy policy, opens in browser: $PRIVACY_URL"
        )
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(REPO_URL, PRIVACY_URL), handler.openedUris)
    }

    @Test
    fun aboutLinkClicksStaySafeWhenUriHandlerThrows() {
        val handler = FakeUriHandler().apply {
            failure = IllegalStateException("no browser available")
        }
        setPassSheet(handler)

        composeRule.onNodeWithContentDescription(
            "Project source code on GitHub, opens in browser: $REPO_URL"
        )
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(
            "Privacy policy, opens in browser: $PRIVACY_URL"
        )
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        // runCatching swallows the handler failure; both taps were attempted and the sheet is intact.
        assertEquals(listOf(REPO_URL, PRIVACY_URL), handler.openedUris)
        composeRule.onNodeWithText(REPO_URL).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("About JadePass").assertExists()
    }
}
