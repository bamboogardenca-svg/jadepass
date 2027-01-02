package app.jadepass.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

data class PlaybackEndedEvent(
    val clipId: String,
    val token: Long
)

/** Asynchronously loaded bundled audio counts (0/0 until the asset manifest finishes loading). */
data class AudioClipCounts(
    val files: Int,
    val ids: Int
)

internal object AudioLocale {
    fun isCantonese(langTag: String): Boolean {
        val lower = langTag.lowercase(Locale.ROOT)
        return lower.startsWith("zh-hk") || lower.startsWith("zh-hant-hk") || lower.startsWith("yue")
    }

    fun isTaiwanMandarin(langTag: String): Boolean {
        val lower = langTag.lowercase(Locale.ROOT)
        return lower.startsWith("zh-tw") || lower.startsWith("zh-hant-tw")
    }

    fun isMandarin(langTag: String): Boolean {
        val lower = langTag.lowercase(Locale.ROOT)
        return lower.startsWith("zh-cn") || lower.startsWith("zh-hans-cn") ||
            lower.startsWith("cmn") || lower.startsWith("zh-sg") ||
            isTaiwanMandarin(lower)
    }

    /** Sub-bucket preserves Taiwan Mandarin (cmn-tw) separately from Mainland Putonghua (cmn). */
    fun strictBucket(langTag: String): String? = when {
        isCantonese(langTag) -> "yue"
        isTaiwanMandarin(langTag) -> "cmn-tw"
        isMandarin(langTag) -> "cmn"
        else -> null
    }
}

internal data class AudioClipEntry(
    val clipId: String? = null,
    val langTag: String,
    val text: String,
    val fileName: String,
    val speakerId: String? = null
)

/**
 * 3-tier collision-proof clip resolver:
 * 1) Exact clipId (highest priority, supports regional hosts & Trad/Simp synth divergence)
 * 2) (bucket, speakerId, text.trim())
 * 3) Legacy (bucket, text.trim()) for Line 1 backward compatibility
 */
internal class AudioClipCatalog(
    entries: List<AudioClipEntry>,
    private val availableFiles: Set<String>
) {
    private val byClipId: Map<String, String> = buildMap {
        entries.forEach { entry ->
            val id = entry.clipId?.trim().orEmpty()
            if (id.isNotEmpty() && isSafeAudioFileName(entry.fileName) && entry.fileName in availableFiles) {
                put(id, entry.fileName)
            }
        }
    }

    private val bySpeakerText: Map<Triple<String, String, String>, String> = buildMap {
        entries.forEach { entry ->
            val bucket = AudioLocale.strictBucket(entry.langTag) ?: return@forEach
            val sp = entry.speakerId?.trim().orEmpty()
            val cleanText = entry.text.trim()
            if (sp.isNotEmpty() && cleanText.isNotEmpty() && isSafeAudioFileName(entry.fileName) && entry.fileName in availableFiles) {
                put(Triple(bucket, sp, cleanText), entry.fileName)
            }
        }
    }

    private val byBucketText: Map<Pair<String, String>, String> = buildMap {
        entries.forEach { entry ->
            val bucket = AudioLocale.strictBucket(entry.langTag) ?: return@forEach
            val cleanText = entry.text.trim()
            if (cleanText.isNotEmpty() && isSafeAudioFileName(entry.fileName) && entry.fileName in availableFiles) {
                putIfAbsent(bucket to cleanText, entry.fileName)
            }
        }
    }

    /** Unique bundled audio files present on disk (e.g. 286 .ogg files). */
    val presentClipCount: Int = availableFiles.count { isSafeAudioFileName(it) }

    /** Distinct manifest clip IDs (e.g. 312); several IDs may share one audio file. */
    val clipIdCount: Int = entries
        .mapNotNull { it.clipId?.trim()?.takeIf { id -> id.isNotEmpty() } }
        .distinct()
        .size

    fun resolveAssetPath(
        langTag: String,
        text: String,
        clipId: String? = null,
        speakerId: String? = null
    ): String? {
        val cleanId = clipId?.trim().orEmpty()
        if (cleanId.isNotEmpty()) {
            byClipId[cleanId]?.let { return "audio/$it" }
        }
        val bucket = AudioLocale.strictBucket(langTag)
        val cleanText = text.trim()
        val cleanSpeaker = speakerId?.trim().orEmpty()
        if (bucket != null && cleanSpeaker.isNotEmpty() && cleanText.isNotEmpty()) {
            bySpeakerText[Triple(bucket, cleanSpeaker, cleanText)]?.let { return "audio/$it" }
        }
        if (bucket != null && cleanText.isNotEmpty()) {
            byBucketText[bucket to cleanText]?.let { return "audio/$it" }
            // Allow cmn-tw to fall back to cmn clip only if exact same text & no TW clip yet
            if (bucket == "cmn-tw") {
                byBucketText["cmn" to cleanText]?.let { return "audio/$it" }
            }
        }
        return null
    }

    companion object {
        private val SAFE_FILE_REGEX = Regex("^[a-zA-Z0-9._-]+\\.(ogg|opus)$")

        fun isSafeAudioFileName(fileName: String): Boolean =
            SAFE_FILE_REGEX.matches(fileName) && !fileName.contains("..")
    }
}

