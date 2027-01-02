package app.jadepass.data

import java.text.Normalizer

/**
 * Pure-JVM per-syllable parser for Lines 2–5 (`simpleLine` replacement).
 *
 * Design rules (kept deterministic and unit-tested):
 * - Each Hanzi character maps 1:1 to one `RubySyllable` with the same Traditional
 *   (`hanziHk` / `hanziTw`) and Simplified (`hanziSc`) character.
 * - Cantonese Jyutping: 1=HIGH, 2=RISE, 3=MID, 4=LOW, 5=RISE, 6=LOW; checked finals
 *   ending in -p/-t/-k set `isCheckedTone = true` (Line 1 convention). A changed-tone
 *   token `cin4*2` splits into citation `cin4` + surface `cin2` with tone RISE.
 * - Mandarin Pinyin: 1=HIGH, 2=RISE, 3=LOW, 4=FALL, unmarked=NEUTRAL. Surface sandhi
 *   readings (e.g. `búyào`, `yídìng`) are trusted as written. Multi-syllable Pinyin
 *   tokens are segmented with the same syllable inventory as `DictionarySearchQuery`,
 *   including apostrophe splits (`pǔ'ěr`, `shí'èr`) and erhua `r` suffixes
 *   (`diǎnr` -> `diǎn` + `r`, where `r` is the NEUTRAL reading of 兒/儿).
 * - Latin runs (`Like`, `yyds`) are single literal syllables with tone NEUTRAL and the
 *   reading token as both citation and surface reading. Each digit (`666`) maps to one
 *   syllable when the reading supplies one syllable per digit (`liù liù liù`); the
 *   digit keeps its visible glyph and gets that syllable's tone.
 * - Spaces and opening/closing quotes are attached to the adjacent syllable glyph so
 *   concatenated rendering equals the original textHk/textSc char-for-char. Sentence
 *   punctuation (`，。！？、；：,.!?;:`) becomes the preceding `WordGroup`'s
 *   `trailingPunctuation` (still hidden from TalkBack by `RubySentenceFlow`).
 * - Grouping is deterministic: one `WordGroup` per punctuation-delimited clause, with
 *   `entryUid = null` (non-interactive, matching the old `simpleLine` contract; Lines 2–5
 *   have no Line-1 dictionary entries). `isMasteredDemo` is always false because there
 *   is no real FSRS-to-syllable mastery binding for Lines 2–5.
 * - Any unparseable/missing reading falls back to the previous single-MID group so
 *   visible text is never lost; callers/tests can inspect `ParseResult.usedFallback`.
 */
object ToneLineParser {

