package app.jadepass.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Offline SAF JSON backup/restore for user_data.db (zero storage permissions needed!).
 * - Bounded stream read (20 MB cap) to prevent OOM on invalid files.
 * - Full parse/validate BEFORE opening Room transaction (atomic all-or-nothing import).
 * - Deduplicates review_logs by (cardKey, reviewedAtUtcMillis, rating).
 * - Restores display settings (including ScriptProfile) AFTER setPrimaryTrack.
 */
object BackupManager {
    private const val BACKUP_FORMAT_VERSION = 1
    private const val MAX_BACKUP_BYTES = 20L * 1024L * 1024L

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

            val root = JSONObject().apply {
                put("formatVersion", BACKUP_FORMAT_VERSION)
                put("exportedAtUtcMillis", System.currentTimeMillis())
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
                    cards.forEach { c ->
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
                    logs.forEach { l ->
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
                    saved.forEach { s ->
                        put(JSONObject().apply {
                            put("entryUid", s.entryUid)
                            put("savedAtUtcMillis", s.savedAtUtcMillis)
                        })
                    }
                })
                put("lessonProgress", JSONArray().apply {
                    progress.forEach { p ->
                        put(JSONObject().apply {
                            put("episodeId", p.episodeId)
                            put("completedAtUtcMillis", p.completedAtUtcMillis)
                        })
                    }
                })
            }

            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(root.toString(2).toByteArray(Charsets.UTF_8))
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
            val root = JSONObject(raw)
            val version = root.optInt("formatVersion", 0)
            require(version == BACKUP_FORMAT_VERSION) { "Unsupported backup version: $version" }

            // 1. Parse and validate ALL entities before touching Room!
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
            val trackStr = root.optString("primaryTrack", "")
            runCatching { StudyTrack.valueOf(trackStr) }.getOrNull()?.let {
                prefsStore.setPrimaryTrack(it)
            }
            if (root.optBoolean("hasOnboarded", false)) {
                prefsStore.setHasOnboarded(true)
            }
            root.optString("companionName", "").takeIf { it.isNotBlank() }?.let { prefsStore.setCompanion(it) }
            root.optString("equippedAccessoryId", "").takeIf { it.isNotBlank() }?.let { prefsStore.setAccessoryId(it) }
            root.optString("equippedSkinId", "").takeIf { it.isNotBlank() }?.let { prefsStore.setSkinId(it) }
            if (root.has("hideRankings")) prefsStore.setHideRankings(root.optBoolean("hideRankings", false))
            root.optString("activeLineId", "").takeIf { it.isNotBlank() }?.let { prefsStore.setActiveLineId(it) }
            if (root.optBoolean("hasUsedDictLongPress", false)) prefsStore.markDictLongPressUsed()
            if (root.optBoolean("hasUsedSlowLongPress", false)) prefsStore.markSlowLongPressUsed()
            val quotaDate = root.optString("newCardQuotaDate", "")
            if (quotaDate.isNotBlank()) {
                prefsStore.setNewCardQuota(
                    dateIso = quotaDate,
                    studiedToday = root.optInt("newCardsStudiedToday", 0),
                    extraGranted = root.optInt("extraNewCardsGranted", 0)
                )
            }
            val displayObj = root.optJSONObject("display")
            if (displayObj != null) {
                prefsStore.updateDisplay { current ->
                    current.copy(
                        themeMode = runCatching { ThemeMode.valueOf(displayObj.optString("themeMode", "")) }.getOrDefault(current.themeMode),
                        rubyMode = runCatching { RubyDisplayMode.valueOf(displayObj.optString("rubyMode", "")) }.getOrDefault(current.rubyMode),
                        toneMode = runCatching { ToneDisplayMode.valueOf(displayObj.optString("toneMode", "")) }.getOrDefault(current.toneMode),
                        script = runCatching { ScriptProfile.valueOf(displayObj.optString("script", "")) }.getOrDefault(current.script),
                        slowAudio = displayObj.optBoolean("slowAudio", current.slowAudio),
                        quietMode = displayObj.optBoolean("quietMode", current.quietMode),
                        autoPlayAudio = displayObj.optBoolean("autoPlayAudio", current.autoPlayAudio),
                        readingTextSize = runCatching { ReadingTextSize.valueOf(displayObj.optString("readingTextSize", "")) }.getOrDefault(current.readingTextSize)
                    )
                }
            }
            // Restore study-rhythm metrics AFTER updateDisplay (so a quietMode false→true restore
            // does not add an extra synthetic session on top of the backed-up count).
            val studyDatesArr = root.optJSONArray("activeStudyDates")
            if (studyDatesArr != null) {
                val dates = buildSet {
                    for (i in 0 until studyDatesArr.length()) {
                        val raw = studyDatesArr.optString(i, "")
                        if (parseStudyDate(raw) != null) add(raw.trim())
                    }
                }
                prefsStore.setActiveStudyDates(dates)
            }
            if (root.has("quietModeSessions")) {
                prefsStore.setQuietModeSessions(root.optInt("quietModeSessions", 0))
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
                if (total > MAX_BACKUP_BYTES) {
                    error("Backup file exceeds 20 MB safety limit")
                }
                out.write(buf, 0, read)
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }
}
