package app.jadepass.data

import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.BeforeClass
import org.junit.Test
import org.sqlite.SQLiteConfig
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException

/**
 * Real SQLite / FTS5 ranking test over a temporary read-only copy of the bundled
 * `app/src/main/assets/databases/dictionary.db`, executed via `org.xerial:sqlite-jdbc`.
 *
 * The SQL text and bind-order helpers are taken from [DictionarySearchSql], which
 * [DictionaryRepository] itself uses, so ranking, exact-match precedence, `is_common`
 * curation ordering, filter clauses and the FTS5 query path are exercised against the
 * real `entries` + `entries_fts` tables. Pure curation/dedupe precedence is covered
 * separately so those rules stay testable without JDBC.
 */
class DictionaryRankingTest {

    private data class EntryRow(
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
        fun toEntry(): DictSearchEntry = DictSearchEntry(
            entryUid = entryUid,
            tradHk = tradHk,
            tradTw = tradTw,
            simpCn = simpCn,
            jyutping = jyutping,
            pinyinMark = pinyinMark,
            english = english,
            pos = pos,
            regionTag = regionTag,
            registerTag = registerTag,
            mandarinEquivHk = mandarinEquivHk,
            mandarinEquivSc = mandarinEquivSc,
            bridgeShift = bridgeShift,
            editorialNote = editorialNote
        )
    }

    companion object {
        private const val ROW_LIMIT = 40
        private lateinit var dbCopy: File
        private lateinit var conn: Connection

        private fun locateBundledDb(): File {
            val relative = "assets/databases/dictionary.db"
            val candidates = ArrayList<File>()
            var dir: File? = File(System.getProperty("user.dir", ".")).absoluteFile
            repeat(6) {
                val current = dir ?: return@repeat
                candidates.add(File(current, "app/src/main/$relative"))
                candidates.add(File(current, "src/main/$relative"))
                dir = current.parentFile
            }
            return candidates.firstOrNull { it.isFile }
                ?: throw IllegalStateException(
                    "Bundled dictionary.db not found from ${System.getProperty("user.dir")}"
                )
        }

        @BeforeClass
        @JvmStatic
        fun openReadOnlySnapshot() {
            val source = locateBundledDb()
            dbCopy = Files.createTempFile("jadepass-dictionary-", ".db").toFile()
            Files.copy(source.toPath(), dbCopy.toPath(), StandardCopyOption.REPLACE_EXISTING)
            dbCopy.deleteOnExit()
            val config = SQLiteConfig()
            config.setReadOnly(true)
            conn = config.createConnection("jdbc:sqlite:${dbCopy.absolutePath}")
        }

        @AfterClass
        @JvmStatic
        fun closeSnapshot() {
            if (::conn.isInitialized) runCatching { conn.close() }
            if (::dbCopy.isInitialized) dbCopy.delete()
        }
    }

    private fun bindArgs(stmt: PreparedStatement, args: List<Any>) {
        args.forEachIndexed { index, arg ->
            when (arg) {
                is String -> stmt.setString(index + 1, arg)
                is Int -> stmt.setInt(index + 1, arg)
                else -> error("Unsupported bind argument: $arg")
            }
        }
    }

    private fun readRow(rs: ResultSet): EntryRow = EntryRow(
        entryUid = rs.getString(1),
        tradHk = rs.getString(2),
        tradTw = rs.getString(3),
        simpCn = rs.getString(4),
        jyutping = rs.getString(5),
        pinyinMark = rs.getString(6),
        english = rs.getString(7),
        pos = rs.getString(8),
        regionTag = rs.getString(9),
        registerTag = rs.getString(10),
        mandarinEquivHk = rs.getString(11)?.ifBlank { null },
        mandarinEquivSc = rs.getString(12)?.ifBlank { null },
        bridgeShift = rs.getString(13)?.ifBlank { null },
        editorialNote = rs.getString(14).orEmpty()
    )

