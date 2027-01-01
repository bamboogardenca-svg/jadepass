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
import java.text.Normalizer
import java.util.Locale

enum class DictFilter(val label: String) {
    ALL("All"),
    SAVED("Saved"),
    HK("Cantonese"),
    MANDO("Mandarin"),
    BRIDGE("HK/GZ word swaps")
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
    fun toWordEntry(): WordEntry {
        // Mandarin-only rows (no Cantonese reading) are themselves the Mandarin form;
        // HK rows without an explicit equivalent must stay Cantonese-only in the gloss sheet.
        val mandarinOnly = regionTag == "Pan-Chinese" && jyutping.isBlank()
        return WordEntry(
            entryUid = entryUid,
            hk = tradHk,
            tw = tradTw,
            sc = simpCn,
            mandarinEquivHk = mandarinEquivHk ?: tradHk.takeIf { mandarinOnly },
            mandarinEquivSc = mandarinEquivSc ?: simpCn.takeIf { mandarinOnly },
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
    }

    fun resolveDisplayText(script: ScriptProfile): String = when (script) {
        ScriptProfile.HK_TRAD -> tradHk
        ScriptProfile.TW_TRAD -> tradTw
        ScriptProfile.CN_SIMP -> simpCn
    }
}

/**
 * One reading shown in a dictionary search row.
 * [isLiteralReading] is true only when the text is a character-by-character Mandarin reading
 * kept as a labelled fallback; it must never be presented as a Mandarin equivalent.
 */
@Immutable
data class DisplayReading(
    val text: String,
    val isLiteralReading: Boolean = false
)

/**
 * Android-free policy for which readings a Search row may show.
 *
 * - Cantonese Jyutping is shown whenever present.
 * - Mandarin Pinyin (`pinyinMark`) is shown unflagged only for Pan-Chinese rows (shared or
 *   Mandarin-only) and for Cantonese rows whose `mandarinEquivHk` / `mandarinEquivSc` is
 *   non-blank, i.e. when a real Mandarin equivalent exists.
 * - Cantonese-only rows without an equivalent have only a literal character-by-character
 *   pinyin column; that misleading reading is omitted (or, if the row has no Jyutping either,
 *   returned with `isLiteralReading = true` so the UI can label it explicitly).
 */
fun displayReadings(entry: DictSearchEntry): List<DisplayReading> {
    val readings = ArrayList<DisplayReading>(2)
    val jyutping = entry.jyutping.trim()
    val pinyin = entry.pinyinMark.trim()
    val hasMandarinEquiv = !entry.mandarinEquivHk.isNullOrBlank() || !entry.mandarinEquivSc.isNullOrBlank()
    val isPanChinese = entry.regionTag == "Pan-Chinese"
    if (jyutping.isNotEmpty()) {
        readings.add(DisplayReading(text = jyutping))
    }
    if (pinyin.isNotEmpty()) {
        when {
            isPanChinese || hasMandarinEquiv -> readings.add(DisplayReading(text = pinyin))
            jyutping.isEmpty() -> readings.add(DisplayReading(text = pinyin, isLiteralReading = true))
            // Cantonese-only row without a Mandarin equivalent: omit the misleading pinyin.
        }
    }
    return readings
}

/**
 * Pure, Android-free dictionary query normalization and classification.
 *
 * Romanization input is decomposed with NFD, stripped of combining marks, lowercased,
 * stripped of tone digits/markers, split into whole syllables, and matched against the
 * stored `jyutping_plain` / `pinyin_plain` columns. English input keeps the FTS prefix
 * query over the English column; Hanzi keeps the unigram/bigram FTS query.
 */
object DictionarySearchQuery {
    sealed interface Plan {
        data class Hanzi(val ftsQuery: String, val hanzi: String) : Plan
        data class Romanization(
            val tokens: List<String>,
            val phrase: String,
            val compact: String,
            val exactKey: String
        ) : Plan
        data class English(val ftsQuery: String, val words: List<String>) : Plan
        data object None : Plan
    }

