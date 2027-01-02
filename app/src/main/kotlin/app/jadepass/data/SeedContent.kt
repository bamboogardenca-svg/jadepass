package app.jadepass.data

/**
 * Linguistics-audited Wave 1 seed content for JadePass (玉通):
 * - Complete Line 1 arc (Episodes 01–05): Cha Chaan Teng → Texting → Wrong Order (變調) → Temple St. (False Friends) → Splitting the Bill (唔該 vs 多謝)
 * - L0 Sound Lab drills (checked -p/-t/-k stops, changed tones 變調, Mandarin 3+3/一/不 sandhi, 懶音)
 * - 7 FSRS-6 review cards with immutable entry_uid keys
 * - 4 Shareable Bridge Cards
 */
object SeedContent {

    val words: Map<String, WordEntry> = mapOf(
        "yue_gam1maan5" to WordEntry(
            entryUid = "yue_gam1maan5", hk = "今晚", tw = "今晚", sc = "今晚",
            jyutping = "gam1 maan5", pinyin = "jīnwǎn", english = "tonight", pos = "Time noun",
            note = "Watch the bilabial -m coda in gam1 (lips close fully — not *gan1!). Shared cognate in Mandarin."
        ),
        "yue_dak1haan4" to WordEntry(
            entryUid = "yue_dak1haan4", hk = "得閒", tw = "得閒", sc = "得闲",
            mandarinEquivHk = "有空", mandarinEquivSc = "有空",
            jyutping = "dak1 haan4", pinyin = "yǒukòng", english = "free / have leisure time", pos = "Stative verb",
            note = "A-not-A question: 得唔得閒 (dak1 m4 dak1 haan4, lit. \"get-not-get leisure\"). 得 is a short high checked tone (-k).",
            bridgeShift = "Cantonese 得閒 (dak1 haan4) = “free / have time” ↔ Mandarin 有空 (yǒukòng) = “free / have time”"
        ),
        "yue_aa3" to WordEntry(
            entryUid = "yue_aa3", hk = "呀", tw = "呀", sc = "呀",
            mandarinEquivHk = "啊", mandarinEquivSc = "啊",
            jyutping = "aa3", pinyin = "a", english = "softens question / reply", pos = "Particle",
            note = "In A-not-A questions (得唔得閒呀), 呀 acts like Mandarin 啊 (a) — NOT 吗 (ma)."
        ),
        "yue_miu6gaai1" to WordEntry(
            entryUid = "yue_miu6gaai1", hk = "廟街", tw = "廟街", sc = "庙街",
            mandarinEquivHk = "廟街", mandarinEquivSc = "庙街",
            jyutping = "miu6 gaai1", pinyin = "Miàojiē", english = "Temple Street (Night Market)", pos = "Place",
            note = "Iconic Kowloon night market in Yau Ma Tei — famous for late-night dai pai dong food stalls."
        ),
        "yue_gin3" to WordEntry(
            entryUid = "yue_gin3", hk = "見", tw = "見", sc = "见",
            jyutping = "gin3", pinyin = "jiàn", english = "to meet / see", pos = "Verb",
            note = "一陣見 (jat1 zan6 gin3) = \"see you in a bit\" — the natural HK sign-off with friends!"
        ),
        "yue_zau2bing1" to WordEntry(
            entryUid = "yue_zau2bing1", hk = "走冰", tw = "去冰", sc = "去冰",
            mandarinEquivHk = "去冰", mandarinEquivSc = "去冰",
            jyutping = "zau2 bing1", pinyin = "qùbīng", english = "no ice", pos = "Café phrase",
            note = "In HK eateries, 走 (zau2) means \"leave out / hold\" (走甜 zau2 tim4 no sugar, 走青 zau2 ceng1 no scallions) — NOT \"walk\"!",
            bridgeShift = "Cantonese 走冰 (zau2 bing1) = “no ice” ↔ Mandarin 去冰 (qùbīng) = “no ice” / 少冰 (shǎo bīng) ≈ “less ice”"
        ),
        "yue_siu1maai2" to WordEntry(
            entryUid = "yue_siu1maai2", hk = "燒賣", tw = "燒賣", sc = "烧卖",
            mandarinEquivHk = "燒賣", mandarinEquivSc = "烧卖",
            jyutping = "siu1 maai6*2", pinyin = "shāomài", english = "siu mai (pork/fish dumplings)", pos = "Street food",
            note = "Changed tone (變調)! 賣 is citation maai6 (low), shifting up to maai2 (high-rising) in everyday HK speech!"
        ),
        "yue_dip2" to WordEntry(
            entryUid = "yue_dip2", hk = "碟", tw = "碟", sc = "碟",
            mandarinEquivHk = "盤子", mandarinEquivSc = "盘子",
            jyutping = "dip6*2", pinyin = "dié", english = "plate / dish", pos = "Noun / CL",
            note = "Classic changed tone (變調): citation dip6 → colloquial dip2 (一碟燒賣 jat1 dip2 siu1 maai2).",
            bridgeShift = "Cantonese 一碟 (jat1 dip2) = “one plate” ≈ Mandarin 一笼 (yì lóng) = “one steamer basket”"
        ),
        "yue_peng4" to WordEntry(
            entryUid = "yue_peng4", hk = "平", tw = "平", sc = "平",
            mandarinEquivHk = "便宜", mandarinEquivSc = "便宜",
            jyutping = "peng4", pinyin = "piányi", english = "cheap / affordable", pos = "Adjective",
            note = "Reading split! 白讀 peng4 = \"cheap\"; 文讀 ping4 = \"flat / peaceful\" (平安 ping4 on1).",
            bridgeShift = "Cantonese 平 (peng4) = “cheap / affordable” ↔ Mandarin 便宜 (piányi) = “cheap / affordable”"
        ),
        "yue_sai3" to WordEntry(
            entryUid = "yue_sai3", hk = "細", tw = "細", sc = "细",
            mandarinEquivHk = "小", mandarinEquivSc = "小",
            jyutping = "sai3", pinyin = "xiǎo", english = "small", pos = "Adjective",
            note = "False friend! 細 means \"small\" in Cantonese (細份 small portion), vs. \"thin/fine\" in Mandarin.",
            bridgeShift = "Cantonese 細 (sai3) = “small” ↔ Mandarin 小 (xiǎo) = “small”"
        ),
        "yue_maai4daan1" to WordEntry(
            entryUid = "yue_maai4daan1", hk = "埋單", tw = "結帳", sc = "买单",
            mandarinEquivHk = "結帳 / 買單", mandarinEquivSc = "买单 / 结账",
            jyutping = "maai4 daan1", pinyin = "mǎidān", english = "check please / pay the bill", pos = "Verb phrase",
            note = "Written 埋單 in HK (埋 maai4 means \"bury\" in standard Chinese, colloquially \"close/settle\" in Cantonese); Mandarin writes 买单 or 结账 (TW: 結帳)."
        ),
        "yue_do1ze6" to WordEntry(
            entryUid = "yue_do1ze6", hk = "多謝", tw = "多謝", sc = "多谢",
            mandarinEquivHk = "謝謝", mandarinEquivSc = "谢谢",
            jyutping = "do1 ze6", pinyin = "xièxie", english = "thank you (gifts, money, big favors)", pos = "Social phrase",
            note = "Use 多謝 for gifts/treats/big favors; use 唔該 (m4 goi1) for everyday service & waiters.",
            bridgeShift = "Cantonese 多謝 (do1 ze6) = “thanks (gift / favor)” / 唔該 (m4 goi1) = “thanks (service)” ≈ Mandarin 谢谢 (xièxie) = “thanks”"
        ),
        "yue_wu4" to WordEntry(
            entryUid = "yue_wu4", hk = "湖", tw = "湖", sc = "湖",
            jyutping = "wu4", pinyin = "hú", english = "lake", pos = "Character · X-Ray",
            note = "Phono-semantic character showing sound series transfer across both languages.",
            xray = CharacterXRay(
                classification = "Phono-Semantic · 形聲字 (jing4 sing1 zi6)",
                leftComponent = "氵", leftRole = "Meaning: water (氵 seoi2 = water radical)",
                rightComponent = "胡", rightRole = "Sound: 胡 (wu4 / hú)",
                soundFamily = listOf("湖 lake (hú/wu4)", "糊 paste (hú/hù · wu4/wu2, e.g. 芝麻糊 zi1 maa4 wu4*2)", "蝴 butterfly (hú/wu4)", "葫 gourd (hú/wu4)"),
                deepNote = "Historical note: inside 胡 (wu4 / hú), the right side is ⺼ (flesh/meat radical — ox dewlap), NOT 月 (jyut6, moon)."
            )
        ),
        "yue_keoi5" to WordEntry(
            entryUid = "yue_keoi5", hk = "佢", tw = "佢", sc = "佢",
            mandarinEquivHk = "他 / 她 / 它", mandarinEquivSc = "他 / 她 / 它",
            jyutping = "keoi5", pinyin = "tā", english = "he / she / it (gender-neutral)", pos = "Pronoun",
            note = "Cantonese 佢 is gender-neutral (he / she / it) — unlike Mandarin 他 / 她 / 它. Spoken; formal writing uses 他 / 她.",
            bridgeShift = "Cantonese 佢 (keoi5) = “he / she / it” ≈ Mandarin 他 / 她 / 它 (tā) = “he / she / it”"
        ),
        "yue_mou5" to WordEntry(
            entryUid = "yue_mou5", hk = "冇", tw = "冇", sc = "冇",
            mandarinEquivHk = "沒有", mandarinEquivSc = "没有",
            jyutping = "mou5", pinyin = "méiyǒu", english = "not have / there is not", pos = "Verb",
            note = "Cantonese negator: 冇 (mou5) = “not have” (opposite of 有 jau5). Mandarin uses 沒有 (méiyǒu) / 没 (méi).",
            bridgeShift = "Cantonese 冇 (mou5) = “not have” ↔ Mandarin 沒有 (méiyǒu) = “not have”"
        ),
        "yue_tai2" to WordEntry(
            entryUid = "yue_tai2", hk = "睇", tw = "睇", sc = "睇",
            mandarinEquivHk = "看", mandarinEquivSc = "看",
            jyutping = "tai2", pinyin = "kàn", english = "to look / watch / read", pos = "Verb",
            note = "One Cantonese verb 睇 covers look, watch and read; Mandarin splits 看 (look/watch) and 讀 (read).",
            bridgeShift = "Cantonese 睇 (tai2) = “look / watch / read” ≈ Mandarin 看 (kàn) = “look / watch”"
        ),
        "yue_hai2" to WordEntry(
            entryUid = "yue_hai2", hk = "喺", tw = "喺", sc = "喺",
            mandarinEquivHk = "在", mandarinEquivSc = "在",
            jyutping = "hai2", pinyin = "zài", english = "to be at / in / on (location)", pos = "Verb / Coverb",
            note = "Cantonese 喺 (hai2) = at / in (location); Mandarin 在 (zài). Don’t confuse with 係 (hai6) = “is / am / are”.",
            bridgeShift = "Cantonese 喺 (hai2) = “at / in / on” ↔ Mandarin 在 (zài) = “at / in / on”"
        ),
        "yue_jat1dip2" to WordEntry(
            entryUid = "yue_jat1dip2", hk = "一碟", tw = "一碟", sc = "一碟",
            mandarinEquivHk = "一盤 / 一籠", mandarinEquivSc = "一盘 / 一笼",
            jyutping = "jat1 dip2", pinyin = "yì dié", english = "one plate / a dish (of dim sum)", pos = "Phrase / CL phrase",
            note = "Changed tone (變調): 碟 is citation dip6 → colloquial dip2 in 一碟 (jat1 dip2). HK dim sum portions are plates (一碟); Mandarin often says 一盤 / 一籠.",
            bridgeShift = "Cantonese 一碟 (jat1 dip2) = “one plate” ≈ Mandarin 一盤 (yì pán) = “one plate” / 一籠 (yì lóng) = “one steamer basket”"
        ),
        "cmn_ma5" to WordEntry(
            entryUid = "cmn_ma5", hk = "嗎", tw = "嗎", sc = "吗",
            jyutping = "maa3", pinyin = "ma", english = "yes/no question particle", pos = "Particle",
            note = "Mandarin yes/no question particle (是嗎？ shì ma? = “Really?”). Everyday Cantonese usually asks with 呀 (aa3), 咩 (me1) or A-not-A instead.",
            bridgeShift = "Cantonese 呀 (aa3) / 咩 (me1) = “yes/no question particle” ≈ Mandarin 嗎 (ma) = “yes/no question particle”"
        ),
        "cmn_xie4xie5" to WordEntry(
            entryUid = "cmn_xie4xie5", hk = "謝謝", tw = "謝謝", sc = "谢谢",
            jyutping = "ze6 ze6", pinyin = "xièxie", english = "thank you", pos = "Social phrase",
            note = "Mandarin general “thank you” (gifts and service). Cantonese splits it: 多謝 (do1 ze6) for gifts / favours, 唔該 (m4 goi1) for service.",
            bridgeShift = "Cantonese 多謝 (do1 ze6) / 唔該 (m4 goi1) = “thank you” ≈ Mandarin 谢谢 (xièxie) = “thank you”"
        )
    )

