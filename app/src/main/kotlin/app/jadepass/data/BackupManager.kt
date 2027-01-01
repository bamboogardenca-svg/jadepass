package app.jadepass.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Snapshot of everything persisted in an offline backup (formatVersion = 1). */
internal data class BackupSnapshot(
    val exportedAtUtcMillis: Long,
    val prefs: StoredPrefs,
    val cards: List<FsrsCardEntity>,
    val reviewLogs: List<ReviewLogEntity>,
    val savedWords: List<SavedWordEntity>,
    val lessonProgress: List<LessonProgressEntity>
)

/** Raw `display` object fields exactly as stored in the backup JSON (enum names / nullable booleans). */
internal data class ParsedDisplay(
    val themeMode: String,
    val rubyMode: String,
    val toneMode: String,
    val script: String,
    val slowAudio: Boolean?,
    val quietMode: Boolean?,
    val autoPlayAudio: Boolean?,
    val readingTextSize: String
)

/** Fully validated backup content (pre-apply plan), produced by [BackupJson.parse]. */
internal data class ParsedBackup(
    val formatVersion: Int,
    val exportedAtUtcMillis: Long,
    val primaryTrack: String,
    val hasOnboarded: Boolean,
    val companionName: String,
    val equippedAccessoryId: String,
    val equippedSkinId: String,
    val hasHideRankings: Boolean,
    val hideRankings: Boolean,
    val activeLineId: String,
    val hasUsedDictLongPress: Boolean,
    val hasUsedSlowLongPress: Boolean,
    val newCardQuotaDate: String,
    val newCardsStudiedToday: Int,
    val extraNewCardsGranted: Int,
    /** Null when the `activeStudyDates` array is absent from the backup. */
    val activeStudyDates: Set<String>?,
    val hasQuietModeSessions: Boolean,
    val quietModeSessions: Int,
    val display: ParsedDisplay?,
    val cards: List<FsrsCardEntity>,
    val reviewLogs: List<ReviewLogEntity>,
    val savedWords: List<SavedWordEntity>,
    val lessonProgress: List<LessonProgressEntity>
)

/**
 * Pure JVM backup JSON encode/parse + restore-planning helpers (no Android Context/Room),
 * shared by [BackupManager]. Keeps formatVersion = 1, all fields and validation behavior.
 */
internal object BackupJson {
    const val FORMAT_VERSION = 1
    const val MAX_BACKUP_BYTES = 20L * 1024L * 1024L

    /** Enforces the 20 MB backup safety limit on a running byte total (same error type/message as before). */
    fun requireWithinSizeLimit(totalBytes: Long) {
        if (totalBytes > MAX_BACKUP_BYTES) error("Backup file exceeds 20 MB safety limit")
    }