    private val COMBINING_MARKS = Regex("\\p{M}+")
    private val NON_ALNUM = Regex("[^a-z0-9]+")
    private val DIGITS = Regex("[0-9]+")
    private val WHITESPACE = Regex("\\s+")
    private val ENGLISH_CLEAN = Regex("[^a-z0-9\\s]")
    private const val MAX_SYLLABLE_LENGTH = 6

    private val PINYIN_SYLLABLES: Set<String> = """
        a ai an ang ao ba bai ban bang bao bei ben beng bi bian biao bie bin bing bo bu
        ca cai can cang cao ce cei cen ceng cha chai chan chang chao che chen cheng chi chong chou chu chua chuai chuan chuang chui chun chuo ci cong cou cu cuan cui cun cuo
        da dai dan dang dao de dei den deng di dia dian diao die ding diu dong dou du duan dui dun duo
        e ei en eng er fa fan fang fei fen feng fo fou fu
        ga gai gan gang gao ge gei gen geng gong gou gu gua guai guan guang gui gun guo
        ha hai han hang hao he hei hen heng hong hou hu hua huai huan huang hui hun huo
        ji jia jian jiang jiao jie jin jing jiong jiu ju juan jue jun
        ka kai kan kang kao ke ken keng kong kou ku kua kuai kuan kuang kui kun kuo
        la lai lan lang lao le lei leng li lia lian liang liao lie lin ling liu lo long lou lu luan lue lun luo
        ma mai man mang mao me mei men meng mi mian miao mie min ming miu mo mou mu
        na nai nan nang nao ne nei nen neng ni nian niang niao nie nin ning niu nong nou nu nuan nue nuo
        o ou pa pai pan pang pao pei pen peng pi pian piao pie pin ping po pou pu
        qi qia qian qiang qiao qie qin qing qiong qiu qu quan que qun
        ran rang rao re ren reng ri rong rou ru rua ruan rui run ruo
        sa sai san sang sao se sen seng sha shai shan shang shao she shei shen sheng shi shou shu shua shuai shuan shuang shui shun shuo si song sou su suan sui sun suo
        ta tai tan tang tao te teng ti tian tiao tie ting tong tou tu tuan tui tun tuo
        wa wai wan wang wei wen weng wo wu
        xi xia xian xiang xiao xie xin xing xiong xiu xu xuan xue xun
        ya yan yang yao ye yi yin ying yo yong you yu yuan yue yun
        za zai zan zang zao ze zei zen zeng zha zhai zhan zhang zhao zhe zhei zhen zheng zhi zhong zhou zhu zhua zhuai zhuan zhuang zhui zhun zhuo zi zong zou zu zuan zui zun zuo
        m ng hm hng
    """.trimIndent().split(WHITESPACE).toSet()