    val onboardCantoOrder: List<WordGroup> = listOf(
        WordGroup(
            syllables = listOf(
                RubySyllable("凍", "凍", "冻", "dung3", "dung3", AcousticTone.MID),
                RubySyllable("檸", "檸", "柠", "ning4", "ling4", AcousticTone.LOW),
                RubySyllable("茶", "茶", "茶", "caa4", "caa4", AcousticTone.LOW)
            ),
            trailingPunctuation = "，"
        ),
        WordGroup(
            syllables = listOf(
                RubySyllable("唔", "唔", "唔", "m4", "m4", AcousticTone.LOW),
                RubySyllable("該", "該", "该", "goi1", "goi1", AcousticTone.HIGH)
            )
        )
    )

    val onboardMandoOrder: List<WordGroup> = listOf(
        WordGroup(
            syllables = listOf(
                RubySyllable("一", "一", "一", "yī", "yì", AcousticTone.FALL),
                RubySyllable("杯", "杯", "杯", "bēi", "bēi", AcousticTone.HIGH),
                RubySyllable("冰", "冰", "冰", "bīng", "bīng", AcousticTone.HIGH),
                RubySyllable("檸", "檸", "柠", "níng", "níng", AcousticTone.RISE),
                RubySyllable("檬", "檬", "檬", "méng", "méng", AcousticTone.RISE),
                RubySyllable("茶", "茶", "茶", "chá", "chá", AcousticTone.RISE)
            ),
            trailingPunctuation = "，"
        ),
        WordGroup(
            syllables = listOf(
                RubySyllable("謝", "謝", "谢", "xiè", "xiè", AcousticTone.FALL),
                RubySyllable("謝", "謝", "谢", "xiè", "xie", AcousticTone.NEUTRAL)
            )
        )
    )