    fun encode(snapshot: BackupSnapshot): String {
        val prefs = snapshot.prefs
        val root = JSONObject().apply {
            put("formatVersion", FORMAT_VERSION)
            put("exportedAtUtcMillis", snapshot.exportedAtUtcMillis)
            put("primaryTrack", prefs.primaryTrack.name)
            put("hasOnboarded", prefs.hasOnboarded)
            put("companionName", prefs.companionName)
            put("equippedAccessoryId", prefs.equippedAccessoryId)
            put("equippedSkinId", prefs.equippedSkinId)
            put("hideRankings", prefs.hideRankings)
            put("activeLineId", prefs.activeLineId)
            put("hasUsedDictLongPress", prefs.hasUsedDictLongPress)
            put("hasUsedSlowLongPress", prefs.hasUsedSlowLongPress)
            put("newCardQuotaDate", prefs.newCardQuotaDate)
            put("newCardsStudiedToday", prefs.newCardsStudiedToday)
            put("extraNewCardsGranted", prefs.extraNewCardsGranted)
            put("activeStudyDates", JSONArray().apply {
                prefs.activeStudyDates.sorted().forEach { put(it) }
            })
            put("quietModeSessions", prefs.quietModeSessions)
            put("display", JSONObject().apply {
                put("themeMode", prefs.display.themeMode.name)
                put("rubyMode", prefs.display.rubyMode.name)
                put("toneMode", prefs.display.toneMode.name)
                put("script", prefs.display.script.name)
                put("slowAudio", prefs.display.slowAudio)
                put("quietMode", prefs.display.quietMode)
                put("autoPlayAudio", prefs.display.autoPlayAudio)
                put("readingTextSize", prefs.display.readingTextSize.name)
            })
            put("fsrsCards", JSONArray().apply {
                snapshot.cards.forEach { c ->
                    put(JSONObject().apply {
                        put("cardKey", c.cardKey)
                        put("entryUid", c.entryUid)
                        put("trackId", c.trackId)
                        put("stability", c.stability)
                        put("difficulty", c.difficulty)
                        put("elapsedDays", c.elapsedDays)
                        put("scheduledDays", c.scheduledDays)
                        put("reps", c.reps)
                        put("lapses", c.lapses)
                        put("phase", c.phase)
                        if (c.lastReviewUtcMillis != null) put("lastReviewUtcMillis", c.lastReviewUtcMillis)
                        put("dueUtcMillis", c.dueUtcMillis)
                    })
                }
            })
            put("reviewLogs", JSONArray().apply {
                snapshot.reviewLogs.forEach { l ->
                    put(JSONObject().apply {
                        put("cardKey", l.cardKey)
                        put("reviewedAtUtcMillis", l.reviewedAtUtcMillis)
                        put("rating", l.rating)
                        put("elapsedMillis", l.elapsedMillis)
                        put("schedulerVersion", l.schedulerVersion)
                    })
                }
            })
            put("savedWords", JSONArray().apply {
                snapshot.savedWords.forEach { s ->
                    put(JSONObject().apply {
                        put("entryUid", s.entryUid)
                        put("savedAtUtcMillis", s.savedAtUtcMillis)
                    })
                }
            })
            put("lessonProgress", JSONArray().apply {
                snapshot.lessonProgress.forEach { p ->
                    put(JSONObject().apply {
                        put("episodeId", p.episodeId)
                        put("completedAtUtcMillis", p.completedAtUtcMillis)
                    })
                }
            })
        }
        return root.toString(2)
    }