    private fun readRows(stmt: PreparedStatement): List<EntryRow> =
        stmt.executeQuery().use { rs ->
            val rows = ArrayList<EntryRow>()
            while (rs.next()) rows.add(readRow(rs))
            rows
        }

    /** Mirrors `DictionaryRepository.queryFtsLocked`. */
    private fun queryFts(
        ftsQuery: String,
        exactText: String,
        filter: DictFilter = DictFilter.ALL,
        limit: Int = ROW_LIMIT
    ): List<EntryRow> {
        val clause = DictionarySearchSql.filterClause(filter, "AND ", entryUidColumn = "e.entry_uid")
        return conn.prepareStatement(DictionarySearchSql.ftsSql(clause)).use { stmt ->
            bindArgs(stmt, DictionarySearchSql.ftsArgs(ftsQuery, exactText, limit))
            readRows(stmt)
        }
    }

    /** Mirrors `DictionaryRepository.queryRomanizationLocked`. */
    private fun queryRomanization(
        plan: DictionarySearchQuery.Plan.Romanization,
        filter: DictFilter = DictFilter.ALL,
        limit: Int = ROW_LIMIT
    ): List<EntryRow> {
        val clause = DictionarySearchSql.filterClause(filter, "AND ")
        return conn.prepareStatement(DictionarySearchSql.romanizationSql(clause)).use { stmt ->
            bindArgs(stmt, DictionarySearchSql.romanizationArgs(plan, limit))
            readRows(stmt)
        }
    }

    private fun queryBrowse(filter: DictFilter, limit: Int = 5): List<EntryRow> {
        val clause = DictionarySearchSql.filterClause(filter, "WHERE ")
        return conn.prepareStatement(DictionarySearchSql.browseSql(clause)).use { stmt ->
            stmt.setInt(1, limit)
            readRows(stmt)
        }
    }

    private fun queryLong(sql: String, vararg args: Any): Long =
        conn.prepareStatement(sql).use { stmt ->
            bindArgs(stmt, args.toList())
            stmt.executeQuery().use { rs ->
                assertTrue("query returned no row: $sql", rs.next())
                rs.getLong(1)
            }
        }

    private fun queryColumn(sql: String, vararg args: Any): List<String> =
        conn.prepareStatement(sql).use { stmt ->
            bindArgs(stmt, args.toList())
            stmt.executeQuery().use { rs ->
                val values = ArrayList<String>()
                while (rs.next()) values.add(rs.getString(1))
                values
            }
        }

    private fun queryOne(sql: String, vararg args: Any): String? =
        queryColumn(sql, *args).firstOrNull()

    private fun hanziPlan(raw: String): DictionarySearchQuery.Plan.Hanzi {
        val plan = DictionarySearchQuery.plan(raw)
        assertTrue("Expected Hanzi plan for '$raw' but was $plan", plan is DictionarySearchQuery.Plan.Hanzi)
        return plan as DictionarySearchQuery.Plan.Hanzi
    }

    private fun romanPlan(raw: String): DictionarySearchQuery.Plan.Romanization {
        val plan = DictionarySearchQuery.plan(raw)
        assertTrue("Expected Romanization plan for '$raw' but was $plan", plan is DictionarySearchQuery.Plan.Romanization)
        return plan as DictionarySearchQuery.Plan.Romanization
    }

    private fun row(
        uid: String,
        tradHk: String,
        jyutping: String,
        mandarinEquivHk: String? = null,
        mandarinEquivSc: String? = null
    ) = DictSearchEntry(
        entryUid = uid,
        tradHk = tradHk,
        tradTw = tradHk,
        simpCn = tradHk,
        jyutping = jyutping,
        pinyinMark = "",
        english = "gloss",
        pos = "",
        regionTag = "HK",
        registerTag = "",
        mandarinEquivHk = mandarinEquivHk,
        mandarinEquivSc = mandarinEquivSc,
        bridgeShift = null,
        editorialNote = ""
    )

