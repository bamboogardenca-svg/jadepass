package app.jadepass.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

internal object AudioLocale {
    fun isCantonese(langTag: String): Boolean {
        val lower = langTag.lowercase(Locale.ROOT)
        return lower.startsWith("zh-hk") || lower.startsWith("zh-hant-hk") || lower.startsWith("yue")
    }

    fun isMandarin(langTag: String): Boolean {
        val lower = langTag.lowercase(Locale.ROOT)
        return lower.startsWith("zh-cn") || lower.startsWith("zh-hans-cn") ||
            lower.startsWith("cmn") || lower.startsWith("zh-sg")
    }

    fun strictBucket(langTag: String): String? = when {
        isCantonese(langTag) -> "yue"
        isMandarin(langTag) -> "cmn"
        else -> null
    }
}

internal data class AudioClipEntry(
    val langTag: String,
    val text: String,
    val fileName: String
)

internal class AudioClipCatalog(
    entries: List<AudioClipEntry>,
    private val availableFiles: Set<String>
) {
    private val index: Map<Pair<String, String>, String> = buildMap {
        entries.forEach { entry ->
            val bucket = AudioLocale.strictBucket(entry.langTag) ?: return@forEach
            val cleanText = entry.text.trim()
            if (cleanText.isEmpty() || !isSafeAudioFileName(entry.fileName)) return@forEach
            put(bucket to cleanText, entry.fileName)
        }
    }

    fun resolveAssetPath(langTag: String, text: String): String? {
        val bucket = AudioLocale.strictBucket(langTag) ?: return null
        val fileName = index[bucket to text.trim()] ?: return null
        return if (fileName in availableFiles) "audio/$fileName" else null
    }

    companion object {
        private val SAFE_FILE_REGEX = Regex("^[a-zA-Z0-9._-]+\\.(ogg|opus)$")

        fun isSafeAudioFileName(fileName: String): Boolean =
            SAFE_FILE_REGEX.matches(fileName) && !fileName.contains("..")
    }
}

/**
 * Unified offline audio abstraction:
 * 1. Bundled human Opus packs via lazily initialized singleton Media3 ExoPlayer (0.75x/1.0x/1.25x!)
 *    — automatically resolved from assets/audio/audio_manifest.json with zero per-screen edits.
 * 2. Strict locale-verified offline-preferred TextToSpeech fallback (NEVER cross-reads zh-HK <-> zh-CN!)
 * 3. Utterance/player listener race-free playingId tracking
 */
class AudioPlayer(context: Context) {
    private val appContext = context.applicationContext

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    private val _lastNotice = MutableStateFlow<String?>(null)
    val lastNotice: StateFlow<String?> = _lastNotice.asStateFlow()

    private val clipCatalog: AudioClipCatalog by lazy { loadClipCatalog() }

    private var exoPlayerInstance: ExoPlayer? = null
    private var soundPoolInstance: SoundPool? = null
    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady = false

    @Volatile
    private var isReleased = false

    @Volatile
    private var activeUtteranceId: String? = null

    private fun loadClipCatalog(): AudioClipCatalog {
        val availableFiles = runCatching {
            appContext.assets.list("audio").orEmpty().toSet()
        }.getOrDefault(emptySet())

        val entries = runCatching {
            val raw = appContext.assets.open("audio/audio_manifest.json")
                .bufferedReader()
                .use { it.readText() }
            val clips = JSONObject(raw).optJSONArray("clips") ?: return@runCatching emptyList()
            buildList(clips.length()) {
                for (i in 0 until clips.length()) {
                    val obj = clips.optJSONObject(i) ?: continue
                    val lang = obj.optString("lang")
                    val text = obj.optString("text")
                    val file = obj.optString("file")
                    if (lang.isNotBlank() && text.isNotBlank() && file.isNotBlank()) {
                        add(AudioClipEntry(langTag = lang, text = text, fileName = file))
                    }
                }
            }
        }.getOrDefault(emptyList())

        return AudioClipCatalog(entries = entries, availableFiles = availableFiles)
    }