    /** Parses and validates ALL backup entities before any Room/prefs write. */
    fun parse(raw: String): ParsedBackup {
        val root = JSONObject(raw)
        val version = root.optInt("formatVersion", 0)
        require(version == FORMAT_VERSION) { "Unsupported backup version: $version" }

        val parsedCards = ArrayList<FsrsCardEntity>()
        val cardsArr = root.optJSONArray("fsrsCards") ?: JSONArray()
        for (i in 0 until cardsArr.length()) {
            val o = cardsArr.getJSONObject(i)
            val stability = o.getDouble("stability")
            val difficulty = o.getDouble("difficulty")
            val elapsedDays = o.getDouble("elapsedDays")
            require(stability.isFinite() && stability >= 0.0) { "Invalid stability in backup" }
            require(difficulty.isFinite() && difficulty >= 0.0) { "Invalid difficulty in backup" }
            require(elapsedDays.isFinite() && elapsedDays >= 0.0) { "Invalid elapsedDays in backup" }
            val lastRev = if (o.has("lastReviewUtcMillis") && !o.isNull("lastReviewUtcMillis")) {
                o.getLong("lastReviewUtcMillis")
            } else null
            parsedCards.add(
                FsrsCardEntity(
                    cardKey = o.getString("cardKey"),
                    entryUid = o.getString("entryUid"),
                    trackId = o.getString("trackId"),
                    stability = stability,
                    difficulty = difficulty,
                    elapsedDays = elapsedDays,
                    scheduledDays = o.getLong("scheduledDays").coerceAtLeast(0L),
                    reps = o.getInt("reps").coerceAtLeast(0),
                    lapses = o.getInt("lapses").coerceAtLeast(0),
                    phase = o.getString("phase"),
                    lastReviewUtcMillis = lastRev,
                    dueUtcMillis = o.getLong("dueUtcMillis")
                )
            )
        }

        val parsedSaved = ArrayList<SavedWordEntity>()
        val savedArr = root.optJSONArray("savedWords") ?: JSONArray()
        for (i in 0 until savedArr.length()) {
            val o = savedArr.getJSONObject(i)
            parsedSaved.add(SavedWordEntity(o.getString("entryUid"), o.getLong("savedAtUtcMillis")))
        }

        val parsedProgress = ArrayList<LessonProgressEntity>()
        val progArr = root.optJSONArray("lessonProgress") ?: JSONArray()
        for (i in 0 until progArr.length()) {
            val o = progArr.getJSONObject(i)
            parsedProgress.add(LessonProgressEntity(o.getString("episodeId"), o.getLong("completedAtUtcMillis")))
        }

        val parsedLogs = ArrayList<ReviewLogEntity>()
        val logsArr = root.optJSONArray("reviewLogs") ?: JSONArray()
        for (i in 0 until logsArr.length()) {
            val o = logsArr.getJSONObject(i)
            val rating = o.getInt("rating")
            require(rating in 1..4) { "Invalid rating $rating in reviewLogs" }
            parsedLogs.add(
                ReviewLogEntity(
                    cardKey = o.getString("cardKey"),
                    reviewedAtUtcMillis = o.getLong("reviewedAtUtcMillis"),
                    rating = rating,
                    elapsedMillis = o.getLong("elapsedMillis").coerceAtLeast(0L),
                    schedulerVersion = o.optString("schedulerVersion", "fsrs-6")
                )
            )
        }

        val studyDatesArr = root.optJSONArray("activeStudyDates")
        val studyDates: Set<String>? = if (studyDatesArr != null) {
            buildSet<String> {
                for (i in 0 until studyDatesArr.length()) {
                    val dateRaw = studyDatesArr.optString(i, "")
                    if (parseStudyDate(dateRaw) != null) add(dateRaw.trim())
                }
            }
        } else null

        val displayObj = root.optJSONObject("display")
        val display = if (displayObj != null) {
            ParsedDisplay(
                themeMode = displayObj.optString("themeMode", ""),
                rubyMode = displayObj.optString("rubyMode", ""),
                toneMode = displayObj.optString("toneMode", ""),
                script = displayObj.optString("script", ""),
                slowAudio = displayObj.optBooleanOrNull("slowAudio"),
                quietMode = displayObj.optBooleanOrNull("quietMode"),
                autoPlayAudio = displayObj.optBooleanOrNull("autoPlayAudio"),
                readingTextSize = displayObj.optString("readingTextSize", "")
            )
        } else null

        return ParsedBackup(
            formatVersion = version,
            exportedAtUtcMillis = root.optLong("exportedAtUtcMillis", 0L),
            primaryTrack = root.optString("primaryTrack", ""),
            hasOnboarded = root.optBoolean("hasOnboarded", false),
            companionName = root.optString("companionName", ""),
            equippedAccessoryId = root.optString("equippedAccessoryId", ""),
            equippedSkinId = root.optString("equippedSkinId", ""),
            hasHideRankings = root.has("hideRankings"),
            hideRankings = root.optBoolean("hideRankings", false),
            activeLineId = root.optString("activeLineId", ""),
            hasUsedDictLongPress = root.optBoolean("hasUsedDictLongPress", false),
            hasUsedSlowLongPress = root.optBoolean("hasUsedSlowLongPress", false),
            newCardQuotaDate = root.optString("newCardQuotaDate", ""),
            newCardsStudiedToday = root.optInt("newCardsStudiedToday", 0),
            extraNewCardsGranted = root.optInt("extraNewCardsGranted", 0),
            activeStudyDates = studyDates,
            hasQuietModeSessions = root.has("quietModeSessions"),
            quietModeSessions = root.optInt("quietModeSessions", 0),
            display = display,
            cards = parsedCards,
            reviewLogs = parsedLogs,
            savedWords = parsedSaved,
            lessonProgress = parsedProgress
        )
    }

    private fun JSONObject.optBooleanOrNull(key: String): Boolean? {
        if (!has(key) || isNull(key)) return null
        return when (val v = opt(key)) {
            is Boolean -> v
            is String -> when {
                v.equals("true", ignoreCase = true) -> true
                v.equals("false", ignoreCase = true) -> false
                else -> null
            }
            else -> null
        }
    }
}