    private val JYUTPING_SYLLABLES: Set<String> = """
        aa aai aak aan aang aap aat aau ai ak am an ang ap au baa baai baak
        baan baang baat baau bai bak bam ban bang bat be bei bek ben beng bet bi bik
        bin bing bit biu bo bok bong bou bui buk bun bung but caa caai caak caam caan
        caang caap caat caau cai cak cam can cang cap cat cau ce cek ceng ceoi ceon ceot
        ci cik cim cin cing cip cit ciu co coek coeng coi cok cong cou cuk cung cyu
        cyun cyut daa daai daak daam daan daap daat dai dak dam dan dang dap dat dau de
        dei dek deng deoi deon di dik dim din ding dip dit diu do doe doek doeng doi
        dok dong dou du duk dung dyun dyut e ei em en faa faai faan faat fai fan
        fang fat fau fe fei fi fik fing fit fiu fo fok fong fu fui fuk fun fung
        fut gaa gaai gaak gaam gaan gaang gaap gaat gaau gai gam gan gang gap gat gau ge
        gei gek geng geoi gep gi gik gim gin ging gip git giu go goe goek goeng goi
        gok gon gong got gou gu gui guk gun gung gwaa gwaai gwaak gwaan gwaang gwaat gwai gwak
        gwan gwang gwat gwe gwik gwing gwo gwok gwong gyun gyut haa haai haak haam haan haang haap
        haau hai hak ham han hang hap hat hau he hei hek heng heoi him hin hing hip
        hit hiu hng ho hoe hoeng hoi hok hon hong hot hou huk hung hyun hyut ik jaa
        jaak jaang jaap jaau jai jam jan jap jat jau je jeng jeoi jeon ji jik jim jin
        jing jip jit jiu jo joek joeng jon juk jung jyu jyun jyut kaa kaai kaak kaan kaat
        kaau kai kam kan kang kap kat kau ke kei kek keng keoi ki kik kim kin king
        kip kit kiu koek koeng koi kok kong ku kui kuk kung kut kwaa kwaak kwaang kwai kwan
        kwik kwok kwong kyun kyut laa laai laak laam laan laang laap laat laau lai lak lam lan
        lang lap lat lau le lei lek leng leoi leon leot li lik lim lin ling lip lit
        liu lo loe loek loeng loi lok long lou luk lung lyun lyut m maa maai maak maan
        maang maat maau mai mak man mang mat mau me mei meng mi mik min ming mit miu
        mo mok mong mou mui muk mun mung mut naa naai naam naan naap naat naau nai nam
        nan nang nap nat nau ne nei neoi neot ng ngaa ngaai ngaak ngaam ngaan ngaang ngaap ngaat
        ngaau ngai ngam ngan ngap ngat ngau nget ngit ngo ngoi ngok ngon ngong ngou nguk ngung ni
        nik nim nin ning nip nit niu no noeng noi nok nong nou nuk nung nyun o oi
        ok on ong ou p paa paai paak paan paang paat paau pai pan pang pat pau pe
        pei pek peng pet pi pik pin ping pit piu po pok pong pot pou pui puk pun
        pung put saa saai saak saam saan saang saap saat saau sai sak sam san sang sap sat
        sau se sei sek seng seo seoi seon seot set si sik sim sin sing sip sit siu
        so soe soek soeng soi sok song sou suk sung syu syun syut taa taai taam taan taap
        taat tai tam tan tang tau tei tek teng teoi teon tet ti tik tim tin ting tip
        tit tiu to toi tok tong tou tuk tung tyun tyut uk ung wa waa waai waak waan
        waang waat wai wan wang wat we wen wet wik wing wo wok wong wu wui wun wut
        yat ye yuk yut zaa zaai zaak zaam zaan zaang zaap zaat zaau zai zak zam zan zang
        zap zat zau ze zek zeng zeoi zeon zeot zeu zi zik zim zin zing zip zit ziu
        zo zoe zoek zoeng zoi zok zong zou zuk zung zyu zyun zyut
    """.trimIndent().split(WHITESPACE).toSet()

    private val ALL_SYLLABLES: Set<String> = PINYIN_SYLLABLES + JYUTPING_SYLLABLES

    fun plan(raw: String): Plan {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return Plan.None
        val han = extractHan(trimmed)
        if (han.isNotEmpty()) {
            val fts = buildHanziFtsQuery(han)
            return if (fts != null) Plan.Hanzi(fts, han) else Plan.None
        }
        val roman = romanizationPlan(trimmed)
        if (roman != null) return roman
        val words = englishWords(trimmed)
        if (words.isEmpty()) return Plan.None
        return Plan.English(words.joinToString(" AND ") { "\"$it\"*" }, words)
    }

    fun buildEnglishFtsQuery(raw: String): String? {
        val words = englishWords(raw)
        if (words.isEmpty()) return null
        return words.joinToString(" AND ") { "\"$it\"*" }
    }

    fun exactReadingKey(raw: String): String =
        Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)
            .lowercase(Locale.ROOT)
            .replace(WHITESPACE, " ")

