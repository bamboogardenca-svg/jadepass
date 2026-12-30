package app.jadepass.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.jadePassPrefs by preferencesDataStore(name = "jadepass_prefs")

data class StoredPrefs(
    val primaryTrack: StudyTrack = StudyTrack.CANTO,
    val display: DisplaySettings = DisplaySettings(),
    val hasOnboarded: Boolean = false,
    val companionName: String = "TRAM_CAT",
    val equippedAccessoryId: String = "acc_tea",
    val equippedSkinId: String = "skin_jade",
    val hideRankings: Boolean = false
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
        val HAS_ONBOARDED = booleanPreferencesKey("has_onboarded")
        val COMPANION_NAME = stringPreferencesKey("companion_name")
        val ACCESSORY_ID = stringPreferencesKey("equipped_accessory_id")
        val SKIN_ID = stringPreferencesKey("equipped_skin_id")
        val HIDE_RANKINGS = booleanPreferencesKey("hide_rankings")
    }

    val prefsFlow: Flow<StoredPrefs> = context.jadePassPrefs.data.map { p ->
        StoredPrefs(
            primaryTrack = runCatching { StudyTrack.valueOf(p[Keys.PRIMARY_TRACK] ?: "") }.getOrDefault(StudyTrack.CANTO),
            display = DisplaySettings(
                themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "") }.getOrDefault(ThemeMode.NIGHT_MARKET),
                rubyMode = runCatching { RubyDisplayMode.valueOf(p[Keys.RUBY_MODE] ?: "") }.getOrDefault(RubyDisplayMode.ALWAYS),
                toneMode = runCatching { ToneDisplayMode.valueOf(p[Keys.TONE_MODE] ?: "") }.getOrDefault(ToneDisplayMode.OFF),
                script = runCatching { ScriptProfile.valueOf(p[Keys.SCRIPT_PROFILE] ?: "") }.getOrDefault(ScriptProfile.HK_TRAD),
                slowAudio = p[Keys.SLOW_AUDIO] ?: false,
                quietMode = p[Keys.QUIET_MODE] ?: false
            ),
            hasOnboarded = p[Keys.HAS_ONBOARDED] ?: false,
            companionName = p[Keys.COMPANION_NAME] ?: "TRAM_CAT",
            equippedAccessoryId = p[Keys.ACCESSORY_ID] ?: "acc_tea",
            equippedSkinId = p[Keys.SKIN_ID] ?: "skin_jade",
            hideRankings = p[Keys.HIDE_RANKINGS] ?: false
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

    suspend fun updateDisplay(transform: (DisplaySettings) -> DisplaySettings) {
        context.jadePassPrefs.edit { p ->
            val current = DisplaySettings(
                themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "") }.getOrDefault(ThemeMode.NIGHT_MARKET),
                rubyMode = runCatching { RubyDisplayMode.valueOf(p[Keys.RUBY_MODE] ?: "") }.getOrDefault(RubyDisplayMode.ALWAYS),
                toneMode = runCatching { ToneDisplayMode.valueOf(p[Keys.TONE_MODE] ?: "") }.getOrDefault(ToneDisplayMode.OFF),
                script = runCatching { ScriptProfile.valueOf(p[Keys.SCRIPT_PROFILE] ?: "") }.getOrDefault(ScriptProfile.HK_TRAD),
                slowAudio = p[Keys.SLOW_AUDIO] ?: false,
                quietMode = p[Keys.QUIET_MODE] ?: false
            )
            val next = transform(current)
            p[Keys.THEME_MODE] = next.themeMode.name
            p[Keys.RUBY_MODE] = next.rubyMode.name
            p[Keys.TONE_MODE] = next.toneMode.name
            p[Keys.SCRIPT_PROFILE] = next.script.name
            p[Keys.SLOW_AUDIO] = next.slowAudio
            p[Keys.QUIET_MODE] = next.quietMode
        }
    }
}
