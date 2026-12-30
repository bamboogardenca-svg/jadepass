package app.jadepass.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

enum class DictFilter(val label: String) {
    ALL("All"),
    SAVED("Saved"),
    HK("Cantonese"),
    MANDO("Putonghua"),
    BRIDGE("Bridge Splits")
}

@Immutable
data class DictionaryMeta(
    val schemaVersion: Int = 1,
    val rowCount: Int = 0,
    val builtUtc: String = "",
    val sha256Short: String = ""
)

@Immutable
data class DictSearchEntry(
    val entryUid: String,
    val tradHk: String,
    val tradTw: String,
    val simpCn: String,
    val jyutping: String,
    val pinyinMark: String,
    val english: String,
    val pos: String,
    val regionTag: String,
    val registerTag: String,
    val mandarinEquivHk: String?,
    val mandarinEquivSc: String?,
    val bridgeShift: String?,
    val editorialNote: String
) {
    fun toWordEntry(): WordEntry = WordEntry(
        entryUid = entryUid,
        hk = tradHk,
        tw = tradTw,
        sc = simpCn,
        mandarinEquivHk = mandarinEquivHk,
        mandarinEquivSc = mandarinEquivSc,
        jyutping = jyutping,
        pinyin = pinyinMark,
        english = english,
        pos = buildString {
            append(pos.ifBlank { "Entry" })
            if (regionTag.isNotBlank()) {
                append(" · ")
                append(regionTag)
            }
            if (registerTag.equals("Colloquial", ignoreCase = true)) {
                append(" · Colloq.")
            }
        },
        note = editorialNote.ifBlank { english },
        bridgeShift = bridgeShift,
        xray = SeedContent.words[entryUid]?.xray
    )

    fun resolveDisplayText(script: ScriptProfile): String = when (script) {
        ScriptProfile.HK_TRAD -> tradHk
        ScriptProfile.TW_TRAD -> tradTw
        ScriptProfile.CN_SIMP -> simpCn
    }
}

/**
 * Strictly isolated READ-ONLY repository over assets/databases/dictionary.db
 * (CC-CEDICT CC BY-SA 4.0 + CC-Canto CC BY-SA 3.0 + editorial overrides).
 *
 * - Copies atomically to noBackupFilesDir (protects the 25 MB Auto Backup quota).
 * - Never uses SQLite ATTACH with user_data.db or curriculum.db.
 * - All SQLiteConnection operations are serialized under [lock] to prevent SQLITE_MISUSE.
 */
class DictionaryRepository(context: Context) {
    private val appContext = context.applicationContext
    private val driver = BundledSQLiteDriver()
    private val lock = Any()
    private var connection: SQLiteConnection? = null
    private var closed = false
    private var cachedMeta: DictionaryMeta = DictionaryMeta()

    private fun ensureOpenLocked(): SQLiteConnection {
        check(!closed) { "DictionaryRepository has been closed" }
        connection?.let { return it }

        val targetDir = File(appContext.noBackupFilesDir, "dictionaries").apply { mkdirs() }
        val dbFile = File(targetDir, "dictionary.db")
        val stampFile = File(targetDir, "dictionary.sha256")

        val manifestJson = runCatching {
            appContext.assets.open("databases/dictionary_manifest.json").bufferedReader().use { it.readText() }
        }.getOrNull()
        val manifestObj = manifestJson?.let { runCatching { JSONObject(it) }.getOrNull() }
        val expectedSha = manifestObj?.optString("db_sha256").orEmpty()

        val installedSha = if (stampFile.exists()) stampFile.readText().trim() else ""
        if (!dbFile.exists() || (expectedSha.isNotEmpty() && expectedSha != installedSha)) {
            val tmpFile = File(targetDir, "dictionary.db.tmp")
            try {
                appContext.assets.open("databases/dictionary.db").use { input ->
                    tmpFile.outputStream().use { output -> input.copyTo(output) }
                }
                // POSIX atomic replace — never delete dbFile before renameTo succeeds!
                if (!tmpFile.renameTo(dbFile)) {
                    error("Failed to install dictionary.db atomically")
                }
            } catch (t: Throwable) {
                tmpFile.delete()
                throw t
            }
        }

        val conn = driver.open(dbFile.absolutePath, SQLITE_OPEN_READONLY)
        if (expectedSha.isNotEmpty() && expectedSha != installedSha) {
            stampFile.writeText(expectedSha)
        }
        val rowCount = manifestObj?.optInt("row_count", 0)?.takeIf { it > 0 } ?: readRowCountLocked(conn)
        cachedMeta = DictionaryMeta(
            schemaVersion = manifestObj?.optInt("schema_version", 1) ?: 1,
            rowCount = rowCount,
            builtUtc = manifestObj?.optString("built_utc").orEmpty(),
            sha256Short = expectedSha.take(10)
        )
        connection = conn
        return conn
    }