    fun plainReading(text: String): String {
        val prepared = stripMarks(text).lowercase(Locale.ROOT)
            .replace("u:", "u")
            .replace("v", "u")
        return prepared.split(NON_ALNUM)
            .map { it.replace(DIGITS, "") }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
    }

    private fun romanizationPlan(raw: String): Plan.Romanization? {
        val prepared = stripMarks(raw).lowercase(Locale.ROOT)
            .replace("u:", "u")
            .replace("v", "u")
        val chunks = prepared.split(NON_ALNUM)
            .map { it.replace(DIGITS, "") }
            .filter { it.isNotEmpty() }
        if (chunks.isEmpty()) return null
        val tokens = ArrayList<String>()
        for (chunk in chunks) {
            val segmented = segmentSyllables(chunk) ?: return null
            tokens.addAll(segmented)
        }
        if (tokens.isEmpty()) return null
        return Plan.Romanization(
            tokens = tokens,
            phrase = tokens.joinToString(" "),
            compact = tokens.joinToString(""),
            exactKey = exactReadingKey(raw)
        )
    }

    private fun segmentSyllables(chunk: String): List<String>? {
        if (chunk in ALL_SYLLABLES) return listOf(chunk)
        // Only split concatenated multi-syllable input (e.g. "qùbīng", "ni3hao3");
        // short English words like "tea" must not be silently split into "te"+"a".
        if (chunk.length < 4) return null
        val best = arrayOfNulls<List<String>>(chunk.length + 1)
        best[0] = emptyList()
        for (i in chunk.indices) {
            val prefix = best[i] ?: continue
            for (len in 1..MAX_SYLLABLE_LENGTH) {
                val end = i + len
                if (end > chunk.length) break
                val piece = chunk.substring(i, end)
                if (piece in ALL_SYLLABLES && best[end] == null) {
                    best[end] = prefix + piece
                }
            }
        }
        return best[chunk.length]
    }

    private fun englishWords(raw: String): List<String> {
        val cleaned = stripMarks(raw).lowercase(Locale.ROOT)
            .replace(ENGLISH_CLEAN, " ")
            .trim()
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split(WHITESPACE).filter { it.isNotEmpty() }
    }

    private fun stripMarks(raw: String): String =
        Normalizer.normalize(raw, Normalizer.Form.NFD).replace(COMBINING_MARKS, "")

    private fun extractHan(raw: String): String = buildString {
        raw.codePoints().forEach { cp ->
            if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN) {
                appendCodePoint(cp)
            }
        }
    }

    private fun buildHanziFtsQuery(han: String): String? {
        if (han.isEmpty()) return null
        val tokens = if (han.length == 1) {
            listOf("\"$han\"")
        } else {
            (0 until han.length - 1).map { i -> "\"${han.substring(i, i + 2)}\"" }
        }
        return tokens.joinToString(" AND ")
    }
}

/**
 * Editorial entries referenced by app content (Line 2 review cards / café phrases) but
 * absent from the bundled CC-CEDICT + CC-Canto database build. Kept as read-only,
 * searchable supplements so card readings like `zau2 laat6` resolve instead of failing.
 */
internal val CURATED_SUPPLEMENTS: List<DictSearchEntry> = listOf(
    DictSearchEntry(
        entryUid = "yue_zau2laat6",
        tradHk = "走辣",
        tradTw = "走辣",
        simpCn = "走辣",
        jyutping = "zau2 laat6",
        pinyinMark = "bú yào là",
        english = "no chili; hold the spice (food order)",
        pos = "Café phrase",
        regionTag = "HK",
        registerTag = "Colloquial",
        mandarinEquivHk = "不要辣",
        mandarinEquivSc = "不要辣",
        bridgeShift = "Cantonese 走辣 ↔ Mandarin 不要辣",
        editorialNote = "走 = hold/leave out in HK food orders (走冰, 走甜, 走辣)."
    ),
    DictSearchEntry(
        entryUid = "yue_zau2tim4",
        tradHk = "走甜",
        tradTw = "走甜",
        simpCn = "走甜",
        jyutping = "zau2 tim4",
        pinyinMark = "wú táng",
        english = "no sugar; unsweetened (drink order)",
        pos = "Café phrase",
        regionTag = "HK",
        registerTag = "Colloquial",
        mandarinEquivHk = "無糖",
        mandarinEquivSc = "无糖",
        bridgeShift = "Cantonese 走甜 ↔ Mandarin 无糖 / 去糖",
        editorialNote = "走 = hold/leave out in HK food orders (走冰, 走辣, 走甜)."
    )
)