    @Test
    fun bundledDatabaseHasExpectedProvenanceAndNoWordsHkLeak() {
        val entries = queryLong("SELECT COUNT(*) FROM entries")
        val metaRowCount = queryLong("SELECT CAST(value AS INTEGER) FROM meta WHERE key = 'row_count'")
        assertTrue("expected a populated bundled dictionary, got $entries rows", entries > 150_000L)
        assertEquals(entries, metaRowCount)

        // Only the quarantined/excluded-free sources ship in dictionary.db.
        assertEquals(
            listOf("cc-canto", "cc-cedict", "editorial-override"),
            queryColumn("SELECT DISTINCT source FROM entries ORDER BY source")
        )
        assertEquals(
            listOf("CC BY 4.0", "CC BY-SA 3.0", "CC BY-SA 4.0"),
            queryColumn("SELECT DISTINCT license FROM entries ORDER BY license")
        )
        assertEquals(
            0L,
            queryLong(
                """
                SELECT COUNT(*) FROM entries
                WHERE lower(source) LIKE '%words%'
                   OR lower(license) LIKE '%words%'
                   OR lower(entry_uid) LIKE 'whk%'
                   OR lower(entry_uid) LIKE 'words%'
                   OR lower(english) LIKE '%words.hk%'
                   OR lower(editorial_note) LIKE '%words.hk%'
                """.trimIndent()
            )
        )
        assertEquals(
            0L,
            queryLong("SELECT COUNT(*) FROM entries_fts WHERE entries_fts MATCH ?", "\"words.hk\"")
        )
        assertTrue(
            "meta licenses must document the words.hk exclusion",
            queryOne("SELECT value FROM meta WHERE key = 'licenses'").orEmpty().contains("NO words.hk")
        )
        assertFalse(
            "meta sources must not list words.hk",
            queryOne("SELECT value FROM meta WHERE key = 'sources'").orEmpty().lowercase().contains("words.hk")
        )

        // Every representative query result comes only from allowed sources.
        val representativeUids = buildList {
            for (raw in listOf("凍檸茶", "唔該", "走冰", "你好")) {
                val plan = hanziPlan(raw)
                addAll(queryFts(plan.ftsQuery, raw).map { it.entryUid })
            }
            for (raw in listOf("dung3 ling4 caa4", "m4 goi1")) {
                addAll(queryRomanization(romanPlan(raw)).map { it.entryUid })
            }
        }
        assertTrue("representative queries must return rows", representativeUids.isNotEmpty())
        val placeholders = representativeUids.joinToString(",") { "?" }
        assertEquals(
            0L,
            queryLong(
                "SELECT COUNT(*) FROM entries WHERE entry_uid IN ($placeholders) " +
                    "AND source NOT IN ('cc-canto', 'cc-cedict', 'editorial-override')",
                *representativeUids.toTypedArray()
            )
        )
    }

    @Test
    fun fts5IndexIsPopulatedUnderSqliteJdbc() {
        assertEquals(
            1L,
            queryLong(
                "SELECT COUNT(*) FROM sqlite_master WHERE name = 'entries_fts' AND instr(lower(sql), 'fts5') > 0"
            )
        )
        assertEquals(
            "entries_fts must hold one row per entries row",
            queryLong("SELECT COUNT(*) FROM entries"),
            queryLong("SELECT COUNT(*) FROM entries_fts")
        )
        assertTrue(
            "FTS5 trigram/bigram index should contain 凍檸",
            queryLong("SELECT COUNT(*) FROM entries_fts WHERE entries_fts MATCH ?", "\"凍檸\"") > 0L
        )
    }

    @Test
    fun jdbcSnapshotConnectionIsReadOnly() {
        try {
            conn.createStatement().use { it.executeUpdate("CREATE TABLE should_fail (id INTEGER)") }
            fail("read-only JDBC snapshot must reject writes")
        } catch (expected: SQLException) {
            // expected: SQLITE_READONLY
        }
    }