    private fun readRowCountLocked(conn: SQLiteConnection): Int {
        var stmt: SQLiteStatement? = null
        return try {
            stmt = conn.prepare("SELECT COUNT(*) FROM entries")
            if (stmt.step()) stmt.getLong(0).toInt() else 0
        } catch (_: Throwable) {
            0
        } finally {
            stmt?.close()
        }
    }

    suspend fun getMeta(): DictionaryMeta = withContext(Dispatchers.IO) {
        synchronized(lock) {
            if (closed) return@synchronized DictionaryMeta()
            runCatching {
                ensureOpenLocked()
                cachedMeta
            }.getOrDefault(DictionaryMeta())
        }
    }

    suspend fun lookupByUid(entryUid: String): DictSearchEntry? = withContext(Dispatchers.IO) {
        synchronized(lock) {
            if (closed) return@synchronized null
            runCatching {
                val conn = ensureOpenLocked()
                var stmt: SQLiteStatement? = null
                try {
                    stmt = conn.prepare(
                        """
                        SELECT entry_uid, trad_hk, trad_tw, simp_cn, jyutping, pinyin_mark,
                               english, pos, region_tag, register_tag,
                               mandarin_equiv_hk, mandarin_equiv_sc, bridge_shift, editorial_note
                        FROM entries
                        WHERE entry_uid = ?
                        LIMIT 1
                        """.trimIndent()
                    )
                    stmt.bindText(1, entryUid)
                    if (stmt.step()) readEntry(stmt) else null
                } finally {
                    stmt?.close()
                }
            }.getOrNull()
        }
    }

    suspend fun search(
        rawQuery: String,
        filter: DictFilter = DictFilter.ALL,
        limit: Int = 40
    ): List<DictSearchEntry> = withContext(Dispatchers.IO) {
        synchronized(lock) {
            if (closed) return@synchronized emptyList()
            runCatching {
                val conn = ensureOpenLocked()
                val cleaned = rawQuery.trim()
                if (cleaned.isEmpty()) {
                    queryBrowseLocked(conn, filter, limit)
                } else {
                    queryFtsLocked(conn, cleaned, filter, limit)
                }
            }.getOrDefault(emptyList())
        }
    }

    private fun queryBrowseLocked(conn: SQLiteConnection, filter: DictFilter, limit: Int): List<DictSearchEntry> {
        val whereClause = filterSqlWhere(filter, prefix = "WHERE ")
        var stmt: SQLiteStatement? = null
        return try {
            stmt = conn.prepare(
                """
                SELECT entry_uid, trad_hk, trad_tw, simp_cn, jyutping, pinyin_mark,
                       english, pos, region_tag, register_tag,
                       mandarin_equiv_hk, mandarin_equiv_sc, bridge_shift, editorial_note
                FROM entries
                $whereClause
                ORDER BY is_common DESC, length(trad_hk) ASC, entry_uid ASC
                LIMIT ?
                """.trimIndent()
            )
            stmt.bindLong(1, limit.toLong())
            collectEntries(stmt)
        } finally {
            stmt?.close()
        }
    }