/**
 * Pure, Android-free curation helpers shared by [DictionaryRepository] and the JVM
 * ranking test. Curated supplements are merged ahead of database hits, and then
 * deduplicated by (display text, Jyutping) preferring the row with a Mandarin equivalent.
 */
internal fun dedupeEntries(entries: List<DictSearchEntry>, limit: Int): List<DictSearchEntry> {
    val byKey = LinkedHashMap<String, DictSearchEntry>()
    for (entry in entries) {
        val key = if (entry.jyutping.isNotBlank()) "${entry.tradHk}\u0000${entry.jyutping}" else entry.entryUid
        val existing = byKey[key]
        if (existing == null || (!existing.hasMandarinEquiv() && entry.hasMandarinEquiv())) {
            byKey[key] = entry
        }
    }
    return byKey.values.take(limit)
}

internal fun DictSearchEntry.hasMandarinEquiv(): Boolean =
    !mandarinEquivHk.isNullOrBlank() || !mandarinEquivSc.isNullOrBlank()

internal fun curatedMatches(
    plan: DictionarySearchQuery.Plan,
    filter: DictFilter,
    supplements: List<DictSearchEntry> = CURATED_SUPPLEMENTS
): List<DictSearchEntry> {
    if (filter == DictFilter.MANDO || filter == DictFilter.SAVED) return emptyList()
    return supplements.filter { entry ->
        val filterOk = when (filter) {
            DictFilter.ALL, DictFilter.HK -> true
            DictFilter.BRIDGE -> !entry.bridgeShift.isNullOrBlank()
            else -> false
        }
        filterOk && when (plan) {
            is DictionarySearchQuery.Plan.Hanzi ->
                entry.tradHk.contains(plan.hanzi) ||
                    entry.simpCn.contains(plan.hanzi) ||
                    plan.hanzi.contains(entry.tradHk)
            is DictionarySearchQuery.Plan.Romanization -> matchesCuratedReading(entry, plan)
            is DictionarySearchQuery.Plan.English -> matchesCuratedEnglish(entry, plan)
            DictionarySearchQuery.Plan.None -> false
        }
    }
}

private fun matchesCuratedReading(
    entry: DictSearchEntry,
    plan: DictionarySearchQuery.Plan.Romanization
): Boolean {
    val readings = listOf(
        DictionarySearchQuery.plainReading(entry.jyutping),
        DictionarySearchQuery.plainReading(entry.pinyinMark)
    ).filter { it.isNotEmpty() }
    return readings.any { reading ->
        reading == plan.phrase ||
            reading.replace(" ", "") == plan.compact ||
            " $reading ".contains(" ${plan.phrase} ")
    }
}

private fun matchesCuratedEnglish(
    entry: DictSearchEntry,
    plan: DictionarySearchQuery.Plan.English
): Boolean {
    val tokens = entry.english.lowercase(Locale.ROOT)
        .split(Regex("[^a-z0-9]+"))
        .filter { it.isNotEmpty() }
    return plan.words.all { word -> tokens.any { it.startsWith(word) } }
}

/**
 * Pure, Android-free SQL text and bind-order helpers shared by [DictionaryRepository]
 * and the JVM SQL ranking test (`DictionaryRankingTest`).
 *
 * The test executes these exact statements through JDBC against a temporary read-only
 * copy of `assets/databases/dictionary.db`, so ranking/ordering changes in the repository
 * are exercised against the real FTS5 index and common-ness flags.
 */