    @Test
    fun dungLingCaaRanksExactEntryFirst() {
        val plan = hanziPlan("凍檸茶")
        assertEquals("凍檸茶", plan.hanzi)
        assertEquals("\"凍檸\" AND \"檸茶\"", plan.ftsQuery)

        val rows = queryFts(plan.ftsQuery, "凍檸茶")
        assertTrue("expected at least one 凍檸茶 match", rows.isNotEmpty())
        val first = rows.first()
        assertEquals("yue_0482cb69ce", first.entryUid)
        assertEquals("凍檸茶", first.tradHk)
        assertEquals("dung3 ling4 caa4", first.jyutping)
        assertEquals("iced lemon tea", first.english)
        assertTrue(rows.all { it.tradHk == "凍檸茶" })

        // No curated supplement covers 凍檸茶; the combined repository order starts with the DB exact hit.
        assertTrue(curatedMatches(plan, DictFilter.ALL).isEmpty())
        val ordered = dedupeEntries(rows.map { it.toEntry() }, ROW_LIMIT)
        assertTrue(ordered.isNotEmpty())
        assertEquals("yue_0482cb69ce", ordered.first().entryUid)
    }

    @Test
    fun zauBingRanksCommonEditorialRowBeforeRawDuplicateAndDedupeKeepsCuratedOne() {
        val plan = hanziPlan("走冰")
        val rows = queryFts(plan.ftsQuery, "走冰")
        assertTrue("expected at least two 走冰 rows", rows.size >= 2)
        assertEquals(listOf("yue_zau2bing1", "yue_7f273d4a4d"), rows.map { it.entryUid }.take(2))
        assertEquals("走冰", rows[0].tradHk)
        assertEquals("走冰", rows[1].tradHk)
        assertTrue(rows.all { it.tradHk == "走冰" })
        // Editorial override (is_common=1, has Mandarin equivalent 去冰) precedes the raw cc-canto row.
        assertEquals("去冰", rows[0].mandarinEquivHk)
        assertEquals("去冰", rows[0].mandarinEquivSc)
        assertNull(rows[1].mandarinEquivHk)

        // Curated supplements only hold 走辣 / 走甜, so the DB base is the repository result.
        assertTrue(curatedMatches(plan, DictFilter.ALL).isEmpty())
        val ordered = dedupeEntries(rows.map { it.toEntry() }, ROW_LIMIT)
        assertEquals(listOf("yue_zau2bing1"), ordered.map { it.entryUid })

        // Toneless reading follows the same common-first ordering.
        val roman = romanPlan("zau bing")
        assertEquals("zau bing", roman.phrase)
        val romanRows = queryRomanization(roman)
        assertTrue(romanRows.isNotEmpty())
        assertEquals("yue_zau2bing1", romanRows.first().entryUid)
    }

    @Test
    fun ngGoiRanksExactCommonRowFirstAndDedupeCollapsesRawDuplicate() {
        val plan = hanziPlan("唔該")
        assertEquals("\"唔該\"", plan.ftsQuery)
        val rows = queryFts(plan.ftsQuery, "唔該")
        assertTrue("expected multiple 唔該 matches", rows.size >= 3)
        val first = rows.first()
        assertEquals("yue_m4goi1", first.entryUid)
        assertEquals("唔該", first.tradHk)
        assertEquals("m4 goi1", first.jyutping)
        assertNotNull("editorial row must carry a Mandarin equivalent", first.mandarinEquivHk)

        // Exact-text rows (editorial override + raw cc-canto duplicate) rank ahead of compound entries.
        val exactCount = rows.count { it.tradHk == "唔該" || it.simpCn == "唔該" }
        assertEquals(2, exactCount)
        assertTrue(rows.take(exactCount).all { it.tradHk == "唔該" })
        assertEquals("yue_524354dcbf", rows[1].entryUid)
        assertNull(rows[1].mandarinEquivHk)
        assertTrue(rows.drop(exactCount).none { it.tradHk == "唔該" })

        // No curated 唔該 supplement; dedupe collapses the duplicate display+reading pair and keeps the
        // common row (which already carries the Mandarin equivalent).
        assertTrue(curatedMatches(plan, DictFilter.ALL).isEmpty())
        val ordered = dedupeEntries(rows.map { it.toEntry() }, ROW_LIMIT)
        assertEquals("yue_m4goi1", ordered.first().entryUid)
        assertEquals(1, ordered.count { it.tradHk == "唔該" })
        assertEquals(rows.size - 1, ordered.size)
    }