    /** Same Pinyin inventory as DictionarySearchQuery (kept in sync verbatim). */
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
    """.trimIndent().split(Regex("\\s+")).toSet()

    private val CANTONESE_SYLLABLE = Regex("^([A-Za-z]+)([1-6])(\\*2)?$")
    private val SENTENCE_PUNCTUATION = "，。！？、；：,.!?;:".toSet()
    private val OPEN_QUOTES = "“‘（《「『【〈(".toSet()
    private val CLOSE_QUOTES = "”’）》」』】〉)".toSet()

    data class ParseResult(
        val groups: List<WordGroup>,
        val syllableCount: Int,
        val tokenCount: Int,
        val usedFallback: Boolean,
        val issues: List<String>
    )

    private enum class TokenKind { HANZI, LATIN, DIGIT, LITERAL }

    private data class TextToken(
        val kind: TokenKind,
        var hk: String,
        var sc: String,
        val core: String
    )

    private data class TextClause(
        val tokens: MutableList<TextToken>,
        var punctuation: String
    )

    private enum class SyllableKind { CANTONESE, MANDARIN, LATIN }

    private data class ParsedSyllable(
        val kind: SyllableKind,
        val citation: String,
        val surface: String,
        val tone: AcousticTone,
        val checked: Boolean
    )

    fun parseGroups(
        textHk: String,
        textSc: String,
        reading: String,
        isMando: Boolean
    ): List<WordGroup> = parse(textHk, textSc, reading, isMando).groups

    fun parse(
        textHk: String,
        textSc: String,
        reading: String,
        isMando: Boolean
    ): ParseResult {
        if (textHk.isEmpty() && textSc.isEmpty()) {
            return ParseResult(emptyList(), 0, 0, usedFallback = false, issues = emptyList())
        }
        if (textHk.length != textSc.length) {
            return fallback(textHk, textSc, reading, "textHk/textSc length mismatch")
        }
        if (reading.isBlank()) {
            return fallback(textHk, textSc, reading, "blank reading")
        }

        val clauses = tokenizeText(textHk, textSc)
            ?: return fallback(textHk, textSc, reading, "text tokenization failed")
        val flatTokens = clauses.flatMap { it.tokens }
        if (flatTokens.isEmpty()) {
            return fallback(textHk, textSc, reading, "no text tokens")
        }

        val rawTokens = readingTokens(reading)
        if (rawTokens.isEmpty()) {
            return fallback(textHk, textSc, reading, "no reading tokens")
        }

        val parsed = ArrayList<ParsedSyllable>(flatTokens.size)
        var cursor = 0
        for (raw in rawTokens) {
            val expected = flatTokens.getOrNull(cursor)
            if (expected != null &&
                expected.kind == TokenKind.LATIN &&
                raw.equals(expected.core, ignoreCase = true)
            ) {
                parsed.add(ParsedSyllable(SyllableKind.LATIN, raw, raw, AcousticTone.NEUTRAL, checked = false))
                cursor++
                continue
            }

            if (isMando) {
                val digit = trailingToneDigit(raw)
                val letters = if (digit != null) raw.dropLast(1) else raw
                val segments = segmentPinyin(letters)
                if (segments == null) {
                    if (isAsciiLetters(raw)) {
                        parsed.add(ParsedSyllable(SyllableKind.LATIN, raw, raw, AcousticTone.NEUTRAL, checked = false))
                        cursor++
                        continue
                    }
                    return fallback(textHk, textSc, reading, "unsupported Pinyin token '$raw'")
                }
                val numericTone = if (segments.size == 1) digit else null
                for (segment in segments) {
                    val tone = mandarinTone(segment, numericTone)
                    parsed.add(ParsedSyllable(SyllableKind.MANDARIN, segment, segment, tone, checked = false))
                }
                cursor += segments.size
                continue
            }

            val cantonese = CANTONESE_SYLLABLE.matchEntire(raw)
            if (cantonese != null) {
                val letters = cantonese.groupValues[1]
                val baseTone = cantonese.groupValues[2].toInt()
                val changed = cantonese.groupValues[3].isNotEmpty()
                val citation = "$letters$baseTone"
                val surface = if (changed) "${letters}2" else citation
                val tone = if (changed) AcousticTone.RISE else cantoneseTone(baseTone)
                val checked = (letters.lastOrNull()?.lowercaseChar() ?: ' ') in setOf('p', 't', 'k')
                parsed.add(ParsedSyllable(SyllableKind.CANTONESE, citation, surface, tone, checked))
                cursor++
                continue
            }
            if (isAsciiLetters(raw)) {
                parsed.add(ParsedSyllable(SyllableKind.LATIN, raw, raw, AcousticTone.NEUTRAL, checked = false))
                cursor++
                continue
            }
            return fallback(textHk, textSc, reading, "unsupported Jyutping token '$raw'")
        }

        if (parsed.size != flatTokens.size) {
            return fallback(
                textHk,
                textSc,
                reading,
                "syllable count mismatch: parsed=${parsed.size} tokens=${flatTokens.size}"
            )
        }
        for (i in flatTokens.indices) {
            val token = flatTokens[i]
            val syllable = parsed[i]
            val compatible = when (token.kind) {
                TokenKind.HANZI -> syllable.kind != SyllableKind.LATIN
                TokenKind.DIGIT -> syllable.kind != SyllableKind.LATIN
                TokenKind.LATIN -> syllable.kind == SyllableKind.LATIN
                TokenKind.LITERAL -> false
            }
            if (!compatible) {
                return fallback(
                    textHk,
                    textSc,
                    reading,
                    "token/syllable mismatch at index $i (${token.kind} vs ${syllable.kind})"
                )
            }
        }

        var index = 0
        val groups = clauses.map { clause ->
            val syllables = clause.tokens.map { token ->
                val record = parsed[index++]
                RubySyllable(
                    hanziHk = token.hk,
                    hanziTw = token.hk,
                    hanziSc = token.sc,
                    citationReading = record.citation,
                    surfaceReading = record.surface,
                    tone = record.tone,
                    isMasteredDemo = false,
                    isCheckedTone = record.checked
                )
            }
            WordGroup(
                entryUid = null,
                syllables = syllables,
                trailingPunctuation = clause.punctuation.ifEmpty { null }
            )
        }
        return ParseResult(
            groups = groups,
            syllableCount = parsed.size,
            tokenCount = flatTokens.size,
            usedFallback = false,
            issues = emptyList()
        )
    }

    private fun fallback(textHk: String, textSc: String, reading: String, issue: String): ParseResult {
        val syllable = RubySyllable(
            hanziHk = textHk,
            hanziTw = textHk,
            hanziSc = textSc,
            citationReading = reading,
            surfaceReading = reading,
            tone = AcousticTone.MID,
            isMasteredDemo = false,
            isCheckedTone = false
        )
        return ParseResult(
            groups = listOf(WordGroup(entryUid = null, syllables = listOf(syllable))),
            syllableCount = 1,
            tokenCount = 0,
            usedFallback = true,
            issues = listOf(issue)
        )
    }

    private fun tokenizeText(textHk: String, textSc: String): List<TextClause>? {
        if (textHk.length != textSc.length) return null
        val clauses = mutableListOf<TextClause>()
        var current = mutableListOf<TextToken>()
        val pendingHk = StringBuilder()
        val pendingSc = StringBuilder()

        fun flushPunctuation(ch: Char) {
            if (current.isNotEmpty()) {
                clauses.add(TextClause(current, ch.toString()))
                current = mutableListOf()
            } else if (clauses.isNotEmpty()) {
                clauses.last().punctuation += ch
            } else {
                pendingHk.append(ch)
                pendingSc.append(ch)
            }
        }

        var i = 0
        while (i < textHk.length) {
            val h = textHk[i]
            val s = textSc[i]
            when {
                h in SENTENCE_PUNCTUATION -> {
                    flushPunctuation(h)
                    i++
                }
                h in OPEN_QUOTES -> {
                    pendingHk.append(h)
                    pendingSc.append(s)
                    i++
                }
                h in CLOSE_QUOTES -> {
                    if (current.isNotEmpty()) {
                        current.last().hk += h
                        current.last().sc += s
                    } else {
                        pendingHk.append(h)
                        pendingSc.append(s)
                    }
                    i++
                }
                h.isWhitespace() -> {
                    pendingHk.append(h)
                    pendingSc.append(s)
                    i++
                }
                isHanzi(h) -> {
                    current.add(
                        TextToken(
                            kind = TokenKind.HANZI,
                            hk = pendingHk.toString() + h,
                            sc = pendingSc.toString() + s,
                            core = h.toString()
                        )
                    )
                    pendingHk.clear()
                    pendingSc.clear()
                    i++
                }
                isAsciiLetter(h) -> {
                    var end = i + 1
                    while (end < textHk.length && isAsciiLetter(textHk[end])) end++
                    val runHk = textHk.substring(i, end)
                    val runSc = textSc.substring(i, end)
                    current.add(
                        TextToken(
                            kind = TokenKind.LATIN,
                            hk = pendingHk.toString() + runHk,
                            sc = pendingSc.toString() + runSc,
                            core = runHk
                        )
                    )
                    pendingHk.clear()
                    pendingSc.clear()
                    i = end
                }
                isAsciiDigit(h) -> {
                    current.add(
                        TextToken(
                            kind = TokenKind.DIGIT,
                            hk = pendingHk.toString() + h,
                            sc = pendingSc.toString() + s,
                            core = h.toString()
                        )
                    )
                    pendingHk.clear()
                    pendingSc.clear()
                    i++
                }
                else -> {
                    pendingHk.append(h)
                    pendingSc.append(s)
                    i++
                }
            }
        }
        if (pendingHk.isNotEmpty()) {
            if (current.isNotEmpty()) {
                current.last().hk += pendingHk
                current.last().sc += pendingSc
            } else if (clauses.isNotEmpty()) {
                clauses.last().punctuation += pendingHk.toString()
            } else {
                current.add(
                    TextToken(
                        kind = TokenKind.LITERAL,
                        hk = pendingHk.toString(),
                        sc = pendingSc.toString(),
                        core = pendingHk.toString()
                    )
                )
            }
        }
        if (current.isNotEmpty()) {
            clauses.add(TextClause(current, ""))
        }
        return clauses
    }

    private fun readingTokens(reading: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        fun flush() {
            if (current.isNotEmpty()) {
                tokens.add(current.toString())
                current.clear()
            }
        }
        for (ch in reading) {
            val allowed = ch.isLetterOrDigit() ||
                ch == '*' ||
                ch in '\u0300'..'\u036F'
            if (allowed) current.append(ch) else flush()
        }
        flush()
        return tokens
    }

    private fun isHanzi(ch: Char): Boolean =
        ch in '\u3400'..'\u4DBF' || ch in '\u4E00'..'\u9FFF' || ch in '\uF900'..'\uFAFF'

    private fun isAsciiLetter(ch: Char): Boolean = ch in 'A'..'Z' || ch in 'a'..'z'

    private fun isAsciiLetters(text: String): Boolean = text.isNotEmpty() && text.all { isAsciiLetter(it) }

    private fun isAsciiDigit(ch: Char): Boolean = ch in '0'..'9'

    private fun cantoneseTone(tone: Int): AcousticTone = when (tone) {
        1 -> AcousticTone.HIGH
        2 -> AcousticTone.RISE
        3 -> AcousticTone.MID
        4 -> AcousticTone.LOW
        5 -> AcousticTone.RISE
        6 -> AcousticTone.LOW
        else -> AcousticTone.MID
    }

    private fun trailingToneDigit(token: String): Int? {
        if (token.length < 2) return null
        val last = token.last()
        if (last !in '0'..'5') return null
        return last - '0'
    }

    private fun mandarinTone(syllable: String, numericTone: Int?): AcousticTone {
        for (ch in syllable) {
            val mark = toneMarkOfChar(ch)
            when (mark) {
                1 -> return AcousticTone.HIGH
                2 -> return AcousticTone.RISE
                3 -> return AcousticTone.LOW
                4 -> return AcousticTone.FALL
            }
        }
        return when (numericTone) {
            1 -> AcousticTone.HIGH
            2 -> AcousticTone.RISE
            3 -> AcousticTone.LOW
            4 -> AcousticTone.FALL
            else -> AcousticTone.NEUTRAL
        }
    }

    private fun toneMarkOfChar(ch: Char): Int {
        if (ch.code < 0x80) return 0
        val nfd = Normalizer.normalize(ch.toString(), Normalizer.Form.NFD)
        for (i in 1 until nfd.length) {
            when (nfd[i]) {
                '\u0304' -> return 1 // macron (tone 1)
                '\u0301' -> return 2 // acute (tone 2)
                '\u030C' -> return 3 // caron (tone 3)
                '\u0300' -> return 4 // grave (tone 4)
            }
        }
        return 0
    }

    private fun baseLetterOf(ch: Char): Char? {
        if (ch.code < 0x80) {
            val lower = ch.lowercaseChar()
            return if (lower in 'a'..'z') lower else null
        }
        val nfd = Normalizer.normalize(ch.toString(), Normalizer.Form.NFD)
        if (nfd.isEmpty()) return null
        val lower = nfd[0].lowercaseChar()
        return if (lower in 'a'..'z') lower else null
    }

    /**
     * Segments one Pinyin word into syllables using DP with the tone-mark constraint
     * (at most one tone-marked vowel per syllable) and an optional final erhua `r`.
     */
    private fun segmentPinyin(letters: String): List<String>? {
        val n = letters.length
        if (n == 0) return null
        val base = CharArray(n)
        val toned = BooleanArray(n)
        for (i in 0 until n) {
            val ch = letters[i]
            val b = baseLetterOf(ch) ?: return null
            base[i] = b
            toned[i] = toneMarkOfChar(ch) != 0
        }
        val memo = arrayOfNulls<List<String>>(n + 1)
        val done = BooleanArray(n + 1)
        fun solve(pos: Int): List<String>? {
            if (pos == n) return emptyList()
            if (done[pos]) return memo[pos]
            done[pos] = true
            var best: List<String>? = null
            val maxLen = minOf(6, n - pos)
            for (len in maxLen downTo 1) {
                val candidate = String(base, pos, len)
                if (candidate == "r") continue
                if (candidate in PINYIN_SYLLABLES) {
                    var marks = 0
                    for (k in pos until pos + len) if (toned[k]) marks++
                    if (marks <= 1) {
                        val rest = solve(pos + len)
                        if (rest != null) {
                            best = listOf(letters.substring(pos, pos + len)) + rest
                            break
                        }
                    }
                }
            }
            if (best == null && base[pos] == 'r' && pos == n - 1) {
                val rest = solve(pos + 1)
                if (rest != null) best = listOf(letters.substring(pos, pos + 1)) + rest
            }
            memo[pos] = best
            return best
        }
        return solve(0)
    }
}