internal object DictionarySearchSql {
    private const val ENTRY_COLUMNS_E = "e.entry_uid, e.trad_hk, e.trad_tw, e.simp_cn, e.jyutping, e.pinyin_mark,\n" +
        "                       e.english, e.pos, e.region_tag, e.register_tag,\n" +
        "                       e.mandarin_equiv_hk, e.mandarin_equiv_sc, e.bridge_shift, e.editorial_note"

    private const val ENTRY_COLUMNS = "entry_uid, trad_hk, trad_tw, simp_cn, jyutping, pinyin_mark,\n" +
        "                       english, pos, region_tag, register_tag,\n" +
        "                       mandarin_equiv_hk, mandarin_equiv_sc, bridge_shift, editorial_note"

    /**
     * [entryUidColumn] must be qualified (`e.entry_uid`) for the FTS join, where both
     * `entries` and `entries_fts` expose an `entry_uid` column.
     */
    fun filterClause(
        filter: DictFilter,
        prefix: String,
        entryUidColumn: String = "entry_uid"
    ): String = when (filter) {
        DictFilter.ALL, DictFilter.SAVED -> ""
        DictFilter.HK -> "${prefix}region_tag = 'HK'"
        DictFilter.MANDO -> "${prefix}(region_tag = 'Pan-Chinese' OR $entryUidColumn LIKE 'cmn_%')"
        DictFilter.BRIDGE -> "${prefix}length(bridge_shift) > 0"
    }

    fun browseSql(filterClause: String): String = """
        SELECT $ENTRY_COLUMNS
        FROM entries
        $filterClause
        ORDER BY is_common DESC, length(trad_hk) ASC, entry_uid ASC
        LIMIT ?
    """.trimIndent()

