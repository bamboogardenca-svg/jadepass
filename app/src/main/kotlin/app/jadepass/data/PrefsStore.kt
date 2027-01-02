package app.jadepass.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.jadePassPrefs by preferencesDataStore(name = "jadepass_prefs")

// UI-only synchronous theme hint (device-local, not part of DataStore keys/backup JSON).
private const val UI_HINTS_PREFS = "jadepass_ui_hints"
private const val UI_HINTS_KEY_THEME_MODE = "theme_mode"

fun readThemeHint(context: Context): ThemeMode = runCatching {
    val raw = context.applicationContext
        .getSharedPreferences(UI_HINTS_PREFS, Context.MODE_PRIVATE)
        .getString(UI_HINTS_KEY_THEME_MODE, null)
    ThemeMode.valueOf(raw.orEmpty())
}.getOrDefault(ThemeMode.NIGHT_MARKET)

fun writeThemeHint(context: Context, themeMode: ThemeMode) {
    runCatching {
        context.applicationContext
            .getSharedPreferences(UI_HINTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(UI_HINTS_KEY_THEME_MODE, themeMode.name)
            .apply()
    }
}

data class StoredPrefs(
    val primaryTrack: StudyTrack = StudyTrack.CANTO,
    val display: DisplaySettings = DisplaySettings(),
    val hasOnboarded: Boolean = false,
    val companionName: String = "TRAM_CAT",
    val equippedAccessoryId: String = "acc_tea",
    val equippedSkinId: String = "skin_jade",
    val hideRankings: Boolean = false,
    val activeLineId: String = "line_hk",
    val hasUsedDictLongPress: Boolean = false,
    val hasUsedSlowLongPress: Boolean = false,
    val newCardQuotaDate: String = "",
    val newCardsStudiedToday: Int = 0,
    val extraNewCardsGranted: Int = 0,
    /** Distinct ISO local dates (yyyy-MM-dd) with study activity; pruned to the last 7 days. */
    val activeStudyDates: Set<String> = emptySet(),
    /** Number of Quiet / Ear-Only Mode sessions started (off → on transitions). */
    val quietModeSessions: Int = 0
)

class PrefsStore(private val context: Context) {
    private object Keys {
        val PRIMARY_TRACK = stringPreferencesKey("primary_track")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val RUBY_MODE = stringPreferencesKey("ruby_mode")
        val TONE_MODE = stringPreferencesKey("tone_mode")
        val SCRIPT_PROFILE = stringPreferencesKey("script_profile")
        val SLOW_AUDIO = booleanPreferencesKey("slow_audio")
        val QUIET_MODE = booleanPreferencesKey("quiet_mode")
        val AUTO_PLAY_AUDIO = booleanPreferencesKey("auto_play_audio")
        val READING_TEXT_SIZE = stringPreferencesKey("reading_text_size")
        val HAS_ONBOARDED = booleanPreferencesKey("has_onboarded")
        val COMPANION_NAME = stringPreferencesKey("companion_name")
        val ACCESSORY_ID = stringPreferencesKey("equipped_accessory_id")
        val SKIN_ID = stringPreferencesKey("equipped_skin_id")
        val HIDE_RANKINGS = booleanPreferencesKey("hide_rankings")
        val ACTIVE_LINE_ID = stringPreferencesKey("active_line_id")
        val USED_DICT_LONG_PRESS = booleanPreferencesKey("used_dict_long_press")
        val USED_SLOW_LONG_PRESS = booleanPreferencesKey("used_slow_long_press")
        val NEW_CARD_QUOTA_DATE = stringPreferencesKey("new_card_quota_date")
        val NEW_CARDS_STUDIED_TODAY = intPreferencesKey("new_cards_studied_today")
        val EXTRA_NEW_CARDS_GRANTED = intPreferencesKey("extra_new_cards_granted")
        val ACTIVE_STUDY_DATES = stringSetPreferencesKey("active_study_dates")
        val QUIET_MODE_SESSIONS = intPreferencesKey("quiet_mode_sessions")
    }

    val prefsFlow: Flow<StoredPrefs> = context.jadePassPrefs.data.map { p ->
        val resolvedTheme = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "") }.getOrDefault(ThemeMode.NIGHT_MARKET)
        if (readThemeHint(context) != resolvedTheme) {
            writeThemeHint(context, resolvedTheme)
        }
        StoredPrefs(
            primaryTrack = runCatching { StudyTrack.valueOf(p[Keys.PRIMARY_TRACK] ?: "") }.getOrDefault(StudyTrack.CANTO),
            display = DisplaySettings(
                themeMode = resolvedTheme,
                rubyMode = runCatching { RubyDisplayMode.valueOf(p[Keys.RUBY_MODE] ?: "") }.getOrDefault(RubyDisplayMode.ALWAYS),
                toneMode = runCatching { ToneDisplayMode.valueOf(p[Keys.TONE_MODE] ?: "") }.getOrDefault(ToneDisplayMode.OFF),
                script = runCatching { ScriptProfile.valueOf(p[Keys.SCRIPT_PROFILE] ?: "") }.getOrDefault(ScriptProfile.HK_TRAD),
                slowAudio = p[Keys.SLOW_AUDIO] ?: false,
                quietMode = p[Keys.QUIET_MODE] ?: false,
                autoPlayAudio = p[Keys.AUTO_PLAY_AUDIO] ?: true,
                readingTextSize = runCatching { ReadingTextSize.valueOf(p[Keys.READING_TEXT_SIZE] ?: "") }.getOrDefault(ReadingTextSize.STANDARD)
            ),
            hasOnboarded = p[Keys.HAS_ONBOARDED] ?: false,
            companionName = p[Keys.COMPANION_NAME] ?: "TRAM_CAT",
            equippedAccessoryId = p[Keys.ACCESSORY_ID] ?: "acc_tea",
            equippedSkinId = p[Keys.SKIN_ID] ?: "skin_jade",
            hideRankings = p[Keys.HIDE_RANKINGS] ?: false,
            activeLineId = p[Keys.ACTIVE_LINE_ID] ?: "line_hk",
            hasUsedDictLongPress = p[Keys.USED_DICT_LONG_PRESS] ?: false,
            hasUsedSlowLongPress = p[Keys.USED_SLOW_LONG_PRESS] ?: false,
            newCardQuotaDate = p[Keys.NEW_CARD_QUOTA_DATE] ?: "",
            newCardsStudiedToday = p[Keys.NEW_CARDS_STUDIED_TODAY] ?: 0,
            extraNewCardsGranted = p[Keys.EXTRA_NEW_CARDS_GRANTED] ?: 0,
            activeStudyDates = p[Keys.ACTIVE_STUDY_DATES] ?: emptySet(),
            quietModeSessions = p[Keys.QUIET_MODE_SESSIONS] ?: 0
        )
    }

    suspend fun setPrimaryTrack(track: StudyTrack) {
        context.jadePassPrefs.edit {
            it[Keys.PRIMARY_TRACK] = track.name
            it[Keys.SCRIPT_PROFILE] = if (track == StudyTrack.MANDO) ScriptProfile.CN_SIMP.name else ScriptProfile.HK_TRAD.name
        }
    }

    suspend fun setHasOnboarded(done: Boolean) {
        context.jadePassPrefs.edit { it[Keys.HAS_ONBOARDED] = done }
    }

    suspend fun setCompanion(name: String) {
        context.jadePassPrefs.edit { it[Keys.COMPANION_NAME] = name }
    }

    suspend fun setAccessoryId(id: String) {
        context.jadePassPrefs.edit { it[Keys.ACCESSORY_ID] = id }
    }

    suspend fun setSkinId(id: String) {
        context.jadePassPrefs.edit { it[Keys.SKIN_ID] = id }
    }

    suspend fun setHideRankings(hidden: Boolean) {
        context.jadePassPrefs.edit { it[Keys.HIDE_RANKINGS] = hidden }
    }

    suspend fun setActiveLineId(lineId: String) {
        context.jadePassPrefs.edit { it[Keys.ACTIVE_LINE_ID] = lineId }
    }

    suspend fun markDictLongPressUsed() {
        context.jadePassPrefs.edit { it[Keys.USED_DICT_LONG_PRESS] = true }
    }

    suspend fun markSlowLongPressUsed() {
        context.jadePassPrefs.edit { it[Keys.USED_SLOW_LONG_PRESS] = true }
    }

    suspend fun setNewCardQuota(dateIso: String, studiedToday: Int, extraGranted: Int) {
        context.jadePassPrefs.edit {
            it[Keys.NEW_CARD_QUOTA_DATE] = dateIso
            it[Keys.NEW_CARDS_STUDIED_TODAY] = studiedToday.coerceAtLeast(0)
            it[Keys.EXTRA_NEW_CARDS_GRANTED] = extraGranted.coerceAtLeast(0)
        }
    }

    suspend fun setActiveStudyDates(dates: Set<String>) {
        context.jadePassPrefs.edit { it[Keys.ACTIVE_STUDY_DATES] = dates }
    }

    suspend fun setQuietModeSessions(count: Int) {
        context.jadePassPrefs.edit { it[Keys.QUIET_MODE_SESSIONS] = count.coerceAtLeast(0) }
    }

    suspend fun updateDisplay(transform: (DisplaySettings) -> DisplaySettings) {
        var updatedTheme: ThemeMode? = null
        context.jadePassPrefs.edit { p ->
            val current = DisplaySettings(
                themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "") }.getOrDefault(ThemeMode.NIGHT_MARKET),
                rubyMode = runCatching { RubyDisplayMode.valueOf(p[Keys.RUBY_MODE] ?: "") }.getOrDefault(RubyDisplayMode.ALWAYS),
                toneMode = runCatching { ToneDisplayMode.valueOf(p[Keys.TONE_MODE] ?: "") }.getOrDefault(ToneDisplayMode.OFF),
                script = runCatching { ScriptProfile.valueOf(p[Keys.SCRIPT_PROFILE] ?: "") }.getOrDefault(ScriptProfile.HK_TRAD),
                slowAudio = p[Keys.SLOW_AUDIO] ?: false,
                quietMode = p[Keys.QUIET_MODE] ?: false,
                autoPlayAudio = p[Keys.AUTO_PLAY_AUDIO] ?: true,
                readingTextSize = runCatching { ReadingTextSize.valueOf(p[Keys.READING_TEXT_SIZE] ?: "") }.getOrDefault(ReadingTextSize.STANDARD)
            )
            val next = transform(current)
            p[Keys.THEME_MODE] = next.themeMode.name
            p[Keys.RUBY_MODE] = next.rubyMode.name
            p[Keys.TONE_MODE] = next.toneMode.name
            p[Keys.SCRIPT_PROFILE] = next.script.name
            p[Keys.SLOW_AUDIO] = next.slowAudio
            p[Keys.QUIET_MODE] = next.quietMode
            p[Keys.AUTO_PLAY_AUDIO] = next.autoPlayAudio
            p[Keys.READING_TEXT_SIZE] = next.readingTextSize.name
            if (quietModeSessionDelta(before = current.quietMode, after = next.quietMode) == 1) {
                p[Keys.QUIET_MODE_SESSIONS] = (p[Keys.QUIET_MODE_SESSIONS] ?: 0) + 1
            }
            updatedTheme = next.themeMode
        }
        updatedTheme?.let { writeThemeHint(context, it) }
    }
}