    private fun queryFtsLocked(
        conn: SQLiteConnection,
        rawQuery: String,
        filter: DictFilter,
        limit: Int
    ): List<DictSearchEntry> {
        val ftsQuery = buildSafeFtsQuery(rawQuery) ?: return emptyList()
        val filterClause = filterSqlWhere(filter, prefix = "AND ")
        var stmt: SQLiteStatement? = null
        return try {
            stmt = conn.prepare(
                """
                SELECT e.entry_uid, e.trad_hk, e.trad_tw, e.simp_cn, e.jyutping, e.pinyin_mark,
                       e.english, e.pos, e.region_tag, e.register_tag,
                       e.mandarin_equiv_hk, e.mandarin_equiv_sc, e.bridge_shift, e.editorial_note
                FROM entries_fts f
                JOIN entries e ON e.entry_uid = f.entry_uid
                WHERE entries_fts MATCH ?
                $filterClause
                ORDER BY
                    CASE WHEN e.trad_hk = ? OR e.simp_cn = ? THEN 0 ELSE 1 END,
                    e.is_common DESC,
                    bm25(entries_fts) ASC
                LIMIT ?
                """.trimIndent()
            )
            stmt.bindText(1, ftsQuery)
            stmt.bindText(2, rawQuery)
            stmt.bindText(3, rawQuery)
            stmt.bindLong(4, limit.toLong())
            collectEntries(stmt)
        } finally {
            stmt?.close()
        }
    }

    private fun filterSqlWhere(filter: DictFilter, prefix: String): String = when (filter) {
        DictFilter.ALL, DictFilter.SAVED -> ""
        DictFilter.HK -> "${prefix}region_tag = 'HK'"
        DictFilter.MANDO -> "${prefix}(region_tag = 'Pan-Chinese' OR entry_uid LIKE 'cmn_%')"
        DictFilter.BRIDGE -> "${prefix}length(bridge_shift) > 0"
    }

    private fun buildSafeFtsQuery(raw: String): String? {
        val hasHan = raw.codePoints().anyMatch { cp ->
            Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN
        }
        if (hasHan) {
            val hanChars = buildString {
                raw.codePoints().forEach { cp ->
                    if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN) {
                        appendCodePoint(cp)
                    }
                }
            }
            if (hanChars.isEmpty()) return null
            val tokens = if (hanChars.length == 1) {
                listOf("\"$hanChars\"")
            } else {
                (0 until hanChars.length - 1).map { i -> "\"${hanChars.substring(i, i + 2)}\"" }
            }
            return tokens.joinToString(" AND ")
        }

        // Preserve English words containing 'v' (e.g. "service", "have") AND allow ü/v romanization queries!
        val sanitized = raw
            .lowercase()
            .replace("u:", "u")
            .replace("ü", "u")
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .trim()
        val rawWords = sanitized.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (rawWords.isEmpty()) return null

        val exactQuery = rawWords.joinToString(" AND ") { "\"$it\"*" }

        // Also build a romanization-normalized query (strip tones 1..6 and map v->u) ONLY if different
        val romWords = rawWords.mapNotNull { w ->
            val stripped = w.replace("v", "u").replace(Regex("[1-6]+$"), "")
            stripped.takeIf { it.isNotBlank() }
        }
        val romQuery = if (romWords.isNotEmpty() && romWords != rawWords) {
            romWords.joinToString(" AND ") { "\"$it\"*" }
        } else null

        return if (romQuery != null) "($exactQuery) OR ($romQuery)" else exactQuery
    }

    private fun collectEntries(stmt: SQLiteStatement): List<DictSearchEntry> {
        val list = ArrayList<DictSearchEntry>()
        while (stmt.step()) list.add(readEntry(stmt))
        return list
    }

    private fun textOrEmpty(stmt: SQLiteStatement, col: Int): String =
        if (stmt.isNull(col)) "" else stmt.getText(col)

    private fun readEntry(stmt: SQLiteStatement): DictSearchEntry = DictSearchEntry(
        entryUid = textOrEmpty(stmt, 0),
        tradHk = textOrEmpty(stmt, 1),
        tradTw = textOrEmpty(stmt, 2),
        simpCn = textOrEmpty(stmt, 3),
        jyutping = textOrEmpty(stmt, 4),
        pinyinMark = textOrEmpty(stmt, 5),
        english = textOrEmpty(stmt, 6),
        pos = textOrEmpty(stmt, 7),
        regionTag = textOrEmpty(stmt, 8),
        registerTag = textOrEmpty(stmt, 9),
        mandarinEquivHk = textOrEmpty(stmt, 10).ifBlank { null },
        mandarinEquivSc = textOrEmpty(stmt, 11).ifBlank { null },
        bridgeShift = textOrEmpty(stmt, 12).ifBlank { null },
        editorialNote = textOrEmpty(stmt, 13)
    )

    fun close() = synchronized(lock) {
        closed = true
        connection?.close()
        connection = null
    }
}