    fun ftsSql(filterClause: String): String = """
        SELECT $ENTRY_COLUMNS_E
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

    fun ftsArgs(ftsQuery: String, exactText: String, limit: Int): List<Any> =
        listOf(ftsQuery, exactText, exactText, limit)

    fun romanizationSql(filterClause: String): String = """
        SELECT $ENTRY_COLUMNS_E
        FROM entries e
        WHERE (
            e.jyutping_plain = ?
            OR e.pinyin_plain = ?
            OR replace(e.jyutping_plain, ' ', '') = ?
            OR replace(e.pinyin_plain, ' ', '') = ?
            OR instr(' ' || e.jyutping_plain || ' ', ?) > 0
            OR instr(' ' || e.pinyin_plain || ' ', ?) > 0
        )
        $filterClause
        ORDER BY
            CASE
                WHEN lower(e.jyutping) = ? OR lower(e.pinyin_mark) = ? THEN 0
                WHEN replace(lower(e.jyutping), ' ', '') = ? OR replace(lower(e.pinyin_mark), ' ', '') = ? THEN 0
                WHEN e.jyutping_plain = ? OR e.pinyin_plain = ? THEN 1
                WHEN replace(e.jyutping_plain, ' ', '') = ? OR replace(e.pinyin_plain, ' ', '') = ? THEN 2
                ELSE 3
            END,
            e.is_common DESC,
            length(e.trad_hk) ASC,
            e.entry_uid ASC
        LIMIT ?
    """.trimIndent()

    fun romanizationArgs(plan: DictionarySearchQuery.Plan.Romanization, limit: Int): List<Any> {
        val phrase = plan.phrase
        val compact = plan.compact
        val contains = " $phrase "
        val exactKey = plan.exactKey
        val exactCompact = exactKey.replace(" ", "")
        return listOf(
            phrase, phrase, compact, compact, contains, contains,
            exactKey, exactKey, exactCompact, exactCompact,
            phrase, phrase, compact, compact,
            limit
        )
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
            CURATED_SUPPLEMENTS.firstOrNull { it.entryUid == entryUid }?.let { return@synchronized it }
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
                val fetchLimit = (limit * 4).coerceAtLeast(limit + 16)
                if (cleaned.isEmpty()) {
                    dedupeEntries(queryBrowseLocked(conn, filter, fetchLimit), limit)
                } else {
                    val plan = DictionarySearchQuery.plan(cleaned)
                    if (plan is DictionarySearchQuery.Plan.None) return@synchronized emptyList()
                    val base = when (plan) {
                        is DictionarySearchQuery.Plan.Hanzi ->
                            queryFtsLocked(conn, plan.ftsQuery, cleaned, filter, fetchLimit)
                        is DictionarySearchQuery.Plan.English ->
                            queryFtsLocked(conn, plan.ftsQuery, cleaned, filter, fetchLimit)
                        is DictionarySearchQuery.Plan.Romanization -> {
                            val hits = queryRomanizationLocked(conn, plan, filter, fetchLimit)
                            if (hits.isNotEmpty()) {
                                hits
                            } else {
                                // Only fall back to English when a romanization-shaped query has zero reading hits.
                                val fallback = DictionarySearchQuery.buildEnglishFtsQuery(cleaned)
                                if (fallback != null) queryFtsLocked(conn, fallback, cleaned, filter, fetchLimit)
                                else emptyList()
                            }
                        }
                        DictionarySearchQuery.Plan.None -> emptyList()
                    }
                    dedupeEntries(curatedMatches(plan, filter) + base, limit)
                }
            }.getOrDefault(emptyList())
        }
    }

    private fun queryBrowseLocked(conn: SQLiteConnection, filter: DictFilter, limit: Int): List<DictSearchEntry> {
        val whereClause = filterSqlWhere(filter, prefix = "WHERE ")
        var stmt: SQLiteStatement? = null
        return try {
            stmt = conn.prepare(DictionarySearchSql.browseSql(whereClause))
            stmt.bindLong(1, limit.toLong())
            collectEntries(stmt)
        } finally {
            stmt?.close()
        }
    }

    private fun queryFtsLocked(
        conn: SQLiteConnection,
        ftsQuery: String,
        exactText: String,
        filter: DictFilter,
        limit: Int
    ): List<DictSearchEntry> {
        // entries_fts joins entries, both of which expose entry_uid: qualify it here.
        val filterClause = DictionarySearchSql.filterClause(filter, prefix = "AND ", entryUidColumn = "e.entry_uid")
        var stmt: SQLiteStatement? = null
        return try {
            stmt = conn.prepare(DictionarySearchSql.ftsSql(filterClause))
            bindArgs(stmt, DictionarySearchSql.ftsArgs(ftsQuery, exactText, limit))
            collectEntries(stmt)
        } finally {
            stmt?.close()
        }
    }

    private fun queryRomanizationLocked(
        conn: SQLiteConnection,
        plan: DictionarySearchQuery.Plan.Romanization,
        filter: DictFilter,
        limit: Int
    ): List<DictSearchEntry> {
        val filterClause = filterSqlWhere(filter, prefix = "AND ")
        var stmt: SQLiteStatement? = null
        return try {
            stmt = conn.prepare(DictionarySearchSql.romanizationSql(filterClause))
            bindArgs(stmt, DictionarySearchSql.romanizationArgs(plan, limit))
            collectEntries(stmt)
        } finally {
            stmt?.close()
        }
    }

    private fun bindArgs(stmt: SQLiteStatement, args: List<Any>) {
        args.forEachIndexed { index, arg ->
            when (arg) {
                is String -> stmt.bindText(index + 1, arg)
                is Int -> stmt.bindLong(index + 1, arg.toLong())
                else -> error("Unsupported bind argument type: ${arg::class}")
            }
        }
    }

    private fun filterSqlWhere(filter: DictFilter, prefix: String): String =
        DictionarySearchSql.filterClause(filter, prefix)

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