    @Test
    fun neiHouRanksExactHelloEntryBeforeCompoundEntries() {
        val plan = hanziPlan("你好")
        val rows = queryFts(plan.ftsQuery, "你好")
        assertTrue("expected exact hello plus compound matches", rows.size >= 2)
        val first = rows.first()
        assertEquals("cmn_a2d94bc486", first.entryUid)
        assertEquals("你好", first.tradHk)
        assertEquals("Pan-Chinese", first.regionTag)
        assertEquals("nei5 hou2", first.jyutping)
        assertEquals("nǐ hǎo", first.pinyinMark)

        val firstNonExact = rows.indexOfFirst { it.tradHk != "你好" && it.simpCn != "你好" }
        assertTrue("expected compound matches after the exact entry", firstNonExact > 0)
        assertTrue(rows.take(firstNonExact).all { it.tradHk == "你好" || it.simpCn == "你好" })
        assertTrue(rows.drop(firstNonExact).none { it.tradHk == "你好" || it.simpCn == "你好" })
    }

    @Test
    fun romanizationDungLingCaaMatchesExactReadingFirst() {
        val plan = romanPlan("dung3 ling4 caa4")
        assertEquals(listOf("dung", "ling", "caa"), plan.tokens)
        assertEquals("dung ling caa", plan.phrase)
        assertEquals("dunglingcaa", plan.compact)
        assertEquals("dung3 ling4 caa4", plan.exactKey)

        val rows = queryRomanization(plan)
        assertTrue("expected 凍檸茶 for dung3 ling4 caa4", rows.isNotEmpty())
        assertEquals("yue_0482cb69ce", rows.first().entryUid)
        assertEquals("凍檸茶", rows.first().tradHk)
        assertTrue(curatedMatches(plan, DictFilter.ALL).isEmpty())

        // Concatenated toneless input still splits into the same syllables and hits the same row.
        val compactPlan = romanPlan("dunglingcaa")
        assertEquals(listOf("dung", "ling", "caa"), compactPlan.tokens)
        assertEquals("dunglingcaa", compactPlan.exactKey)
        val compactRows = queryRomanization(compactPlan)
        assertTrue(compactRows.isNotEmpty())
        assertEquals("yue_0482cb69ce", compactRows.first().entryUid)
    }

    @Test
    fun romanizationMGoiRanksCommonExactRowFirstAndDedupeKeepsOneNgGoi() {
        val plan = romanPlan("m4 goi1")
        assertEquals(listOf("m", "goi"), plan.tokens)
        assertEquals("m goi", plan.phrase)
        assertEquals("m4 goi1", plan.exactKey)

        val rows = queryRomanization(plan)
        assertTrue("expected multiple m run rows", rows.size >= 3)
        assertEquals("yue_m4goi1", rows[0].entryUid)
        assertEquals("唔該", rows[0].tradHk)
        assertEquals("yue_524354dcbf", rows[1].entryUid)
        assertEquals("唔該", rows[1].tradHk)

        // Both exact "m4 goi1" readings rank ahead of entries with longer readings (e.g. 唔該晒).
        val exactReading = rows.takeWhile { it.jyutping == "m4 goi1" }
        assertEquals(2, exactReading.size)
        assertTrue(rows.drop(exactReading.size).all { it.jyutping != "m4 goi1" })

        assertTrue(curatedMatches(plan, DictFilter.ALL).isEmpty())
        val ordered = dedupeEntries(rows.map { it.toEntry() }, ROW_LIMIT)
        assertEquals("yue_m4goi1", ordered.first().entryUid)
        assertEquals(1, ordered.count { it.tradHk == "唔該" })
        assertEquals(rows.size - 1, ordered.size)

        // Toneless input takes the phrase-match rank (1) but keeps the same common-first order.
        val toneless = romanPlan("m goi")
        assertEquals("m goi", toneless.phrase)
        val tonelessRows = queryRomanization(toneless)
        assertTrue(tonelessRows.isNotEmpty())
        assertEquals("yue_m4goi1", tonelessRows.first().entryUid)
        assertEquals("yue_524354dcbf", tonelessRows[1].entryUid)
    }