/**
 * Unified offline audio abstraction:
 * 1. Bundled Opus packs MUST play via singleton Media3 ExoPlayer (OggExtractor supports API 21+;
 *    never delegate .ogg Opus playback to native MediaPlayer/SoundPool, which require API 29+!).
 * 2. Strict locale-verified offline-preferred TextToSpeech fallback (NEVER cross-reads zh-HK <-> zh-CN/TW!)
 * 3. Token-guarded PlaybackEndedEvent(clipId, token) (DROP_OLDEST, buffer=8) for safe Play All auto-advance.
 */
class AudioPlayer(context: Context) {
    private val appContext = context.applicationContext

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    private val _endedEvents = MutableSharedFlow<PlaybackEndedEvent>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val endedEvents: SharedFlow<PlaybackEndedEvent> = _endedEvents.asSharedFlow()

    private val _lastNotice = MutableStateFlow<String?>(null)
    val lastNotice: StateFlow<String?> = _lastNotice.asStateFlow()

    /** Owned background scope for asset I/O (never performs asset reads on the main thread). */
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _clipCounts = MutableStateFlow(AudioClipCounts(files = 0, ids = 0))
    /** Bundled audio counts; updated once the background manifest load completes. */
    val clipCounts: StateFlow<AudioClipCounts> = _clipCounts.asStateFlow()

    /**
     * Loads the bundled audio catalog off the main thread. Any failure resolves to the safe
     * empty default (resolver returns null -> strict TTS fallback), matching the previous lazy read.
     */
    private val catalogDeferred: Deferred<AudioClipCatalog> = ioScope.async {
        val catalog = runCatching { loadClipCatalog() }
            .getOrElse { AudioClipCatalog(entries = emptyList(), availableFiles = emptySet()) }
        _clipCounts.value = AudioClipCounts(
            files = catalog.presentClipCount,
            ids = catalog.clipIdCount
        )
        catalog
    }

    /** Unique bundled audio files present (286 once loaded; 0 until the async load completes). */
    val clipCount: Int get() = _clipCounts.value.files

    /** Distinct manifest clip IDs (312 once loaded; 0 until the async load completes). */
    val clipIdCount: Int get() = _clipCounts.value.ids

    private var exoPlayerInstance: ExoPlayer? = null
    private var tts: TextToSpeech? = null
    private val tokenCounter = AtomicLong(0L)

    private data class ActivePlayback(
        val id: String,
        val token: Long,
        val utteranceId: String? = null
    )

    @Volatile
    private var activePlayback: ActivePlayback? = null

    @Volatile
    private var ttsReady = false