/** Applies backed-up display fields on top of [current], falling back to [current] for missing/invalid enum names. */
internal fun restoreDisplaySettings(current: DisplaySettings, raw: ParsedDisplay): DisplaySettings =
    current.copy(
        themeMode = runCatching { ThemeMode.valueOf(raw.themeMode) }.getOrDefault(current.themeMode),
        rubyMode = runCatching { RubyDisplayMode.valueOf(raw.rubyMode) }.getOrDefault(current.rubyMode),
        toneMode = runCatching { ToneDisplayMode.valueOf(raw.toneMode) }.getOrDefault(current.toneMode),
        script = runCatching { ScriptProfile.valueOf(raw.script) }.getOrDefault(current.script),
        slowAudio = raw.slowAudio ?: current.slowAudio,
        quietMode = raw.quietMode ?: current.quietMode,
        autoPlayAudio = raw.autoPlayAudio ?: current.autoPlayAudio,
        readingTextSize = runCatching { ReadingTextSize.valueOf(raw.readingTextSize) }.getOrDefault(current.readingTextSize)
    )

/**
 * Pure mirror of the pref-restore sequence in [BackupManager.importFromUri].
 * NOTE quiet-mode ordering: display restore (which increments `quietModeSessions` on a false→true
 * toggle) runs FIRST, then the backed-up `quietModeSessions` count overwrites it when present.
 */
internal fun planPrefsRestore(current: StoredPrefs, parsed: ParsedBackup): StoredPrefs {
    var next = current

    val restoredTrack = runCatching { StudyTrack.valueOf(parsed.primaryTrack) }.getOrNull()
    if (restoredTrack != null) {
        next = next.copy(
            primaryTrack = restoredTrack,
            display = next.display.copy(
                script = if (restoredTrack == StudyTrack.MANDO) ScriptProfile.CN_SIMP else ScriptProfile.HK_TRAD
            )
        )
    }
    if (parsed.hasOnboarded) next = next.copy(hasOnboarded = true)
    if (parsed.companionName.isNotBlank()) next = next.copy(companionName = parsed.companionName)
    if (parsed.equippedAccessoryId.isNotBlank()) next = next.copy(equippedAccessoryId = parsed.equippedAccessoryId)
    if (parsed.equippedSkinId.isNotBlank()) next = next.copy(equippedSkinId = parsed.equippedSkinId)
    if (parsed.hasHideRankings) next = next.copy(hideRankings = parsed.hideRankings)
    if (parsed.activeLineId.isNotBlank()) next = next.copy(activeLineId = parsed.activeLineId)
    if (parsed.hasUsedDictLongPress) next = next.copy(hasUsedDictLongPress = true)
    if (parsed.hasUsedSlowLongPress) next = next.copy(hasUsedSlowLongPress = true)
    if (parsed.newCardQuotaDate.isNotBlank()) {
        next = next.copy(
            newCardQuotaDate = parsed.newCardQuotaDate,
            newCardsStudiedToday = parsed.newCardsStudiedToday.coerceAtLeast(0),
            extraNewCardsGranted = parsed.extraNewCardsGranted.coerceAtLeast(0)
        )
    }
    if (parsed.display != null) {
        val restoredDisplay = restoreDisplaySettings(next.display, parsed.display)
        val delta = quietModeSessionDelta(before = next.display.quietMode, after = restoredDisplay.quietMode)
        next = next.copy(
            display = restoredDisplay,
            quietModeSessions = next.quietModeSessions + delta
        )
    }
    if (parsed.activeStudyDates != null) next = next.copy(activeStudyDates = parsed.activeStudyDates)
    if (parsed.hasQuietModeSessions) {
        next = next.copy(quietModeSessions = parsed.quietModeSessions.coerceAtLeast(0))
    }
    return next
}

/**
 * Offline SAF JSON backup/restore for user_data.db (zero storage permissions needed!).
 * - Bounded stream read (20 MB cap) to prevent OOM on invalid files.
 * - Full parse/validate BEFORE opening Room transaction (atomic all-or-nothing import).
 * - Deduplicates review_logs by (cardKey, reviewedAtUtcMillis, rating).
 * - Restores display settings (including ScriptProfile) AFTER setPrimaryTrack.
 */