    @Test
    fun filtersApplyOnRankedFtsAndRomanizationQueries() {
        val zauBing = hanziPlan("走冰")
        assertEquals(2, queryFts(zauBing.ftsQuery, "走冰", DictFilter.HK).size)
        assertEquals(
            listOf("yue_zau2bing1"),
            queryFts(zauBing.ftsQuery, "走冰", DictFilter.BRIDGE).map { it.entryUid }
        )
        assertTrue(queryFts(zauBing.ftsQuery, "走冰", DictFilter.MANDO).isEmpty())

        // MANDO filter must qualify entry_uid in the FTS join (entries_fts also exposes entry_uid).
        val hello = hanziPlan("你好")
        val mando = queryFts(hello.ftsQuery, "你好", DictFilter.MANDO)
        assertEquals(listOf("cmn_a2d94bc486"), mando.map { it.entryUid })
        assertTrue(mando.all { it.regionTag == "Pan-Chinese" || it.entryUid.startsWith("cmn_") })

        // Romanization + MANDO filter on a Cantonese-only reading yields nothing.
        assertTrue(queryRomanization(romanPlan("m4 goi1"), DictFilter.MANDO).isEmpty())

        // Browse route orders by is_common DESC, length(trad_hk), entry_uid and respects the filter.
        val browseMando = queryBrowse(DictFilter.MANDO, limit = 5)
        assertTrue(browseMando.isNotEmpty())
        assertTrue(browseMando.all { it.regionTag == "Pan-Chinese" || it.entryUid.startsWith("cmn_") })
        val browseAll = queryBrowse(DictFilter.ALL, limit = 5)
        assertTrue(browseAll.isNotEmpty())
        assertEquals(browseAll.size, browseAll.distinctBy { it.entryUid }.size)
        assertTrue(
            "browse must keep short common forms first",
            browseAll.all { it.tradHk.length <= 2 }
        )
    }