    private fun getOrCreateExoPlayer(): ExoPlayer {
        exoPlayerInstance?.let { return it }
        return ExoPlayer.Builder(appContext)
            .setAudioAttributes(
                Media3AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .build()
            .also { player ->
                player.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) {
                            _playingId.value = null
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        _lastNotice.value = "Audio playback error: ${error.errorCodeName}"
                        _playingId.value = null
                    }
                })
                exoPlayerInstance = player
            }
    }

    init {
        tts = TextToSpeech(appContext) { status ->
            if (isReleased) return@TextToSpeech
            ttsReady = status == TextToSpeech.SUCCESS
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (utteranceId == activeUtteranceId) _playingId.value = null
                }
                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    if (utteranceId == activeUtteranceId) _playingId.value = null
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == activeUtteranceId) _playingId.value = null
                }
                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId == activeUtteranceId) _playingId.value = null
                }
            })
        }
    }

    fun play(
        id: String,
        text: String,
        langTag: String,
        slow: Boolean,
        assetPath: String? = null,
        speedOverride: Float? = null
    ) {
        if (isReleased) return
        stop()
        _playingId.value = id
        _lastNotice.value = null

        val speed = (speedOverride ?: if (slow) 0.75f else 1.0f).coerceIn(0.6f, 1.5f)
        val resolvedAsset = assetPath?.takeIf { assetExists(it) }
            ?: clipCatalog.resolveAssetPath(langTag, text)

        if (resolvedAsset != null) {
            val player = getOrCreateExoPlayer()
            player.setMediaItem(MediaItem.fromUri("asset:///$resolvedAsset"))
            player.playbackParameters = PlaybackParameters(speed)
            player.prepare()
            player.play()
            return
        }

        val engine = tts
        if (!ttsReady || engine == null) {
            _lastNotice.value = "Voice engine initializing — try again in a moment"
            _playingId.value = null
            return
        }

        val wantCanto = AudioLocale.isCantonese(langTag)

        val candidates = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
            .filter { voice ->
                val vLang = voice.locale.toLanguageTag()
                if (wantCanto) AudioLocale.isCantonese(vLang) else AudioLocale.isMandarin(vLang)
            }

        // Prefer offline voice for guaranteed airplane-mode reliability
        val matchedVoice = candidates.firstOrNull { !it.isNetworkConnectionRequired } ?: candidates.firstOrNull()

        // Strict guard: NEVER read Cantonese in Mandarin or Mandarin in Cantonese!
        if (matchedVoice == null) {
            _lastNotice.value = if (wantCanto) {
                "No zh-HK voice installed — install Hong Kong voice or add native Opus pack"
            } else {
                "No zh-CN voice installed — install Mandarin voice in Android Settings"
            }
            _playingId.value = null
            return
        }

        val setRes = runCatching { engine.setVoice(matchedVoice) }.getOrDefault(TextToSpeech.ERROR)
        if (setRes != TextToSpeech.SUCCESS) {
            _lastNotice.value = "Could not switch voice engine to ${matchedVoice.locale.toLanguageTag()}"
            _playingId.value = null
            return
        }
        val utteranceId = UUID.randomUUID().toString()
        activeUtteranceId = utteranceId
        engine.setSpeechRate((speed * 0.94f).coerceIn(0.6f, 1.45f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        activeUtteranceId = null
        _playingId.value = null
        runCatching { exoPlayerInstance?.stop() }
        runCatching { tts?.stop() }
    }

    fun release() {
        isReleased = true
        stop()
        runCatching { exoPlayerInstance?.release() }
        exoPlayerInstance = null
        runCatching { tts?.shutdown() }
        tts = null
        runCatching { soundPoolInstance?.release() }
        soundPoolInstance = null
    }

    fun clearNotice() {
        _lastNotice.value = null
    }

    private fun assetExists(path: String): Boolean = runCatching {
        appContext.assets.open(path).use { true }
    }.getOrDefault(false)
}