    @Volatile
    private var isReleased = false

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
                    val id = obj.optString("id").ifBlank { null }
                    val lang = obj.optString("lang")
                    val text = obj.optString("text")
                    val file = obj.optString("file")
                    val speaker = obj.optString("speaker_id").ifBlank { obj.optString("speaker").ifBlank { null } }
                    if (lang.isNotBlank() && text.isNotBlank() && file.isNotBlank()) {
                        add(AudioClipEntry(clipId = id, langTag = lang, text = text, fileName = file, speakerId = speaker))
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
                            val snap = activePlayback
                            activePlayback = null
                            _playingId.value = null
                            if (snap != null && snap.token > 0L) {
                                _endedEvents.tryEmit(PlaybackEndedEvent(snap.id, snap.token))
                            }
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
                    val snap = activePlayback ?: return
                    if (snap.utteranceId == utteranceId) {
                        activePlayback = null
                        _playingId.value = null
                        if (snap.token > 0L) {
                            _endedEvents.tryEmit(PlaybackEndedEvent(snap.id, snap.token))
                        }
                    }
                }
                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    if (activePlayback?.utteranceId == utteranceId) _playingId.value = null
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (activePlayback?.utteranceId == utteranceId) _playingId.value = null
                }
                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (activePlayback?.utteranceId == utteranceId) _playingId.value = null
                }
            })
        }
    }

    /**
     * Starts playback for [id] and returns its token (or 0L if released). Playback state
     * (`playingId`) updates synchronously; catalog resolution and asset existence checks run
     * off the main thread, then ExoPlayer/TTS start on the main thread unless the request was
     * superseded by [stop]/[play]/[release] in the meantime.
     */
    fun play(
        id: String,
        text: String,
        langTag: String,
        slow: Boolean,
        assetPath: String? = null,
        speedOverride: Float? = null,
        clipId: String? = null,
        speakerId: String? = null
    ): Long {
        if (isReleased) return 0L
        stop()
        val token = tokenCounter.incrementAndGet()
        activePlayback = ActivePlayback(id = id, token = token)
        _playingId.value = id
        _lastNotice.value = null

        val speed = (speedOverride ?: if (slow) 0.75f else 1.0f).coerceIn(0.6f, 1.5f)

        ioScope.launch {
            val resolvedAsset = try {
                val catalog = catalogDeferred.await()
                assetPath?.takeIf { assetExists(it) }
                    ?: catalog.resolveAssetPath(langTag, text, clipId = clipId, speakerId = speakerId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
            if (isReleased || activePlayback?.token != token) return@launch
            withContext(Dispatchers.Main.immediate) {
                if (isReleased || activePlayback?.token != token) return@withContext
                if (resolvedAsset != null) {
                    val player = getOrCreateExoPlayer()
                    player.setMediaItem(MediaItem.fromUri("asset:///$resolvedAsset"))
                    player.playbackParameters = PlaybackParameters(speed)
                    player.prepare()
                    player.play()
                    return@withContext
                }
                startTtsFallback(id = id, token = token, text = text, langTag = langTag, speed = speed)
            }
        }
        return token
    }

    /** Strict locale-verified offline TTS fallback; must run on the main thread. */
    private fun startTtsFallback(
        id: String,
        token: Long,
        text: String,
        langTag: String,
        speed: Float
    ) {
        val engine = tts
        if (!ttsReady || engine == null) {
            _lastNotice.value = "Voice engine initializing — try again in a moment"
            _playingId.value = null
            return
        }

        val wantCanto = AudioLocale.isCantonese(langTag)
        val wantTw = AudioLocale.isTaiwanMandarin(langTag)

        val allVoices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
        val candidates = allVoices.filter { voice ->
            val vLang = voice.locale.toLanguageTag()
            when {
                wantCanto -> AudioLocale.isCantonese(vLang)
                wantTw -> AudioLocale.isTaiwanMandarin(vLang) || AudioLocale.isMandarin(vLang)
                else -> AudioLocale.isMandarin(vLang)
            }
        }

        // Prefer TW voice for zh-TW when available, and offline voices for airplane-mode safety
        val matchedVoice = (if (wantTw) candidates.firstOrNull { !it.isNetworkConnectionRequired && AudioLocale.isTaiwanMandarin(it.locale.toLanguageTag()) } else null)
            ?: candidates.firstOrNull { !it.isNetworkConnectionRequired }
            ?: candidates.firstOrNull()

        // Strict guard: NEVER read Cantonese in Mandarin or Mandarin in Cantonese!
        if (matchedVoice == null) {
            _lastNotice.value = if (wantCanto) {
                "No zh-HK voice installed — install Hong Kong voice or add native Opus pack"
            } else {
                "No Mandarin voice installed — install zh-CN / zh-TW voice in Android Settings"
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
        activePlayback = ActivePlayback(id = id, token = token, utteranceId = utteranceId)
        engine.setSpeechRate((speed * 0.94f).coerceIn(0.6f, 1.45f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        activePlayback = null
        _playingId.value = null
        runCatching { exoPlayerInstance?.stop() }
        runCatching { tts?.stop() }
    }

    fun release() {
        isReleased = true
        stop()
        ioScope.cancel()
        runCatching { exoPlayerInstance?.release() }
        exoPlayerInstance = null
        runCatching { tts?.shutdown() }
        tts = null
    }

    fun clearNotice() {
        _lastNotice.value = null
    }

    private fun assetExists(path: String): Boolean = runCatching {
        appContext.assets.open(path).use { true }
    }.getOrDefault(false)
}