    @Test
    fun curatedSupplementsPrecedeDatabaseRowsAndRespectFilters() {
        val zauTim = hanziPlan("走甜")
        val curated = curatedMatches(zauTim, DictFilter.ALL)
        assertEquals(listOf("yue_zau2tim4"), curated.map { it.entryUid })
        assertEquals("zau2 tim4", curated.single().jyutping)
        assertTrue(curated.single().hasMandarinEquiv())

        // dictionary.db has no 走甜 row; the curated supplement supplies it.
        assertTrue(queryFts(zauTim.ftsQuery, "走甜").isEmpty())
        val merged = dedupeEntries(
            curatedMatches(zauTim, DictFilter.ALL) + queryFts(zauTim.ftsQuery, "走甜").map { it.toEntry() },
            ROW_LIMIT
        )
        assertEquals(listOf("yue_zau2tim4"), merged.map { it.entryUid })

        val zauLaat = hanziPlan("走辣")
        assertEquals(listOf("yue_zau2laat6"), curatedMatches(zauLaat, DictFilter.ALL).map { it.entryUid })

        // Filter semantics for curated rows.
        assertTrue(curatedMatches(zauTim, DictFilter.MANDO).isEmpty())
        assertTrue(curatedMatches(zauTim, DictFilter.SAVED).isEmpty())
        assertEquals(listOf("yue_zau2tim4"), curatedMatches(zauTim, DictFilter.HK).map { it.entryUid })
        assertEquals(listOf("yue_zau2tim4"), curatedMatches(zauTim, DictFilter.BRIDGE).map { it.entryUid })

        // Romanization / English plans reach the same curated rows.
        assertEquals(
            listOf("yue_zau2tim4"),
            curatedMatches(romanPlan("zau2 tim4"), DictFilter.ALL).map { it.entryUid }
        )
        assertEquals(
            listOf("yue_zau2tim4"),
            curatedMatches(romanPlan("zau tim"), DictFilter.ALL).map { it.entryUid }
        )
        assertTrue(curatedMatches(romanPlan("zau bing"), DictFilter.ALL).isEmpty())
        assertEquals(
            setOf("yue_zau2tim4"),
            curatedMatches(DictionarySearchQuery.plan("no sugar"), DictFilter.ALL).map { it.entryUid }.toSet()
        )

        // Hanzi substring semantics: single-char query hits both, longer query containing 走甜 hits 走甜.
        assertEquals(
            setOf("yue_zau2laat6", "yue_zau2tim4"),
            curatedMatches(hanziPlan("走"), DictFilter.ALL).map { it.entryUid }.toSet()
        )
        assertEquals(
            listOf("yue_zau2tim4"),
            curatedMatches(hanziPlan("走甜品"), DictFilter.ALL).map { it.entryUid }
        )
        assertTrue(curatedMatches(DictionarySearchQuery.Plan.None, DictFilter.ALL).isEmpty())
    }

    @Test
    fun dedupeKeepsFirstRowUnlessLaterRowAddsMandarinEquivalent() {
        val rawNoEquiv = row("raw", "走冰", "zau2 bing1")
        val curatedEquiv = row("curated", "走冰", "zau2 bing1", mandarinEquivHk = "去冰", mandarinEquivSc = "去冰")
        val otherEquiv = row("other", "走冰", "zau2 bing1", mandarinEquivHk = "去冰", mandarinEquivSc = "去冰")

        // Curated-first merge: curated row stays ahead of a raw duplicate and blocks replacement.
        assertEquals(listOf("curated"), dedupeEntries(listOf(curatedEquiv, rawNoEquiv), ROW_LIMIT).map { it.entryUid })

        // Later duplicate upgrades an equivalent-less earlier row.
        assertEquals(listOf("curated"), dedupeEntries(listOf(rawNoEquiv, curatedEquiv), ROW_LIMIT).map { it.entryUid })

        // First row wins when both or neither have a Mandarin equivalent.
        assertEquals(listOf("curated"), dedupeEntries(listOf(curatedEquiv, otherEquiv), ROW_LIMIT).map { it.entryUid })
        val rawNoEquiv2 = row("raw2", "走冰", "zau2 bing1")
        assertEquals(listOf("raw"), dedupeEntries(listOf(rawNoEquiv, rawNoEquiv2), ROW_LIMIT).map { it.entryUid })

        // Different reading is not merged; blank readings are keyed by entryUid.
        val diffReading = row("diff", "走冰", "zau2 bing2")
        assertEquals(
            listOf("raw", "diff"),
            dedupeEntries(listOf(rawNoEquiv, diffReading), ROW_LIMIT).map { it.entryUid }
        )
        val noReadingA = row("a", "走冰", "")
        val noReadingB = row("b", "走冰", "")
        assertEquals(
            listOf("a", "b"),
            dedupeEntries(listOf(noReadingA, noReadingB), ROW_LIMIT).map { it.entryUid }
        )

        // Insertion order preserved, limit applied after dedupe.
        val list = listOf(curatedEquiv, rawNoEquiv, diffReading, row("third", "走甜", "zau2 tim4"))
        assertEquals(listOf("curated", "diff"), dedupeEntries(list, 2).map { it.entryUid })
    }
}