object BackupManager {
    suspend fun exportToUri(
        context: Context,
        uri: Uri,
        dao: UserDataDao,
        prefs: StoredPrefs
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val cards = dao.getAllCards()
            val logs = dao.getAllReviewLogs()
            val saved = dao.getAllSavedWords()
            val progress = dao.getAllLessonProgress()

            val json = BackupJson.encode(
                BackupSnapshot(
                    exportedAtUtcMillis = System.currentTimeMillis(),
                    prefs = prefs,
                    cards = cards,
                    reviewLogs = logs,
                    savedWords = saved,
                    lessonProgress = progress
                )
            )

            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open backup destination")

            cards.size + saved.size + progress.size
        }
    }

    suspend fun importFromUri(
        context: Context,
        uri: Uri,
        db: UserDatabase,
        prefsStore: PrefsStore
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = readBoundedUtf8(context, uri)

            // 1. Parse and validate ALL entities before touching Room!
            val parsed = BackupJson.parse(raw)
            val parsedCards = parsed.cards
            val parsedSaved = parsed.savedWords
            val parsedProgress = parsed.lessonProgress
            val parsedLogs = parsed.reviewLogs

            // 2. Apply atomically inside Room transaction with log deduplication
            val dao = db.userDataDao()
            db.withTransaction {
                parsedCards.forEach { dao.upsertCard(it) }
                parsedSaved.forEach { dao.saveWord(it) }
                parsedProgress.forEach { dao.markEpisodeDone(it) }

                val existingLogKeys = dao.getAllReviewLogs()
                    .map { Triple(it.cardKey, it.reviewedAtUtcMillis, it.rating) }
                    .toHashSet()
                parsedLogs.forEach { log ->
                    val k = Triple(log.cardKey, log.reviewedAtUtcMillis, log.rating)
                    if (existingLogKeys.add(k)) {
                        dao.insertReviewLog(log)
                    }
                }
            }

            // 3. Restore prefs (display AFTER primaryTrack so script profile isn't clobbered!)
            runCatching { StudyTrack.valueOf(parsed.primaryTrack) }.getOrNull()?.let {
                prefsStore.setPrimaryTrack(it)
            }
            if (parsed.hasOnboarded) {
                prefsStore.setHasOnboarded(true)
            }
            parsed.companionName.takeIf { it.isNotBlank() }?.let { prefsStore.setCompanion(it) }
            parsed.equippedAccessoryId.takeIf { it.isNotBlank() }?.let { prefsStore.setAccessoryId(it) }
            parsed.equippedSkinId.takeIf { it.isNotBlank() }?.let { prefsStore.setSkinId(it) }
            if (parsed.hasHideRankings) prefsStore.setHideRankings(parsed.hideRankings)
            parsed.activeLineId.takeIf { it.isNotBlank() }?.let { prefsStore.setActiveLineId(it) }
            if (parsed.hasUsedDictLongPress) prefsStore.markDictLongPressUsed()
            if (parsed.hasUsedSlowLongPress) prefsStore.markSlowLongPressUsed()
            val quotaDate = parsed.newCardQuotaDate
            if (quotaDate.isNotBlank()) {
                prefsStore.setNewCardQuota(
                    dateIso = quotaDate,
                    studiedToday = parsed.newCardsStudiedToday,
                    extraGranted = parsed.extraNewCardsGranted
                )
            }
            val display = parsed.display
            if (display != null) {
                prefsStore.updateDisplay { current -> restoreDisplaySettings(current, display) }
            }
            // Restore study-rhythm metrics AFTER updateDisplay (so a quietMode false→true restore
            // does not add an extra synthetic session on top of the backed-up count).
            parsed.activeStudyDates?.let { dates ->
                prefsStore.setActiveStudyDates(dates)
            }
            if (parsed.hasQuietModeSessions) {
                prefsStore.setQuietModeSessions(parsed.quietModeSessions)
            }

            parsedCards.size + parsedSaved.size + parsedProgress.size
        }
    }

    private fun readBoundedUtf8(context: Context, uri: Uri): String {
        val input = context.contentResolver.openInputStream(uri) ?: error("Unable to read backup file")
        input.use { stream ->
            val buf = ByteArray(8192)
            val out = java.io.ByteArrayOutputStream()
            var total = 0L
            while (true) {
                val read = stream.read(buf)
                if (read == -1) break
                total += read
                BackupJson.requireWithinSizeLimit(total)
                out.write(buf, 0, read)
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }
}