    // ---------- Episode 02: Texting a Friend ----------
    private val ep02 = ChatEpisode(
        episodeId = "ep_02", num = "02", title = "Texting a Friend", zhLabel = "約朋友出街",
        zhLabelReading = "joek3 pang4 jau5 ceot1 gaai1",
        zhLabelSc = "约朋友出街",
        sceneHeader = "Wing · Mong Kok · 9:41 pm", senderName = "Wing", stampLabel = "Invite Stamp",
        lineId = "line_hk", stampGlyph = "約", speakerId = "A1_male_clear",
        didYouKnow = DidYouKnowPill(
            pillId = "dyk_ep02",
            title = "Why 呀 (aa3), 啦 (laa1), 咩 (me1) matter",
            body = "Cantonese sentence-final particles act like spoken emojis! Bare replies can sound blunt, while 呀 softens, 啦 makes suggestions breezy, and 咩 adds instant \"really?!\" surprise.",
            tag = "Linguistics"
        ),
        canto = ChatLessonData(
            langTag = "zh-HK",
            turn1Groups = listOf(
                WordGroup(syllables = listOf(RubySyllable("你", citationReading = "nei5", tone = AcousticTone.RISE, isMasteredDemo = true))),
                WordGroup("yue_gam1maan5", listOf(
                    RubySyllable("今", citationReading = "gam1", tone = AcousticTone.HIGH),
                    RubySyllable("晚", citationReading = "maan5", tone = AcousticTone.RISE)
                )),
                WordGroup("yue_dak1haan4", listOf(
                    RubySyllable("得", citationReading = "dak1", tone = AcousticTone.HIGH, isCheckedTone = true),
                    RubySyllable("唔", citationReading = "m4", tone = AcousticTone.LOW),
                    RubySyllable("得", citationReading = "dak1", tone = AcousticTone.HIGH, isCheckedTone = true),
                    RubySyllable("閒", hanziSc = "闲", citationReading = "haan4", tone = AcousticTone.LOW)
                )),
                WordGroup("yue_aa3", listOf(RubySyllable("呀", citationReading = "aa3", tone = AcousticTone.MID)), "？")
            ),
            turn1Tts = "你今晚得唔得閒呀？", turn1Reading = "nei5 gam1 maan5 dak1 m4 dak1 haan4 aa3?",
            turn1English = "Are you free tonight?",
            turn1Options = listOf(
                ChatReplyOption("laa", "得啦！", "得啦！", "dak1 laa1", "得啦！", "Sure, I'm free!", true, "啦 (laa1) sounds breezy & relaxed — great with friends."),
                ChatReplyOption("aa", "好呀！", "好呀！", "hou2 aa3", "好呀！", "Yeah, let's hang!", true, "呀 (aa3) softens short answers so they feel warm."),
                ChatReplyOption("me", "係咩？", "系咩？", "hai6 me1", "係咩？", "Really?!", false, "咩 (me1) means \"really?!\" — try a warmer reply to accept the invite.")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(RubySyllable("正", citationReading = "zeng3", tone = AcousticTone.MID)), trailingPunctuation = "！"),
                WordGroup(syllables = listOf(
                    RubySyllable("九", citationReading = "gau2", tone = AcousticTone.RISE),
                    RubySyllable("點", hanziSc = "点", citationReading = "dim2", tone = AcousticTone.RISE)
                )),
                WordGroup("yue_miu6gaai1", listOf(
                    RubySyllable("廟", hanziSc = "庙", citationReading = "miu6", tone = AcousticTone.LOW),
                    RubySyllable("街", citationReading = "gaai1", tone = AcousticTone.HIGH)
                )),
                WordGroup("yue_gin3", listOf(RubySyllable("見", hanziSc = "见", citationReading = "gin3", tone = AcousticTone.MID)), "？")
            ),
            turn2Tts = "正！九點廟街見？", turn2Reading = "zeng3! gau2 dim2 miu6 gaai1 gin3?",
            turn2English = "Awesome! Meet at Temple Street at 9?",
            turn2Options = listOf(
                ChatReplyOption("yat", "一陣見！", "一阵见！", "jat1 zan6 gin3", "一陣見！", "See you in a bit!", true, "The classic Hong Kong friend sign-off."),
                ChatReplyOption("hou", "好呀，陣間見！", "好呀，阵间见！", "hou2 aa3, zan6 gaan1 gin3", "好呀，陣間見！", "Sounds good, see you soon!", true, "Natural & warm with close friends!")
            ),
            bridgeTurn1 = BridgePreview("你今晚有空吗？", "nǐ jīnwǎn yǒukòng ma?", "Cantonese 得唔得閒 (dak1 m4 dak1 haan4) = “are you free?” ↔ Mandarin 有空 (yǒukòng) = “have free time”; 呀 (aa3) = “soft question” ↔ 啊 (a) = “soft question”", "zh-CN"),
            bridgeTurn2 = BridgePreview("太好了！九点庙街见？", "tài hǎo le! jiú diǎn miàojiē jiàn?", "Cantonese 正 (zeng3) = “awesome!” ↔ Mandarin 太好了 (tài hǎo le) = “great!”; 點 (dim2) = “o'clock” ↔ 点 (diǎn) = “o'clock”", "zh-CN"),
            turn1ClipId = "ep02_t1_yue",
            turn2ClipId = "ep02_t2_yue",
            bridgeTurn1ClipId = "ep02_t1_cmn",
            bridgeTurn2ClipId = "ep02_t2_cmn"
        ),
        mando = ChatLessonData(
            langTag = "zh-CN",
            turn1Groups = listOf(
                WordGroup(syllables = listOf(RubySyllable("你", citationReading = "nǐ", tone = AcousticTone.LOW, isMasteredDemo = true))),
                WordGroup("yue_gam1maan5", listOf(
                    RubySyllable("今", citationReading = "jīn", tone = AcousticTone.HIGH),
                    RubySyllable("晚", citationReading = "wǎn", tone = AcousticTone.LOW)
                )),
                WordGroup("yue_dak1haan4", listOf(
                    RubySyllable("有", citationReading = "yǒu", tone = AcousticTone.LOW),
                    RubySyllable("空", citationReading = "kòng", tone = AcousticTone.FALL)
                )),
                WordGroup("cmn_ma5", listOf(RubySyllable("嗎", "嗎", "吗", "ma", "ma", AcousticTone.NEUTRAL)), "？")
            ),
            turn1Tts = "你今晚有空吗？", turn1Reading = "nǐ jīnwǎn yǒukòng ma?",
            turn1English = "Are you free tonight?",
            turn1Options = listOf(
                ChatReplyOption("laa", "好啊！", "好啊！", "hǎo a!", "好啊！", "Sure, sounds great!", true, "啊 (a) keeps short Mandarin replies upbeat."),
                ChatReplyOption("aa", "可以呀！", "可以呀！", "kéyǐ ya!", "可以呀！", "Works for me!", true, "T3+T3 sandhi: kěyǐ surfaces as kéyǐ."),
                ChatReplyOption("me", "真的嗎？", "真的吗？", "zhēn de ma?", "真的吗？", "Really?", false, "真的吗 sounds surprised — try accepting the invite.")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("太", citationReading = "tài", tone = AcousticTone.FALL),
                    RubySyllable("好", citationReading = "hǎo", tone = AcousticTone.LOW),
                    RubySyllable("了", citationReading = "le", tone = AcousticTone.NEUTRAL)
                ), trailingPunctuation = "！"),
                WordGroup(syllables = listOf(
                    RubySyllable("九", citationReading = "jiǔ", surfaceReading = "jiú", tone = AcousticTone.RISE),
                    RubySyllable("點", "點", "点", "diǎn", "diǎn", AcousticTone.LOW)
                )),
                WordGroup("yue_miu6gaai1", listOf(
                    RubySyllable("廟", "廟", "庙", "miào", "miào", AcousticTone.FALL),
                    RubySyllable("街", citationReading = "jiē", tone = AcousticTone.HIGH)
                )),
                WordGroup("yue_gin3", listOf(RubySyllable("見", "見", "见", "jiàn", "jiàn", AcousticTone.FALL)), "？")
            ),
            turn2Tts = "太好了！九点庙街见？", turn2Reading = "tài hǎo le! jiú diǎn miàojiē jiàn?",
            turn2English = "Great! Meet at Temple Street at 9?",
            turn2Options = listOf(
                ChatReplyOption("yat", "一會兒見！", "一会儿见！", "yíhuìr jiàn!", "一会儿见！", "See you in a bit!", true, "一 sandhi (yī → yí) before 4th-tone 会."),
                ChatReplyOption("hou", "好，不見不散！", "好，不见不散！", "hǎo, bú jiàn bú sàn!", "好，不见不散！", "It's a date!", true, "不 turns bú before 4th-tone 见 & 散!")
            ),
            bridgeTurn1 = BridgePreview("你今晚得唔得閒呀？", "nei5 gam1 maan5 dak1 m4 dak1 haan4 aa3?", "Mandarin 有空 (yǒukòng) = “have free time” ↔ Cantonese 得唔得閒 (dak1 m4 dak1 haan4) = “are you free?”", "zh-HK"),
            bridgeTurn2 = BridgePreview("正！九點廟街見？", "zeng3! gau2 dim2 miu6 gaai1 gin3?", "Mandarin 太好了 (tài hǎo le) = “great!” ↔ Cantonese 正 (zeng3) = “awesome!”", "zh-HK"),
            turn1ClipId = "ep02_t1_cmn",
            turn2ClipId = "ep02_t2_cmn",
            bridgeTurn1ClipId = "ep02_t1_yue",
            bridgeTurn2ClipId = "ep02_t2_yue"
        )
    )

    // ---------- Episode 03: Wrong Drink Order (Changed Tone 變調 Teaser) ----------
    private val ep03 = ChatEpisode(
        episodeId = "ep_03", num = "03", title = "Wrong Drink Order", zhLabel = "落錯單",
        zhLabelReading = "lok6 co3 daan1",
        zhLabelSc = "落错单",
        sceneHeader = "Waiter · Tea House · 9:55 pm", senderName = "Waiter", stampLabel = "Tea House Fix",
        lineId = "line_hk", stampGlyph = "冰", speakerId = "A2_female_news",
        didYouKnow = DidYouKnowPill(
            pillId = "dyk_ep03",
            title = "Changed tones (變調) in real menus",
            body = "On paper 碟 is dip6 and 賣 is maai6 — on Hong Kong streets both rise to high tone 2 (dip2, maai2)! Listen too for 係咪呀？ (hai6 mai6 aa3?), the fast real-life cousin of 係唔係？.",
            tag = "Linguistics"
        ),
        canto = ChatLessonData(
            langTag = "zh-HK",
            turn1Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("熱", hanziSc = "热", citationReading = "jit6", tone = AcousticTone.LOW, isCheckedTone = true),
                    RubySyllable("檸", hanziSc = "柠", citationReading = "ning4", surfaceReading = "ling4", tone = AcousticTone.LOW),
                    RubySyllable("茶", citationReading = "caa4", tone = AcousticTone.LOW)
                ), trailingPunctuation = "，"),
                WordGroup(syllables = listOf(
                    RubySyllable("係", hanziSc = "系", citationReading = "hai6", tone = AcousticTone.LOW),
                    RubySyllable("唔", citationReading = "m4", tone = AcousticTone.LOW),
                    RubySyllable("係", hanziSc = "系", citationReading = "hai6", tone = AcousticTone.LOW)
                ), trailingPunctuation = "？")
            ),
            turn1Tts = "熱檸茶，係唔係？", turn1Reading = "jit6 ling4 caa4, hai6 m4 hai6?",
            turn1English = "Hot lemon tea, right?",
            turn1Options = listOf(
                ChatReplyOption("fix", "唔係，我叫凍嘅！", "唔系，我叫冻嘅！", "m4 hai6, ngo5 giu3 dung3 ge3!", "唔係，我叫凍嘅！", "No, I ordered iced!", true, "Polite & clear! 叫 (giu3) = order food/drinks in HK."),
                ChatReplyOption("wrong", "係呀，唔該！", "系呀，唔该！", "hai6 aa3, m4 goi1!", "係呀，唔該！", "Yes, thanks!", false, "Wait — you wanted iced, not hot! Try correcting politely.")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("唔", citationReading = "m4", tone = AcousticTone.LOW),
                    RubySyllable("好", citationReading = "hou2", tone = AcousticTone.RISE),
                    RubySyllable("意", citationReading = "ji3", tone = AcousticTone.MID),
                    RubySyllable("思", citationReading = "si1", tone = AcousticTone.HIGH)
                ), trailingPunctuation = "！"),
                WordGroup(syllables = listOf(RubySyllable("加", citationReading = "gaa1", tone = AcousticTone.HIGH))),
                WordGroup("yue_jat1dip2", listOf(
                    RubySyllable("一", citationReading = "jat1", tone = AcousticTone.HIGH, isCheckedTone = true),
                    RubySyllable("碟", citationReading = "dip6", surfaceReading = "dip2", tone = AcousticTone.RISE, isCheckedTone = true)
                )),
                WordGroup("yue_siu1maai2", listOf(
                    RubySyllable("燒", hanziSc = "烧", citationReading = "siu1", tone = AcousticTone.HIGH),
                    RubySyllable("賣", hanziSc = "卖", citationReading = "maai6", surfaceReading = "maai2", tone = AcousticTone.RISE)
                ), "？")
            ),
            turn2Tts = "唔好意思！加一碟燒賣？", turn2Reading = "m4 hou2 ji3 si1! gaa1 jat1 dip2 siu1 maai2?",
            turn2English = "Sorry about that! Add a plate of siu mai?",
            turn2Options = listOf(
                ChatReplyOption("zb", "好呀！加一碟，凍檸茶走冰！", "好呀！加一碟，冻柠茶走冰！", "hou2 aa3! gaa1 jat1 dip2, dung3 ling4 caa4 zau2 bing1!", "好呀！加一碟，凍檸茶走冰！", "Yes, add a plate — and iced tea, no ice!", true, "Bonus: 走冰 (zau2 bing1) = “hold the ice” — and notice 變調 on 碟 dip2 & 賣 maai2!"),
                ChatReplyOption("ok", "唔該晒，加一碟！", "唔该晒，加一碟！", "m4 goi1 saai3, gaa1 jat1 dip2!", "唔該晒，加一碟！", "Thanks a lot, add a plate!", true, "晒 (saai3) intensifies thanks — super idiomatic HK.")
            ),
            bridgeTurn1 = BridgePreview("热柠檬茶，对吗？", "rè níngméngchá, duì ma?", "Cantonese 係唔係 (hai6 m4 hai6) = “is it?” ↔ Mandarin 是不是 (shì bú shì) = “is it?”; 係咪 (hai6 mai6) = “is it?” ↔ 对吗 (duì ma) = “right?”", "zh-CN"),
            bridgeTurn2 = BridgePreview("不好意思！加一笼烧卖吗？", "bù hǎoyìsi! jiā yì lóng shāomài ma?", "Cantonese 一碟 (jat1 dip2) = “one plate” ↔ Mandarin 一笼 (yì lóng) = “one steamer basket”", "zh-CN"),
            turn1ClipId = "ep03_t1_yue",
            turn2ClipId = "ep03_t2_yue",
            bridgeTurn1ClipId = "ep03_t1_cmn",
            bridgeTurn2ClipId = "ep03_t2_cmn_bridge"
        ),
        mando = ChatLessonData(
            langTag = "zh-CN",
            turn1Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("熱", "熱", "热", "rè", "rè", AcousticTone.FALL),
                    RubySyllable("檸", "檸", "柠", "níng", "níng", AcousticTone.RISE),
                    RubySyllable("檬", citationReading = "méng", tone = AcousticTone.RISE),
                    RubySyllable("茶", citationReading = "chá", tone = AcousticTone.RISE)
                ), trailingPunctuation = "，"),
                WordGroup(syllables = listOf(
                    RubySyllable("對", "對", "对", "duì", "duì", AcousticTone.FALL),
                    RubySyllable("嗎", "嗎", "吗", "ma", "ma", AcousticTone.NEUTRAL)
                ), trailingPunctuation = "？")
            ),
            turn1Tts = "热柠檬茶，对吗？", turn1Reading = "rè níngméngchá, duì ma?",
            turn1English = "Hot lemon tea, right?",
            turn1Options = listOf(
                ChatReplyOption("fix", "不是，我點的是冰的！", "不是，我点的是冰的！", "bú shì, wó diǎn de shì bīng de!", "不是，我点的是冰的！", "No, I ordered iced!", true, "Notice 不 sandhi (bù → bú) & T3+T3 (wǒ diǎn → wó diǎn)!"),
                ChatReplyOption("wrong", "對，謝謝！", "对，谢谢！", "duì, xièxie!", "对，谢谢！", "Yes, thanks!", false, "That confirms the wrong hot drink — try correcting politely.")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("不", citationReading = "bù", tone = AcousticTone.FALL),
                    RubySyllable("好", citationReading = "hǎo", tone = AcousticTone.LOW),
                    RubySyllable("意", citationReading = "yì", tone = AcousticTone.FALL),
                    RubySyllable("思", citationReading = "sī", surfaceReading = "si", tone = AcousticTone.NEUTRAL)
                ), trailingPunctuation = "！"),
                WordGroup(syllables = listOf(RubySyllable("加", citationReading = "jiā", tone = AcousticTone.HIGH))),
                WordGroup("yue_jat1dip2", listOf(
                    RubySyllable("一", citationReading = "yī", surfaceReading = "yì", tone = AcousticTone.FALL),
                    RubySyllable("籠", "籠", "笼", "lóng", "lóng", AcousticTone.RISE)
                )),
                WordGroup("yue_siu1maai2", listOf(
                    RubySyllable("燒", "燒", "烧", "shāo", "shāo", AcousticTone.HIGH),
                    RubySyllable("賣", "賣", "卖", "mài", "mài", AcousticTone.FALL)
                )),
                WordGroup(syllables = listOf(RubySyllable("嗎", "嗎", "吗", "ma", "ma", AcousticTone.NEUTRAL)), trailingPunctuation = "？")
            ),
            turn2Tts = "不好意思！加一笼烧卖吗？", turn2Reading = "bù hǎoyìsi! jiā yì lóng shāomài ma?",
            turn2English = "Sorry! Add a basket of siu mai?",
            turn2Options = listOf(
                ChatReplyOption("zb", "好，檸檬茶去冰！", "好，柠檬茶去冰！", "hǎo, níngméngchá qùbīng!", "好，柠檬茶去冰！", "Sure — and no ice in the tea!", true, "去冰 (qùbīng) = Cantonese 走冰 (zau2 bing1)."),
                ChatReplyOption("sb", "好呀，少冰就好！", "好呀，少冰就好！", "hǎo ya, shǎobīng jiù hǎo!", "好呀，少冰就好！", "Yes, less ice is fine!", true, "Natural cafe phrasing across CN & TW.")
            ),
            bridgeTurn1 = BridgePreview("熱檸茶，係唔係？", "jit6 ling4 caa4, hai6 m4 hai6?", "Mandarin 对吗 (duì ma) = “right?” ↔ Cantonese 係唔係 (hai6 m4 hai6) = “is it?”; 係咪 (hai6 mai6) = “is it?”", "zh-HK"),
            bridgeTurn2 = BridgePreview("唔好意思！加一碟燒賣？", "m4 hou2 ji3 si1! gaa1 jat1 dip2 siu1 maai2?", "Mandarin 一笼 (yì lóng) = “one steamer basket” ↔ Cantonese 一碟 (jat1 dip2) = “one plate”", "zh-HK"),
            turn1ClipId = "ep03_t1_cmn",
            turn2ClipId = "ep03_t2_cmn_bridge",
            bridgeTurn1ClipId = "ep03_t1_yue",
            bridgeTurn2ClipId = "ep03_t2_yue"
        )
    )

    // ---------- Episode 04: Temple St. Night Walk (False Friends) ----------
    private val ep04 = ChatEpisode(
        episodeId = "ep_04", num = "04", title = "Temple St. Night Walk", zhLabel = "廟街夜市",
        zhLabelReading = "miu6 gaai1 je6 si5",
        zhLabelSc = "庙街夜市",
        sceneHeader = "Wing · Temple St. · 10:15 pm", senderName = "Wing", stampLabel = "Night Walk",
        lineId = "line_hk", stampGlyph = "街", speakerId = "A1_male_clear",
        didYouKnow = DidYouKnowPill(
            pillId = "dyk_ep04",
            title = "Why 平 means \"cheap\" in Cantonese",
            body = "Cantonese keeps the older vowel reading peng4 for \"cheap\" (unlike ping4 = flat). Same trick with Mandarin 便宜: pián means cheap, while biàn means convenient!",
            tag = "Linguistics"
        ),
        canto = ChatLessonData(
            langTag = "zh-HK",
            turn1Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("呢", citationReading = "ni1", tone = AcousticTone.HIGH),
                    RubySyllable("間", hanziSc = "间", citationReading = "gaan1", tone = AcousticTone.HIGH)
                )),
                WordGroup(syllables = listOf(
                    RubySyllable("好", citationReading = "hou2", tone = AcousticTone.RISE)
                )),
                WordGroup("yue_peng4", listOf(
                    RubySyllable("平", citationReading = "peng4", tone = AcousticTone.LOW)
                )),
                WordGroup(syllables = listOf(
                    RubySyllable("呀", citationReading = "aa3", tone = AcousticTone.MID)
                ), trailingPunctuation = "！")
            ),
            turn1Tts = "呢間好平呀！", turn1Reading = "ni1 gaan1 hou2 peng4 aa3!",
            turn1English = "This place is so cheap!",
            turn1Options = listOf(
                ChatReplyOption("go", "真係平啲喎！", "真系平啲喎！", "zan1 hai6 peng4 di1 wo3!", "真係平啲喎！", "Yeah, it's cheaper!", true, "平 (peng4) = cheap (false friend vs Mandarin píng = flat!). 喎 (wo3) adds warm surprise."),
                ChatReplyOption("flat", "平？路好平？", "平？路好平？", "peng4? lou6 hou2 ping4?", "平？路好平？", "Wait, the road is flat?", false, "Trap! peng4 means \"cheap\" here — ping4 means \"flat\".")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("叫", citationReading = "giu3", tone = AcousticTone.MID)
                )),
                WordGroup("yue_sai3", listOf(
                    RubySyllable("細", hanziSc = "细", citationReading = "sai3", tone = AcousticTone.MID)
                )),
                WordGroup(syllables = listOf(
                    RubySyllable("份", citationReading = "fan6", tone = AcousticTone.LOW),
                    RubySyllable("定", citationReading = "ding6", tone = AcousticTone.LOW),
                    RubySyllable("大", citationReading = "daai6", tone = AcousticTone.LOW),
                    RubySyllable("份", citationReading = "fan6", tone = AcousticTone.LOW)
                ), trailingPunctuation = "？")
            ),
            turn2Tts = "叫細份定大份？", turn2Reading = "giu3 sai3 fan6 ding6 daai6 fan6?",
            turn2English = "Should we order a small or large portion?",
            turn2Options = listOf(
                ChatReplyOption("small", "細份夠喇！", "细份够喇！", "sai3 fan6 gau3 laa3!", "細份夠喇！", "Small portion is enough!", true, "False friend nailed: 細 (sai3) = small! 喇 (laa3) marks sufficiency/update."),
                ChatReplyOption("big", "大份啦！", "大份啦！", "daai6 fan6 laa1!", "大份啦！", "Let's get large!", true, "Go big! 啦 (laa1) makes suggestions fun & casual.")
            ),
            bridgeTurn1 = BridgePreview("这家好便宜啊！", "zhè jiā hǎo piányi a!", "Cantonese 平 (peng4) = “cheap” ↔ Mandarin 便宜 (piányi) = “cheap”; 呢間 (ni1 gaan1) = “this place” ↔ 这家 (zhè jiā) = “this place”", "zh-CN"),
            bridgeTurn2 = BridgePreview("点小份还是大份？", "dián xiǎofèn háishi dàfèn?", "Cantonese 細 (sai3) = “small” ↔ Mandarin 小 (xiǎo) = “small”; 定 (ding6) = “or” ↔ 还是 (háishi) = “or”", "zh-CN"),
            turn1ClipId = "ep04_t1_yue",
            turn2ClipId = "ep04_t2_yue",
            bridgeTurn1ClipId = "ep04_t1_cmn",
            bridgeTurn2ClipId = "ep04_t2_cmn"
        ),
        mando = ChatLessonData(
            langTag = "zh-CN",
            turn1Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("這", "這", "这", "zhè", "zhè", AcousticTone.FALL),
                    RubySyllable("家", citationReading = "jiā", tone = AcousticTone.HIGH),
                    RubySyllable("好", citationReading = "hǎo", tone = AcousticTone.LOW)
                )),
                WordGroup("yue_peng4", listOf(
                    RubySyllable("便", citationReading = "pián", tone = AcousticTone.RISE),
                    RubySyllable("宜", citationReading = "yí", surfaceReading = "yi", tone = AcousticTone.NEUTRAL)
                )),
                WordGroup(syllables = listOf(RubySyllable("啊", citationReading = "a", tone = AcousticTone.NEUTRAL)), trailingPunctuation = "！")
            ),
            turn1Tts = "这家好便宜啊！", turn1Reading = "zhè jiā hǎo piányi a!",
            turn1English = "This place is so cheap!",
            turn1Options = listOf(
                ChatReplyOption("go", "真的挺便宜的！", "真的挺便宜的！", "zhēn de tǐng piányi de!", "真的挺便宜的！", "It really is pretty cheap!", true, "Remember Cantonese says 平啲 (peng4 di1) for this!"),
                ChatReplyOption("flat", "便宜？是平的？", "便宜？是平的？", "piányi? shì píng de?", "便宜？是平的？", "Wait, it's flat?", false, "Don't mix piányi (cheap) with píng (flat)!")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("點", "點", "点", "diǎn", "dián", AcousticTone.RISE)
                )),
                WordGroup("yue_sai3", listOf(
                    RubySyllable("小", citationReading = "xiǎo", tone = AcousticTone.LOW)
                )),
                WordGroup(syllables = listOf(
                    RubySyllable("份", citationReading = "fèn", tone = AcousticTone.FALL),
                    RubySyllable("還", "還", "还", "hái", "hái", AcousticTone.RISE),
                    RubySyllable("是", citationReading = "shì", surfaceReading = "shi", tone = AcousticTone.NEUTRAL),
                    RubySyllable("大", citationReading = "dà", tone = AcousticTone.FALL),
                    RubySyllable("份", citationReading = "fèn", tone = AcousticTone.FALL)
                ), trailingPunctuation = "？")
            ),
            turn2Tts = "点小份还是大份？", turn2Reading = "dián xiǎofèn háishi dàfèn?",
            turn2English = "Order a small or large portion?",
            turn2Options = listOf(
                ChatReplyOption("small", "小份就夠了！", "小份就够了！", "xiǎofèn jiù gòu le!", "小份就够了！", "Small is enough!", true, "Cantonese calls 小份 → 細份 (sai3 fan6)."),
                ChatReplyOption("big", "大份吧！", "大份吧！", "dàfèn ba!", "大份吧！", "Large then!", true, "吧 (ba) mirrors Cantonese suggestion 啦 (laa1)!")
            ),
            bridgeTurn1 = BridgePreview("呢間好平呀！", "ni1 gaan1 hou2 peng4 aa3!", "Mandarin 便宜 (piányi) = “cheap” ↔ Cantonese 平 (peng4) = “cheap”", "zh-HK"),
            bridgeTurn2 = BridgePreview("叫細份定大份？", "giu3 sai3 fan6 ding6 daai6 fan6?", "Mandarin 小份 (xiǎo fèn) = “small portion” ↔ Cantonese 細份 (sai3 fan6) = “small portion”; 还是 (háishi) = “or” ↔ 定 (ding6) = “or”", "zh-HK"),
            turn1ClipId = "ep04_t1_cmn",
            turn2ClipId = "ep04_t2_cmn",
            bridgeTurn1ClipId = "ep04_t1_yue",
            bridgeTurn2ClipId = "ep04_t2_yue"
        )
    )

    // ---------- Episode 05: Splitting the Bill (唔該 vs 多謝 + Line 1 Stamp) ----------
    private val ep05 = ChatEpisode(
        episodeId = "ep_05", num = "05", title = "Splitting the Bill", zhLabel = "埋單 AA 制",
        zhLabelReading = "maai4 daan1 AA zai3",
        zhLabelSc = "埋单 AA 制",
        sceneHeader = "Wing · Midnight · 11:02 pm", senderName = "Wing", stampLabel = "Line 1 Master",
        lineId = "line_hk", stampGlyph = "玉", speakerId = "A1_male_clear",
        didYouKnow = DidYouKnowPill(
            pillId = "dyk_ep05",
            title = "唔該 vs 多謝 — and why \"AA 制\"?",
            body = "Use 唔該 (m4 goi1) for services (bill, passing salt) and 多謝 (do1 ze6) for gifts or treats. AA 制 (\"go Dutch\") spread from Hong Kong into both Cantonese and Mandarin — and 埋單 started in Cantonese too! Next stop: meet A-Mei in Guangzhou!",
            tag = "Culture"
        ),
        canto = ChatLessonData(
            langTag = "zh-HK",
            turn1Groups = listOf(
                WordGroup("yue_maai4daan1", listOf(
                    RubySyllable("埋", citationReading = "maai4", tone = AcousticTone.LOW),
                    RubySyllable("單", hanziSc = "单", citationReading = "daan1", tone = AcousticTone.HIGH)
                ), trailingPunctuation = "，"),
                WordGroup(syllables = listOf(
                    RubySyllable("我", citationReading = "ngo5", tone = AcousticTone.RISE),
                    RubySyllable("請", hanziSc = "请", citationReading = "ceng2", tone = AcousticTone.RISE),
                    RubySyllable("你", citationReading = "nei5", tone = AcousticTone.RISE)
                ), trailingPunctuation = "！")
            ),
            turn1Tts = "埋單，我請你！", turn1Reading = "maai4 daan1, ngo5 ceng2 nei5!",
            turn1English = "Check please, it's on me!",
            turn1Options = listOf(
                ChatReplyOption("doze", "多謝晒！", "多谢晒！", "do1 ze6 saai3!", "多謝晒！", "Thanks so much (for the treat)!", true, "Perfect! Gifts & treats take 多謝 (do1 ze6), NOT 唔該!"),
                ChatReplyOption("mgoi", "唔該！", "唔该！", "m4 goi1!", "唔該！", "Thanks (for a small service)", false, "Careful! Wing is treating you to dinner — use 多謝 (do1 ze6) for gifts/treats!")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("下", citationReading = "haa6", tone = AcousticTone.LOW),
                    RubySyllable("次", citationReading = "ci3", tone = AcousticTone.MID),
                    RubySyllable("你", citationReading = "nei5", tone = AcousticTone.RISE),
                    RubySyllable("請", hanziSc = "请", citationReading = "ceng2", tone = AcousticTone.RISE)
                ), trailingPunctuation = "！"),
                WordGroup(syllables = listOf(
                    RubySyllable("拜", citationReading = "baai1", tone = AcousticTone.HIGH),
                    RubySyllable("拜", citationReading = "baai3", tone = AcousticTone.MID)
                ), trailingPunctuation = "！")
            ),
            turn2Tts = "下次你請！拜拜！", turn2Reading = "haa6 ci3 nei5 ceng2! baai1 baai3!",
            turn2English = "Next time it's your treat! Bye-bye!",
            turn2Options = listOf(
                ChatReplyOption("aa", "好，下次我請，或者 AA 制！", "好，下次我请，或者 AA 制！", "hou2, haa6 ci3 ngo5 ceng2, waak6 ze2 AA zai3!", "好，下次我請，或者 AA 制！", "Next time my treat or we split!", true, "Line 1 complete! AA 制 = splitting the bill evenly in HK & CN."),
                ChatReplyOption("next", "得啦，返屋企小心！", "得啦，返屋企小心！", "dak1 laa1, faan1 uk1 kei2 siu2 sam1!", "得啦，返屋企小心！", "Sure, get home safe!", true, "Line 1 complete! 返屋企 = go home in Cantonese.")
            ),
            bridgeTurn1 = BridgePreview("买单，我请你！", "mǎidān, wǒ qíng nǐ!", "Cantonese 埋單 (maai4 daan1) = “pay the bill” ↔ Mandarin 买单 (mǎidān) = “pay the bill”; 多謝 (do1 ze6) = “thank you” ↔ 谢谢 (xièxie) = “thank you”", "zh-CN"),
            bridgeTurn2 = BridgePreview("下次你请！", "xià cì ní qǐng!", "Cantonese 下次你請 (haa6 ci3 nei5 ceng2) = “next time you treat” ↔ Mandarin 下次你请 (xià cì ní qǐng) = “next time you treat” — same words!", "zh-CN"),
            turn1ClipId = "ep05_t1_yue",
            turn2ClipId = "ep05_t2_yue",
            bridgeTurn1ClipId = "ep05_t1_cmn",
            bridgeTurn2ClipId = "ep05_t2_cmn"
        ),
        mando = ChatLessonData(
            langTag = "zh-CN",
            turn1Groups = listOf(
                WordGroup("yue_maai4daan1", listOf(
                    RubySyllable("買", "買", "买", "mǎi", "mǎi", AcousticTone.LOW),
                    RubySyllable("單", "單", "单", "dān", "dān", AcousticTone.HIGH)
                ), trailingPunctuation = "，"),
                WordGroup(syllables = listOf(
                    RubySyllable("我", citationReading = "wǒ", surfaceReading = "wǒ", tone = AcousticTone.LOW),
                    RubySyllable("請", "請", "请", "qǐng", "qíng", AcousticTone.RISE),
                    RubySyllable("你", citationReading = "nǐ", tone = AcousticTone.LOW)
                ), trailingPunctuation = "！")
            ),
            turn1Tts = "买单，我请你！", turn1Reading = "mǎidān, wǒ qíng nǐ!",
            turn1English = "Check please, it's on me!",
            turn1Options = listOf(
                ChatReplyOption("doze", "謝謝你！", "谢谢你！", "xièxie nǐ!", "谢谢你！", "Thank you!", true, "In Cantonese, a treat requires 多謝 (do1 ze6) rather than 唔該!"),
                ChatReplyOption("aa", "我們 AA 吧！", "我们 AA 吧！", "wǒmen AA ba!", "我们 AA 吧！", "Let's split the bill!", true, "AA 制 is universally understood in CN & HK.")
            ),
            turn2Groups = listOf(
                WordGroup(syllables = listOf(
                    RubySyllable("下", citationReading = "xià", tone = AcousticTone.FALL),
                    RubySyllable("次", citationReading = "cì", tone = AcousticTone.FALL),
                    RubySyllable("你", citationReading = "nǐ", surfaceReading = "ní", tone = AcousticTone.RISE),
                    RubySyllable("請", "請", "请", "qǐng", "qǐng", AcousticTone.LOW)
                ), trailingPunctuation = "！")
            ),
            turn2Tts = "下次你请！", turn2Reading = "xià cì ní qǐng!",
            turn2English = "Next time it's your treat!",
            turn2Options = listOf(
                ChatReplyOption("deal", "沒問題，路上小心！", "没问题，路上小心！", "méi wèntí, lùshang xiǎoxīn!", "没问题，路上小心！", "Deal, get home safe!", true, "Line 1 complete! 路上小心 = take care on the way home."),
                ChatReplyOption("aa2", "行，或者我們 AA 吧！", "行，或者我们 AA 吧！", "xíng, huòzhě wǒmen AA ba!", "行，或者我们 AA 吧！", "Or let's split the bill evenly!", true, "AA 制 works across Hong Kong, Guangzhou, and Beijing.")
            ),
            bridgeTurn1 = BridgePreview("埋單，我請你！", "maai4 daan1, ngo5 ceng2 nei5!", "Mandarin 买单 (mǎidān) = “pay the bill” ↔ Cantonese 埋單 (maai4 daan1) = “pay the bill”; 谢谢 (xièxie) = “thank you” ↔ 多謝 (do1 ze6) = “thank you”", "zh-HK"),
            bridgeTurn2 = BridgePreview("下次你請！拜拜！", "haa6 ci3 nei5 ceng2! baai1 baai3!", "Mandarin 下次你请 (xià cì ní qǐng) = “next time you treat” ↔ Cantonese 下次你請 (haa6 ci3 nei5 ceng2) = “next time you treat” — same words!", "zh-HK"),
            turn1ClipId = "ep05_t1_cmn",
            turn2ClipId = "ep05_t2_cmn",
            bridgeTurn1ClipId = "ep05_t1_yue",
            bridgeTurn2ClipId = "ep05_t2_yue"
        )
    )

    val episodes: List<ChatEpisode> = listOf(ep02, ep03, ep04, ep05)
    val episodesById: Map<String, ChatEpisode> = episodes.associateBy { it.episodeId }

    // Kept aliases for quick default access
    val chatCanto: ChatLessonData = ep02.canto
    val chatMando: ChatLessonData = ep02.mando

    // ---------- L0 Sound Lab (HVPT Minimal Pairs, Checked Tones, Changed Tones & Sandhi) ----------
    // SoundDrillOption field semantics (shared by all 16 options across HK + Mandarin drills):
    // - hanzi   = real Hanzi shown as the primary glyph (e.g. 你, 北京, 你好)
    // - reading = reading/pronunciation label (e.g. "lei5", "low 21", "2 + 3 (surface)")
    // - toneTag = concise tone/rule tag (e.g. "Mid checked (-t)", "Spoken sandhi")
    // - gloss   = concise English gloss (e.g. "eight", "Beijing (natural)")
    // - clipId  = explicit manifest clipId of the drill's prompt audio (`l0_*`); both options
    //             in a drill share the same prompt clip and never use a `sl_opt_*` fallback.
    // - ttsText = real Hanzi sent to TTS when no bundled clip is available (never romanization)
    val soundDrillsCanto: List<SoundDrill> = listOf(
        SoundDrill(
            drillId = "c_check_baat",
            category = "Checked -t vs Open",
            langTag = "zh-HK",
            promptText = "Which word did you hear?",
            promptTts = "八",
            tip = "Checked tones (-p/-t/-k) are SHORT (~100 ms) with an unreleased stop closure — like English \"sick\" cut short vs. smooth \"see\"!",
            options = listOf(
                SoundDrillOption("baat3", "八", "baat3", "Mid checked (-t)", "eight", true, clipId = "l0_baat3", ttsText = "八"),
                SoundDrillOption("baa3", "霸", "baa3", "Mid level (open)", "dominate", false, clipId = "l0_baat3", ttsText = "霸")
            )
        ),
        SoundDrill(
            drillId = "c_check_sik",
            category = "Checked -k vs Open",
            langTag = "zh-HK",
            promptText = "Short stop or smooth low vowel?",
            promptTts = "食",
            tip = "食 (sik6) cuts off crisply at -k; 事 (si6) glides smoothly longer.",
            options = listOf(
                SoundDrillOption("sik6", "食", "sik6", "Low checked (-k)", "to eat", true, clipId = "l0_sik6", ttsText = "食"),
                SoundDrillOption("si6", "事", "si6", "Low level (open)", "matter / thing", false, clipId = "l0_sik6", ttsText = "事")
            )
        ),
        SoundDrill(
            drillId = "c_pinjam",
            category = "Changed Tone · 變調 (bin3 diu3)",
            langTag = "zh-HK",
            promptText = "Colloquial plate/dish shifts UP:",
            promptTts = "一碟",
            tip = "Everyday Cantonese raises 碟 from citation dip6 → colloquial high-rising dip2!",
            options = listOf(
                SoundDrillOption("dip2", "一碟", "jat1 dip6*2", "High rising shift", "one dish (spoken)", true, clipId = "l0_dip2", ttsText = "一碟"),
                SoundDrillOption("dip6", "碟", "dip6 (citation)", "Low level · citation", "dish / plate", false, clipId = "l0_dip2", ttsText = "碟")
            )
        ),
        SoundDrill(
            drillId = "c_nl",
            category = "HK Lazy Sounds · 懶音 (laan5 jam1)",
            langTag = "zh-HK",
            promptText = "Most HK speakers under ~50 say:",
            promptTts = "你",
            tip = "Recognize both! Prescriptive Jyutping writes nei5, everyday HK speech says lei5 (n- → l-).",
            options = listOf(
                SoundDrillOption("lei5", "你", "lei5", "n → l merger", "you (everyday HK)", true, clipId = "l0_nei5", ttsText = "你"),
                SoundDrillOption("nei1", "呢", "nei1", "High level · wrong tone", "this / particle", false, clipId = "l0_nei5", ttsText = "呢")
            )
        )
    )

    val soundDrillsMando: List<SoundDrill> = listOf(
        SoundDrill(
            drillId = "m_sandhi_33",
            category = "3+3 Tone Sandhi",
            langTag = "zh-CN",
            promptText = "How does 你好 (nǐ hǎo) actually sound spoken?",
            promptTts = "你好",
            tip = "Two 3rd tones in a row flip the FIRST to rising 2nd tone (ní hǎo), never two full dips!",
            options = listOf(
                SoundDrillOption("ni2hao3", "你好", "2 + 3 (surface)", "Spoken sandhi", "hello (natural)", true, clipId = "l0_nihao", ttsText = "你好"),
                SoundDrillOption("ni3hao3", "你好", "3 + 3 (both dip)", "Citation only", "hello (robotic)", false, clipId = "l0_nihao", ttsText = "你好")
            )
        ),
        SoundDrill(
            drillId = "m_sandhi_bu",
            category = "不 (bù) Sandhi Rule",
            langTag = "zh-CN",
            promptText = "Before 4th-tone 是 (shì), 不 (bù) becomes:",
            promptTts = "不是",
            tip = "不 stays bù before tones 1/2/3, and flips to rising bú before 4th tone (bú shì, bú qù)!",
            options = listOf(
                SoundDrillOption("bushi24", "不是", "2 + 4 (sandhi)", "Before T4", "is not (natural)", true, clipId = "l0_bushi", ttsText = "不是"),
                SoundDrillOption("bushi44", "不是", "4 + 4 (citation)", "Unchanged", "is not (dictionary)", false, clipId = "l0_bushi", ttsText = "不是")
            )
        ),
        SoundDrill(
            drillId = "m_sandhi_yi",
            category = "一 (yī) Sandhi Rule",
            langTag = "zh-CN",
            promptText = "In 一杯 (yì bēi, one cup), 一 (yī) shifts to:",
            promptTts = "一杯",
            tip = "一 becomes 4th tone yì before tones 1/2/3, and 2nd tone yí before tone 4 (yígè)!",
            options = listOf(
                SoundDrillOption("yibei41", "一杯", "4 + 1 (sandhi)", "Before T1", "one cup (natural)", true, clipId = "l0_yibei", ttsText = "一杯"),
                SoundDrillOption("yibei11", "一杯", "1 + 1 (counting)", "Unchanged", "one cup (counting)", false, clipId = "l0_yibei", ttsText = "一杯")
            )
        ),
        SoundDrill(
            drillId = "m_half3",
            category = "Half-Third Tone (21)",
            langTag = "zh-CN",
            promptText = "In 北京 (Běijīng), 北 (běi) is really:",
            promptTts = "北京",
            tip = "Before T1/T2/T4, Tone 3 stays LOW (21) — no bouncy rise at the end!",
            options = listOf(
                SoundDrillOption("low21", "北京", "low 21", "Half-third · before T1", "Beijing (natural)", true, clipId = "l0_beijing", ttsText = "北京"),
                SoundDrillOption("full214", "北", "full 214", "Dipping rise · pause-final", "north (citation)", false, clipId = "l0_beijing", ttsText = "北")
            )
        )
    )

    val reviewCards: List<ReviewCardItem> = listOf(
        ReviewCardItem(
            cardKey = "rev_mgoi", entryUid = "yue_m4goi1", tag = "HK Social Essential",
            unlockEpisodeId = "ep_01",
            canto = ReviewCardSide("zh-HK", "m4 goi1", "唔該", listOf(WordGroup(syllables = listOf(
                RubySyllable("唔", citationReading = "m4", tone = AcousticTone.LOW),
                RubySyllable("該", hanziSc = "该", citationReading = "goi1", tone = AcousticTone.HIGH)
            ))), clipId = "rev_mgoi_yue"),
            mando = ReviewCardSide("zh-CN", "máfan nǐ", "麻烦你", listOf(WordGroup(syllables = listOf(
                RubySyllable("麻", citationReading = "má", tone = AcousticTone.RISE),
                RubySyllable("煩", "煩", "烦", "fán", "fan", AcousticTone.NEUTRAL),
                RubySyllable("你", citationReading = "nǐ", tone = AcousticTone.LOW)
            ))), clipId = "rev_mgoi_mafanni_cmn"),
            english = "Excuse me / Thanks for a service (HK); Trouble you / Excuse me (CN)",
            nuanceCanto = "Use 唔該 (m4 goi1) for waiters & favors. Use 多謝 (do1 ze6) for gifts, money, or big favors.",
            nuanceMando = "Use 麻烦你 / 不好意思 for requests and 谢谢 for thanks (劳驾 is northern/regional).",
            bridgeToMando = "Mandarin: 麻烦你 (máfan nǐ) / 谢谢 (xièxie).",
            bridgeToCanto = "Cantonese: 唔該 (m4 goi1) vs. 多謝 (do1 ze6)."
        ),
        ReviewCardItem(
            cardKey = "rev_pengdi", entryUid = "yue_peng4di1", tag = "Reading Split",
            unlockEpisodeId = "ep_04",
            canto = ReviewCardSide("zh-HK", "peng4 di1", "平啲", listOf(WordGroup(syllables = listOf(
                RubySyllable("平", citationReading = "peng4", tone = AcousticTone.LOW),
                RubySyllable("啲", citationReading = "di1", tone = AcousticTone.HIGH)
            ))), clipId = "rev_pengdi_yue"),
            mando = ReviewCardSide("zh-CN", "piányi diǎn", "便宜点", listOf(WordGroup(syllables = listOf(
                RubySyllable("便", citationReading = "pián", tone = AcousticTone.RISE),
                RubySyllable("宜", citationReading = "yí", surfaceReading = "yi", tone = AcousticTone.NEUTRAL),
                RubySyllable("點", "點", "点", "diǎn", "diǎn", AcousticTone.LOW)
            ))), clipId = "rev_pengdi_cmn"),
            english = "A bit cheaper",
            nuanceCanto = "平 = \"cheap\" when read peng4 (白讀), vs. \"flat/peaceful\" when read ping4 (文讀, 平安). 啲 (di1) is Cantonese-only for \"a bit / some\" (Mandarin equiv. 点 diǎn).",
            nuanceMando = "Taiwan Mandarin says piányí (full 2nd tone) and prefers 一點 over bare 点.",
            bridgeToMando = "Mandarin: 便宜点 (piányi diǎn).",
            bridgeToCanto = "Cantonese: 平啲 (peng4 di1)."
        ),
        ReviewCardItem(
            cardKey = "rev_beibunsyu", entryUid = "yue_bei2bun2syu1nei5", tag = "Grammar Flip",
            unlockEpisodeId = "ep_02",
            canto = ReviewCardSide("zh-HK", "bei2 bun2 syu1 nei5", "畀本書你", listOf(WordGroup(syllables = listOf(
                RubySyllable("畀", citationReading = "bei2", tone = AcousticTone.RISE),
                RubySyllable("本", citationReading = "bun2", tone = AcousticTone.RISE, isMasteredDemo = true),
                RubySyllable("書", "書", "书", "syu1", "syu1", AcousticTone.HIGH, isMasteredDemo = true),
                RubySyllable("你", citationReading = "nei5", tone = AcousticTone.RISE, isMasteredDemo = true)
            ))), clipId = "rev_beibunsyu_yue"),
            mando = ReviewCardSide("zh-CN", "géi nǐ yì běn shū", "给你一本书", listOf(WordGroup(syllables = listOf(
                RubySyllable("給", "給", "给", "gěi", "géi", AcousticTone.RISE),
                RubySyllable("你", citationReading = "nǐ", tone = AcousticTone.LOW, isMasteredDemo = true),
                RubySyllable("一", citationReading = "yī", surfaceReading = "yì", tone = AcousticTone.FALL, isMasteredDemo = true),
                RubySyllable("本", citationReading = "běn", tone = AcousticTone.LOW, isMasteredDemo = true),
                RubySyllable("書", "書", "书", "shū", "shū", AcousticTone.HIGH, isMasteredDemo = true)
            ))), clipId = "rev_beibunsyu_cmn"),
            english = "Give you a book",
            nuanceCanto = "Double-object flip: object FIRST (畀 + 書 + 你). 畀 (bì in Mandarin dictionaries; equiv. 给 gěi). Most HK speakers under ~50 say 你 as lei5 (n→l).",
            nuanceMando = "Surface sandhi: 给 gěi → géi (before 你), 一 yī → yì (before 本).",
            bridgeToMando = "Mandarin: 给你一本书 (person first).",
            bridgeToCanto = "Cantonese: 畀本書你 (object first)."
        ),
        ReviewCardItem(
            cardKey = "rev_zaubing", entryUid = "yue_zau2bing1", tag = "Café Essential",
            unlockEpisodeId = "ep_01",
            canto = ReviewCardSide("zh-HK", "zau2 bing1", "走冰", listOf(WordGroup(syllables = listOf(
                RubySyllable("走", citationReading = "zau2", tone = AcousticTone.RISE),
                RubySyllable("冰", citationReading = "bing1", tone = AcousticTone.HIGH)
            ))), clipId = "rev_zaubing_yue"),
            mando = ReviewCardSide("zh-CN", "qùbīng", "去冰", listOf(WordGroup(syllables = listOf(
                RubySyllable("去", citationReading = "qù", tone = AcousticTone.FALL),
                RubySyllable("冰", citationReading = "bīng", tone = AcousticTone.HIGH)
            ))), clipId = "rev_zaubing_cmn"),
            english = "No ice (hold the ice)",
            nuanceCanto = "走 (zau2) means \"hold / leave out\" in HK orders (走甜 zau2 tim4 no sugar, 走青 zau2 ceng1 no scallions) — NOT \"walk\"!",
            nuanceMando = "Use 去冰 (no ice) or 少冰 (less ice) across Mainland & Taiwan.",
            bridgeToMando = "Mandarin: 去冰 (qùbīng).",
            bridgeToCanto = "Cantonese: 走冰 (zau2 bing1)."
        ),
        ReviewCardItem(
            cardKey = "rev_siumaai", entryUid = "yue_siu1maai2", tag = "Changed Tone (變調)",
            unlockEpisodeId = "ep_03",
            canto = ReviewCardSide("zh-HK", "siu1 maai2", "燒賣", listOf(WordGroup(syllables = listOf(
                RubySyllable("燒", hanziSc = "烧", citationReading = "siu1", tone = AcousticTone.HIGH),
                RubySyllable("賣", hanziSc = "卖", citationReading = "maai6", surfaceReading = "maai2", tone = AcousticTone.RISE)
            ))), clipId = "rev_siumaai_yue"),
            mando = ReviewCardSide("zh-CN", "shāomài", "烧卖", listOf(WordGroup(syllables = listOf(
                RubySyllable("燒", "燒", "烧", "shāo", "shāo", AcousticTone.HIGH),
                RubySyllable("賣", "賣", "卖", "mài", "mài", AcousticTone.FALL)
            ))), clipId = "rev_siumaai_cmn"),
            english = "Siu mai (dumplings)",
            nuanceCanto = "Changed tone (變調): citation maai6 rises to maai2 in everyday speech!",
            nuanceMando = "Same characters, falling 4th tone mài in Mandarin.",
            bridgeToMando = "Mandarin: 烧卖 (shāomài).",
            bridgeToCanto = "Cantonese: 燒賣 (siu1 maai6*2)."
        ),
        ReviewCardItem(
            cardKey = "rev_saifan", entryUid = "yue_sai3fan6", tag = "False Friend",
            unlockEpisodeId = "ep_04",
            canto = ReviewCardSide("zh-HK", "sai3 fan6", "細份", listOf(WordGroup(syllables = listOf(
                RubySyllable("細", hanziSc = "细", citationReading = "sai3", tone = AcousticTone.MID),
                RubySyllable("份", citationReading = "fan6", tone = AcousticTone.LOW)
            ))), clipId = "rev_saifan_yue"),
            mando = ReviewCardSide("zh-CN", "xiǎofèn", "小份", listOf(WordGroup(syllables = listOf(
                RubySyllable("小", citationReading = "xiǎo", tone = AcousticTone.LOW),
                RubySyllable("份", citationReading = "fèn", tone = AcousticTone.FALL)
            ))), clipId = "rev_saifan_cmn"),
            english = "Small portion",
            nuanceCanto = "細 (sai3) means \"small\" in HK (細佬 little brother, 細份 small portion).",
            nuanceMando = "Mandarin uses 小 (xiǎo); 细 (xì) means \"thin / fine\".",
            bridgeToMando = "Mandarin: 小份 (xiǎofèn).",
            bridgeToCanto = "Cantonese: 細份 (sai3 fan6)."
        ),
        ReviewCardItem(
            cardKey = "rev_doze", entryUid = "yue_do1ze6", tag = "Social Split",
            unlockEpisodeId = "ep_05",
            canto = ReviewCardSide("zh-HK", "do1 ze6", "多謝", listOf(WordGroup(syllables = listOf(
                RubySyllable("多", citationReading = "do1", tone = AcousticTone.HIGH),
                RubySyllable("謝", hanziSc = "谢", citationReading = "ze6", tone = AcousticTone.LOW)
            ))), clipId = "rev_doze_yue"),
            mando = ReviewCardSide("zh-CN", "xièxie", "谢谢", listOf(WordGroup(syllables = listOf(
                RubySyllable("謝", "謝", "谢", "xiè", "xiè", AcousticTone.FALL),
                RubySyllable("謝", "謝", "谢", "xiè", "xie", AcousticTone.NEUTRAL)
            ))), clipId = "rev_doze_cmn"),
            english = "Thank you (for a gift, treat, or big favor)",
            nuanceCanto = "Use 多謝 for gifts, treats, and big favors — use 唔該 for service!",
            nuanceMando = "Mandarin uses 谢谢 across both gifts and everyday favors.",
            bridgeToMando = "Mandarin: 谢谢 (xièxie).",
            bridgeToCanto = "Cantonese splits 多謝 (gifts) vs 唔該 (service)."
        )
    )

    val shareCards: List<BridgeSharePayload> = listOf(
        BridgeSharePayload(
            lineLabel = "LINE 01 · MK", cantoText = "佢食緊嘢", cantoReading = "keoi5 · sik6 · gan2 · je5",
            cantoTextSc = "佢食紧嘢",
            mandoTextSc = "他在吃东西", mandoTextHant = "他在吃東西", mandoReading = "tā · zài · chī · dōngxi",
            shifts = listOf("他/她/它 (tā) → 佢 (keoi5) = he / she / it", "在 V (zài) → V 緊 (gan2) = doing", "東西 (dōngxi) → 嘢 (je5) = thing / stuff"), gloss = "“He / she is eating.”",
            shiftsSc = listOf("他/她/它 (tā) → 佢 (keoi5) = he / she / it", "在 V (zài) → V 紧 (gan2) = doing", "东西 (dōngxi) → 嘢 (je5) = thing / stuff"),
            // Both sides bundled: Cantonese side re-voiced with Pica (sc_hk_eat_yue); Mandarin side sc_hk_eat_cmn.
            cantoClipId = "sc_hk_eat_yue", mandoClipId = "sc_hk_eat_cmn"
        ),
        BridgeSharePayload(
            lineLabel = "LINE 01 · HK", cantoText = "畀本書你", cantoReading = "bei2 · bun2 · syu1 · nei5",
            cantoTextSc = "畀本书你",
            mandoTextSc = "给你一本书", mandoTextHant = "給你一本書", mandoReading = "géi · nǐ · yì · běn · shū",
            shifts = listOf("給 (gěi) → 畀 (bei2) = give", "Double-object flip", "gěi → géi (tone sandhi)"), gloss = "“Give you a book.”",
            shiftsSc = listOf("给 (gěi) → 畀 (bei2) = give", "Double-object flip", "gěi → géi (tone sandhi)"),
            // Cantonese side bundled (sc_hk_beibun_yue); Mandarin side reuses the bundled review-card clip
            // (identical lang/text/speaker: rev_beibunsyu_cmn).
            cantoClipId = "sc_hk_beibun_yue", mandoClipId = "rev_beibunsyu_cmn"
        ),
        BridgeSharePayload(
            lineLabel = "LINE 01 · CAFÉ", cantoText = "凍檸茶，走冰！", cantoReading = "dung3 · ling4 · caa4 · zau2 · bing1",
            cantoTextSc = "冻柠茶，走冰！",
            mandoTextSc = "冰柠檬茶，去冰！", mandoTextHant = "冰檸檬茶，去冰！", mandoReading = "bīng · níngméngchá · qùbīng",
            shifts = listOf("冰 (bīng) → 凍 (dung3) = cold / iced", "去冰 (qùbīng) → 走冰 (zau2 bing1) = no ice", "檸 (ning4 → ling4) = lemon"), gloss = "“Iced lemon tea, no ice!”",
            shiftsSc = listOf("冰 (bīng) → 冻 (dung3) = cold / iced", "去冰 (qùbīng) → 走冰 (zau2 bing1) = no ice", "柠 (ning4 → ling4) = lemon"),
            // Both sides bundled: Cantonese side re-voiced with Pica (sc_hk_tea_yue); Mandarin side sc_hk_tea_cmn.
            cantoClipId = "sc_hk_tea_yue", mandoClipId = "sc_hk_tea_cmn"
        ),
        BridgeSharePayload(
            lineLabel = "LINE 01 · BILL", cantoText = "埋單，唔該晒！", cantoReading = "maai4 · daan1 · m4 · goi1 · saai3",
            cantoTextSc = "埋单，唔该晒！",
            mandoTextSc = "买单，谢谢！", mandoTextHant = "買單，謝謝！", mandoReading = "mǎidān · xièxie",
            shifts = listOf("買單 (mǎidān) → 埋單 (maai4 daan1) = pay the bill", "唔該 (m4 goi1) = thanks (service)", "晒 (saai3) = completely (intensifier)"), gloss = "“Check please, thanks a lot!”",
            shiftsSc = listOf("买单 (mǎidān) → 埋单 (maai4 daan1) = pay the bill", "唔该 (m4 goi1) = thanks (service)", "晒 (saai3) = completely (intensifier)"),
            cantoClipId = "sc_hk_bill", mandoClipId = "sc_cn_bill"
        )
    )

    val allStamps: List<Pair<String, Pair<String, String>>> = listOf(
        "ep_01" to ("Tea House" to "茶"),
        "ep_02" to ("Invite" to "約"),
        "ep_03" to ("No Ice" to "冰"),
        "ep_04" to ("Night Walk" to "街"),
        "ep_05" to ("Line 1 Master" to "玉")
    )
}
