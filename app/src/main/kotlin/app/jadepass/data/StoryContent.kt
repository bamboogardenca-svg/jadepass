package app.jadepass.data

/**
 * Wave 3 pre-segmented Pocket Cinema graded reader stories (teen/adult tone, zero jieba guessing!)
 * and linguistics-audited X-Ray Character Lab entries (explicit Real Etymology vs Memory Hook badges).
 */
object StoryContent {

    val stories: List<PocketStory> = listOf(
        PocketStory(
            storyId = "story_rainy_tram",
            level = StoryLevel.L1,
            genre = "Slice of Life",
            titleEn = "Rain on the 11pm Tram",
            titleZh = "夜晚十一點電車",
            titleZhSc = "夜晚十一点电车",
            titleReading = "je6 maan5 sap6 jat1 dim2 din6 ce1",
            setting = "Wan Chai · HK",
            readTimeMin = 2,
            hook = "A sudden drizzle, a spare umbrella, and the quiet rhythm of Hong Kong's last tram east.",
            paragraphs = listOf(
                StoryParagraph(
                    paragraphId = "rt_1",
                    cantoGroups = listOf(
                        WordGroup("yue_gam1maan5", listOf(RubySyllable("今", citationReading = "gam1", tone = AcousticTone.HIGH), RubySyllable("晚", citationReading = "maan5", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("落", citationReading = "lok6", tone = AcousticTone.LOW, isCheckedTone = true), RubySyllable("雨", citationReading = "jyu5", tone = AcousticTone.RISE)), trailingPunctuation = "，"),
                        WordGroup(syllables = listOf(RubySyllable("電", hanziSc = "电", citationReading = "din6", tone = AcousticTone.LOW), RubySyllable("車", hanziSc = "车", citationReading = "ce1", tone = AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("好", citationReading = "hou2", tone = AcousticTone.RISE), RubySyllable("慢", citationReading = "maan6", tone = AcousticTone.LOW)), trailingPunctuation = "。")
                    ),
                    cantoTts = "今晚落雨，電車好慢。",
                    mandoGroups = listOf(
                        WordGroup("yue_gam1maan5", listOf(RubySyllable("今", citationReading = "jīn", tone = AcousticTone.HIGH), RubySyllable("晚", citationReading = "wǎn", tone = AcousticTone.LOW))),
                        WordGroup(syllables = listOf(RubySyllable("下", citationReading = "xià", tone = AcousticTone.FALL), RubySyllable("雨", citationReading = "yǔ", tone = AcousticTone.LOW)), trailingPunctuation = "，"),
                        WordGroup(syllables = listOf(RubySyllable("電", "電", "电", "diàn", "diàn", AcousticTone.FALL), RubySyllable("車", "車", "车", "chē", "chē", AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("很", citationReading = "hěn", tone = AcousticTone.LOW), RubySyllable("慢", citationReading = "màn", tone = AcousticTone.FALL)), trailingPunctuation = "。")
                    ),
                    mandoTts = "今晚下雨，电车很慢。",
                    english = "It's raining tonight, and the tram is moving slowly.",
                    bridgeNote = "Cantonese 落雨 (lok6 jyu5) = “to rain” ↔ Mandarin 下雨 (xiàyǔ) = “to rain”; 好慢 (hou2 maan6) = “very slow” ↔ 很慢 (hěn màn) = “very slow”",
                    cantoClipId = "story_rt_1_yue",
                    mandoClipId = "story_rt_1_cmn"
                ),
                StoryParagraph(
                    paragraphId = "rt_2",
                    speaker = "A-Mei",
                    cantoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("你", citationReading = "nei5", tone = AcousticTone.RISE))),
                        WordGroup("yue_mou5", listOf(RubySyllable("冇", citationReading = "mou5", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("帶", hanziSc = "带", citationReading = "daai3", tone = AcousticTone.MID), RubySyllable("遮", citationReading = "ze1", tone = AcousticTone.HIGH))),
                        WordGroup("yue_aa3", listOf(RubySyllable("呀", citationReading = "aa3", tone = AcousticTone.MID)), trailingPunctuation = "？")
                    ),
                    cantoTts = "你冇帶遮呀？要唔要一齊遮？",
                    mandoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("你", citationReading = "nǐ", tone = AcousticTone.LOW))),
                        WordGroup("yue_mou5", listOf(RubySyllable("沒", "沒", "没", "méi", "méi", AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("帶", "帶", "带", "dài", "dài", AcousticTone.FALL), RubySyllable("傘", "傘", "伞", "sǎn", "sǎn", AcousticTone.LOW))),
                        WordGroup(syllables = listOf(RubySyllable("嗎", "嗎", "吗", "ma", "ma", AcousticTone.NEUTRAL)), trailingPunctuation = "？")
                    ),
                    mandoTts = "你没带伞吗？一起打吧？",
                    english = "You didn't bring an umbrella? Want to share?",
                    bridgeNote = "Cantonese 冇 (mou5) = “not have” ↔ Mandarin 没 (méi) = “not have”; 遮 (ze1) = “umbrella” ↔ 伞 (sǎn) = “umbrella”",
                    cantoClipId = "story_rt_2_yue",
                    mandoClipId = "story_rt_2_cmn"
                ),
                StoryParagraph(
                    paragraphId = "rt_3",
                    speaker = "You",
                    cantoGroups = listOf(
                        WordGroup("yue_m4goi1", listOf(RubySyllable("唔", citationReading = "m4", tone = AcousticTone.LOW), RubySyllable("該", hanziSc = "该", citationReading = "goi1", tone = AcousticTone.HIGH)), trailingPunctuation = "，"),
                        WordGroup(syllables = listOf(RubySyllable("我", citationReading = "ngo5", tone = AcousticTone.RISE), RubySyllable("返", citationReading = "faan1", tone = AcousticTone.HIGH), RubySyllable("屋", citationReading = "uk1", tone = AcousticTone.HIGH, isCheckedTone = true), RubySyllable("企", citationReading = "kei5", surfaceReading = "kei2", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("好", citationReading = "hou2", tone = AcousticTone.RISE), RubySyllable("近", citationReading = "gan6", tone = AcousticTone.LOW)), trailingPunctuation = "！")
                    ),
                    cantoTts = "唔該，我返屋企好近！",
                    mandoGroups = listOf(
                        WordGroup("cmn_xie4xie5", listOf(RubySyllable("謝", "謝", "谢", "xiè", "xiè", AcousticTone.FALL), RubySyllable("謝", "謝", "谢", "xiè", "xie", AcousticTone.NEUTRAL)), trailingPunctuation = "，"),
                        WordGroup(syllables = listOf(RubySyllable("我", citationReading = "wǒ", tone = AcousticTone.LOW), RubySyllable("回", citationReading = "huí", tone = AcousticTone.RISE), RubySyllable("家", citationReading = "jiā", tone = AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("很", citationReading = "hěn", tone = AcousticTone.LOW), RubySyllable("近", citationReading = "jìn", tone = AcousticTone.FALL)), trailingPunctuation = "！")
                    ),
                    mandoTts = "谢谢，我回家很近！",
                    english = "Thanks — my place is really close!",
                    bridgeNote = "Cantonese 返屋企 (faan1 uk1 kei2) = “go home” ↔ Mandarin 回家 (huí jiā) = “go home”",
                    cantoClipId = "story_rt_3_yue",
                    mandoClipId = "story_rt_3_cmn"
                )
            )
        ),
        PocketStory(
            storyId = "story_night_photo",
            level = StoryLevel.L2,
            genre = "Urban Mystery",
            titleEn = "The Polaroid at Temple St.",
            titleZh = "廟街嘅舊相",
            titleZhSc = "庙街嘅旧相",
            titleReading = "miu6 gaai1 ge3 gau6 soeng2",
            setting = "Yau Ma Tei · 10:40 pm",
            readTimeMin = 3,
            hook = "Inside a secondhand cassette box, someone slipped a faded photo with tonight's date.",
            paragraphs = listOf(
                StoryParagraph(
                    paragraphId = "np_1",
                    cantoGroups = listOf(
                        WordGroup("yue_keoi5", listOf(RubySyllable("佢", citationReading = "keoi5", tone = AcousticTone.RISE))),
                        WordGroup("yue_hai2", listOf(RubySyllable("喺", citationReading = "hai2", tone = AcousticTone.RISE))),
                        WordGroup("yue_miu6gaai1", listOf(RubySyllable("廟", hanziSc = "庙", citationReading = "miu6", tone = AcousticTone.LOW), RubySyllable("街", citationReading = "gaai1", tone = AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("搵", citationReading = "wan2", tone = AcousticTone.RISE), RubySyllable("到", citationReading = "dou3", surfaceReading = "dou2", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("張", hanziSc = "张", citationReading = "zoeng1", tone = AcousticTone.HIGH), RubySyllable("舊", hanziSc = "旧", citationReading = "gau6", tone = AcousticTone.LOW), RubySyllable("相", citationReading = "soeng3", surfaceReading = "soeng2", tone = AcousticTone.RISE)), trailingPunctuation = "。")
                    ),
                    cantoTts = "佢喺廟街搵到張舊相。",
                    mandoGroups = listOf(
                        WordGroup("yue_keoi5", listOf(RubySyllable("他", citationReading = "tā", tone = AcousticTone.HIGH))),
                        WordGroup("yue_hai2", listOf(RubySyllable("在", citationReading = "zài", tone = AcousticTone.FALL))),
                        WordGroup("yue_miu6gaai1", listOf(RubySyllable("廟", "廟", "庙", "miào", "miào", AcousticTone.FALL), RubySyllable("街", citationReading = "jiē", tone = AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("找", citationReading = "zhǎo", tone = AcousticTone.LOW), RubySyllable("到", citationReading = "dào", tone = AcousticTone.FALL))),
                        WordGroup(syllables = listOf(RubySyllable("一", citationReading = "yī", surfaceReading = "yì", tone = AcousticTone.FALL), RubySyllable("張", "張", "张", "zhāng", "zhāng", AcousticTone.HIGH), RubySyllable("舊", "舊", "旧", "jiù", "jiù", AcousticTone.FALL), RubySyllable("照", citationReading = "zhào", tone = AcousticTone.FALL), RubySyllable("片", citationReading = "piàn", tone = AcousticTone.FALL)), trailingPunctuation = "。")
                    ),
                    mandoTts = "他在庙街找到一张旧照片。",
                    english = "They found an old photo on Temple Street.",
                    bridgeNote = "Cantonese 搵到 (wan2 dou2) = “found” ↔ Mandarin 找到 (zhǎo dào) = “found”; 張相 (zoeng1 soeng2) = “the photo” ↔ 一张照片 (yì zhāng zhàopiàn) = “a photo”; 佢 (keoi5) = “he/she/they” ↔ 他/她/它 (tā) = “he/she/it”",
                    cantoClipId = "story_np_1_yue",
                    mandoClipId = "story_np_1_cmn"
                ),
                StoryParagraph(
                    paragraphId = "np_2",
                    speaker = "Stall Owner",
                    cantoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("呢", citationReading = "ni1", tone = AcousticTone.HIGH), RubySyllable("張", hanziSc = "张", citationReading = "zoeng1", tone = AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("好", citationReading = "hou2", tone = AcousticTone.RISE))),
                        WordGroup("yue_peng4", listOf(RubySyllable("平", citationReading = "peng4", tone = AcousticTone.LOW)), trailingPunctuation = "，"),
                        WordGroup("yue_tai2", listOf(RubySyllable("睇", citationReading = "tai2", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("後", hanziSc = "后", citationReading = "hau6", tone = AcousticTone.LOW), RubySyllable("面", citationReading = "min6", tone = AcousticTone.LOW)), trailingPunctuation = "！")
                    ),
                    cantoTts = "呢張好平，睇後面！",
                    mandoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("這", "這", "这", "zhè", "zhè", AcousticTone.FALL), RubySyllable("張", "張", "张", "zhāng", "zhāng", AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("很", citationReading = "hěn", tone = AcousticTone.LOW))),
                        WordGroup("yue_peng4", listOf(RubySyllable("便", citationReading = "pián", tone = AcousticTone.RISE), RubySyllable("宜", citationReading = "yí", surfaceReading = "yi", tone = AcousticTone.NEUTRAL)), trailingPunctuation = "，"),
                        WordGroup("yue_tai2", listOf(RubySyllable("看", citationReading = "kàn", tone = AcousticTone.FALL))),
                        WordGroup(syllables = listOf(RubySyllable("後", "後", "后", "hòu", "hòu", AcousticTone.FALL), RubySyllable("面", citationReading = "miàn", surfaceReading = "mian", tone = AcousticTone.NEUTRAL)), trailingPunctuation = "！")
                    ),
                    mandoTts = "这张很便宜，看后面！",
                    english = "This one's cheap — look at the back!",
                    bridgeNote = "Cantonese 呢張 (ni1 zoeng1) = “this one” ↔ Mandarin 这张 (zhè zhāng) = “this one”; 睇 (tai2) = “look” ↔ 看 (kàn) = “look”; 平 (peng4) = “cheap” ↔ 便宜 (piányi) = “cheap”",
                    cantoClipId = "story_np_2_yue",
                    mandoClipId = "story_np_2_cmn"
                ),
                StoryParagraph(
                    paragraphId = "np_3",
                    cantoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("背", citationReading = "bui3", tone = AcousticTone.MID), RubySyllable("面", citationReading = "min6", tone = AcousticTone.LOW))),
                        WordGroup(syllables = listOf(RubySyllable("寫", hanziSc = "写", citationReading = "se2", tone = AcousticTone.RISE), RubySyllable("住", citationReading = "zyu6", tone = AcousticTone.LOW)), trailingPunctuation = "："),
                        WordGroup("yue_gam1maan5", listOf(RubySyllable("今", citationReading = "gam1", tone = AcousticTone.HIGH), RubySyllable("晚", citationReading = "maan5", tone = AcousticTone.RISE))),
                        WordGroup("yue_gin3", listOf(RubySyllable("見", hanziSc = "见", citationReading = "gin3", tone = AcousticTone.MID)), trailingPunctuation = "。")
                    ),
                    cantoTts = "背面寫住：今晚見。",
                    mandoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("背", citationReading = "bèi", tone = AcousticTone.FALL), RubySyllable("面", citationReading = "miàn", surfaceReading = "mian", tone = AcousticTone.NEUTRAL))),
                        WordGroup(syllables = listOf(RubySyllable("寫", "寫", "写", "xiě", "xiě", AcousticTone.LOW), RubySyllable("著", "著", "着", "zhe", "zhe", AcousticTone.NEUTRAL)), trailingPunctuation = "："),
                        WordGroup("yue_gam1maan5", listOf(RubySyllable("今", citationReading = "jīn", tone = AcousticTone.HIGH), RubySyllable("晚", citationReading = "wǎn", tone = AcousticTone.LOW))),
                        WordGroup("yue_gin3", listOf(RubySyllable("見", "見", "见", "jiàn", "jiàn", AcousticTone.FALL)), trailingPunctuation = "。")
                    ),
                    mandoTts = "背面写着：今晚见。",
                    english = "Written on the back: \"See you tonight.\"",
                    bridgeNote = "Cantonese 寫住 (se2 zyu6) = “is written” ↔ Mandarin 写着 (xiězhe) = “is written” — ongoing state!",
                    cantoClipId = "story_np_3_yue",
                    mandoClipId = "story_np_3_cmn"
                )
            )
        ),
        PocketStory(
            storyId = "story_last_ferry",
            level = StoryLevel.L3,
            genre = "Sci-Fi Micro",
            titleEn = "Two Cities on One Ferry",
            titleZh = "天星小輪兩邊",
            titleZhSc = "天星小轮两边",
            titleReading = "tin1 sing1 siu2 leon4 loeng5 bin1",
            setting = "Victoria Harbour · 11:28 pm",
            readTimeMin = 3,
            hook = "Halfway across the harbour, your phone switches between two signal towers — and two timelines.",
            paragraphs = listOf(
                StoryParagraph(
                    paragraphId = "lf_1",
                    cantoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("條", hanziSc = "条", citationReading = "tiu4", tone = AcousticTone.LOW), RubySyllable("船", citationReading = "syun4", tone = AcousticTone.LOW))),
                        WordGroup(syllables = listOf(RubySyllable("過", hanziSc = "过", citationReading = "gwo3", tone = AcousticTone.MID), RubySyllable("海", citationReading = "hoi2", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("嗰", citationReading = "go2", tone = AcousticTone.RISE), RubySyllable("陣", hanziSc = "阵", citationReading = "zan6", tone = AcousticTone.LOW)), trailingPunctuation = "，"),
                        WordGroup(syllables = listOf(RubySyllable("收", citationReading = "sau1", tone = AcousticTone.HIGH), RubySyllable("到", citationReading = "dou3", surfaceReading = "dou2", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("兩", hanziSc = "两", citationReading = "loeng5", tone = AcousticTone.RISE), RubySyllable("個", hanziSc = "个", citationReading = "go3", tone = AcousticTone.MID), RubySyllable("訊", hanziSc = "讯", citationReading = "seon3", tone = AcousticTone.MID), RubySyllable("息", citationReading = "sik1", tone = AcousticTone.HIGH, isCheckedTone = true)), trailingPunctuation = "。")
                    ),
                    cantoTts = "條船過海嗰陣，收到兩個訊息。",
                    mandoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("這", "這", "这", "zhè", "zhè", AcousticTone.FALL), RubySyllable("班", citationReading = "bān", tone = AcousticTone.HIGH), RubySyllable("船", citationReading = "chuán", tone = AcousticTone.RISE))),
                        WordGroup(syllables = listOf(RubySyllable("過", "過", "过", "guò", "guò", AcousticTone.FALL), RubySyllable("海", citationReading = "hǎi", tone = AcousticTone.LOW), RubySyllable("時", "時", "时", "shí", "shí", AcousticTone.RISE)), trailingPunctuation = "，"),
                        WordGroup(syllables = listOf(RubySyllable("收", citationReading = "shōu", tone = AcousticTone.HIGH), RubySyllable("到", citationReading = "dào", tone = AcousticTone.FALL))),
                        WordGroup(syllables = listOf(RubySyllable("兩", "兩", "两", "liǎng", "liǎng", AcousticTone.LOW), RubySyllable("條", "條", "条", "tiáo", "tiáo", AcousticTone.RISE), RubySyllable("消", citationReading = "xiāo", tone = AcousticTone.HIGH), RubySyllable("息", citationReading = "xī", surfaceReading = "xi", tone = AcousticTone.NEUTRAL)), trailingPunctuation = "。")
                    ),
                    mandoTts = "这班船过海时，收到两条消息。",
                    english = "As the ferry crossed the harbour, two messages arrived.",
                    bridgeNote = "Cantonese 嗰陣 (go2 zan6) = “when” ↔ Mandarin …时 (… shí) = “when”; 條船 (tiu4 syun4) = “the ferry” ↔ 这班船 (zhè bān chuán) = “this ferry”; 訊息 (seon3 sik1) = “message” ↔ 消息 (xiāoxi) = “message”",
                    cantoClipId = "story_lf_1_yue",
                    mandoClipId = "story_lf_1_cmn"
                ),
                StoryParagraph(
                    paragraphId = "lf_2",
                    speaker = "Future Wing",
                    cantoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("記", hanziSc = "记", citationReading = "gei3", tone = AcousticTone.MID), RubySyllable("住", citationReading = "zyu6", tone = AcousticTone.LOW))),
                        WordGroup("yue_do1ze6", listOf(RubySyllable("多", citationReading = "do1", tone = AcousticTone.HIGH), RubySyllable("謝", hanziSc = "谢", citationReading = "ze6", tone = AcousticTone.LOW))),
                        WordGroup(syllables = listOf(RubySyllable("聽", hanziSc = "听", citationReading = "ting1", tone = AcousticTone.HIGH), RubySyllable("日", citationReading = "jat6", tone = AcousticTone.LOW, isCheckedTone = true))),
                        WordGroup(syllables = listOf(RubySyllable("嘅", citationReading = "ge3", tone = AcousticTone.MID), RubySyllable("你", citationReading = "nei5", tone = AcousticTone.RISE)), trailingPunctuation = "。")
                    ),
                    cantoTts = "記住多謝聽日嘅你。",
                    mandoGroups = listOf(
                        WordGroup(syllables = listOf(RubySyllable("記", "記", "记", "jì", "jì", AcousticTone.FALL), RubySyllable("得", citationReading = "dé", surfaceReading = "de", tone = AcousticTone.NEUTRAL))),
                        WordGroup("yue_do1ze6", listOf(RubySyllable("謝", "謝", "谢", "xiè", "xiè", AcousticTone.FALL), RubySyllable("謝", "謝", "谢", "xiè", "xie", AcousticTone.NEUTRAL))),
                        WordGroup(syllables = listOf(RubySyllable("明", citationReading = "míng", tone = AcousticTone.RISE), RubySyllable("天", citationReading = "tiān", tone = AcousticTone.HIGH))),
                        WordGroup(syllables = listOf(RubySyllable("的", citationReading = "de", tone = AcousticTone.NEUTRAL), RubySyllable("你", citationReading = "nǐ", tone = AcousticTone.LOW)), trailingPunctuation = "。")
                    ),
                    mandoTts = "记得谢谢明天的你。",
                    english = "Remember to thank tomorrow's version of yourself.",
                    bridgeNote = "Cantonese 聽日 (ting1 jat6) = “tomorrow” ↔ Mandarin 明天 (míngtiān) = “tomorrow”; 嘅 (ge3) = “of / ’s” ↔ 的 (de) = “of / ’s”",
                    cantoClipId = "story_lf_2_yue",
                    mandoClipId = "story_lf_2_cmn"
                )
            )
        )
    )

    val xrayLabItems: List<XRayLabItem> = listOf(
        XRayLabItem(
            charId = "xray_wu4",
            glyphHk = "湖", glyphSc = "湖",
            jyutping = "wu4", pinyin = "hú",
            meaning = "lake",
            classification = "Phono-Semantic · 形聲字 (jing4 sing1 zi6)",
            isRealEtymology = true,
            leftComponent = "氵", leftRole = "Meaning: water (氵 = water radical)",
            rightComponent = "胡", rightRole = "Sound: hú / wu4",
            soundFamily = listOf("湖 lake (hú/wu4)", "糊 paste (hú/hù · wu4/wu2)", "蝴 butterfly (hú/wu4)", "葫 gourd (hú/wu4)"),
            strokeCountLabel = "12 strokes",
            strokeStandardNote = "Same stroke order in HK EDB & Mainland GB.",
            strokeOrderCue = "氵 (water, 3) → 古 gu2 (5) → 月 moon / ⺼ flesh (4)",
            deepNote = "Inside 胡 (wu4 / hú), the right side is historically ⺼ (flesh/ox dewlap), NOT 月 (moon). Note 芝麻糊 (zi1 maa4 wu4*2) uses changed tone wu4*2."
        ),
        XRayLabItem(
            charId = "xray_ming4",
            glyphHk = "明", glyphSc = "明",
            jyutping = "ming4", pinyin = "míng",
            meaning = "bright; tomorrow (明天 ming4 tin1)",
            classification = "Compound Ideograph · 會意字 (wui6 ji3 zi6)",
            isRealEtymology = true,
            leftComponent = "日 / 囧", leftRole = "Window (囧) / sun (日, jat6) light",
            rightComponent = "月", rightRole = "Moon (月, jyut6) light",
            soundFamily = listOf("明 bright (míng/ming4)", "盟 alliance (méng/mang4)", "萌 sprout (méng/mang4)"),
            strokeCountLabel = "8 strokes",
            strokeStandardNote = "HK & GB: top-down left box 日 (jat6, sun) first, then 月 (jyut6, moon).",
            strokeOrderCue = "日 (jat6, 4) → 月 (jyut6, 4)",
            deepNote = "Early oracle-bone forms depicted moonlight shining through a window (囧 window + 月 jyut6 moon), later standardized to 日 jat6 (sun) + 月 jyut6 (moon)."
        ),
        XRayLabItem(
            charId = "xray_cing2",
            glyphHk = "請", glyphSc = "请",
            jyutping = "ceng2 / cing2", pinyin = "qǐng",
            meaning = "treat / everyday please (ceng2) · formal (cing2)",
            classification = "Phono-Semantic · 形聲字 (jing4 sing1 zi6)",
            isRealEtymology = true,
            leftComponent = "言 / 讠", leftRole = "Meaning: speech (言 jin4 / 讠 simplified speech radical)",
            rightComponent = "青", rightRole = "Sound: qīng / cing1",
            soundFamily = listOf("請 please/treat (qǐng/ceng2·cing2)", "清 clear (qīng/cing1)", "晴 sunny (qíng/cing4)", "情 emotion (qíng/cing4)", "精 refined (jīng/zing1)"),
            strokeCountLabel = "15 (HK) · 10 (SC)",
            strokeStandardNote = "Trad HK writes full 言 (jin4, speech, 7 strokes); Simp CN uses 讠 (speech radical, 2 strokes).",
            strokeOrderCue = "言/讠 → 青 (cing1 / qīng: top horizontal lines, 丨 vertical, bottom 月 moon)",
            deepNote = "HK speakers use the colloquial reading 白讀 (baak6 duk6) ceng2 for both 'treat' & everyday 'please' (請坐 ceng2 co5, 'please sit'), and the literary reading 文讀 (man4 duk6) cing2 in formal compounds (請問 cing2 man6 'excuse me', 請假 cing2 gaa3 'ask for leave', 申請 san1 cing2 'apply')."
        ),
        XRayLabItem(
            charId = "xray_dung3",
            glyphHk = "凍", glyphSc = "冻",
            jyutping = "dung3", pinyin = "dòng",
            meaning = "iced / cold (HK) · freeze (CN)",
            classification = "Phono-Semantic · 形聲字 (jing4 sing1 zi6)",
            isRealEtymology = true,
            leftComponent = "冫", leftRole = "Meaning: ice (冫 = ice radical)",
            rightComponent = "東 / 东", rightRole = "Sound: dōng / dung1",
            soundFamily = listOf("凍 iced/freeze (dòng/dung3)", "東 east (dōng/dung1)", "棟 building CL (dòng/dung6)"),
            strokeCountLabel = "10 (HK) · 7 (SC)",
            strokeStandardNote = "HK uses traditional 東 (dung1, east) inside; CN uses simplified 东 (dung1, east).",
            strokeOrderCue = "冫 (ice radical, 2 strokes: dot, upward flick) → 東/东 (dung1, east)",
            deepNote = "Notice the ice radical 冫 (ice, 2 strokes: 冷 laang5 'cold', 冰 bing1 'ice', 凍 dung3 'freeze') — unlike water 氵 (water, 3 strokes: 湖 wu4 'lake', 海 hoi2 'sea', 汁 zap1 'juice')."
        ),
        XRayLabItem(
            charId = "xray_bei2",
            glyphHk = "畀", glyphSc = "畀",
            jyutping = "bei2", pinyin = "bì (equiv. give 給 / 给 gěi)",
            meaning = "give / let (Cantonese)",
            classification = "Visual Memory Hook + Cognate",
            isRealEtymology = false,
            leftComponent = "田 (top)", leftRole = "Visual: wrapped parcel (田 tin4 'field')",
            rightComponent = "丌 (bottom)", rightRole = "Visual: small table/legs",
            soundFamily = listOf("畀 give (bei2)", "鼻 nose (bei6; 自 zi6 'self' + 畀 bei2 'give')", "痹 numb (bei3)"),
            strokeCountLabel = "8 strokes",
            strokeStandardNote = "Standard Cantonese glyph — keep Traditional even in CN Simp view.",
            strokeOrderCue = "田 (tin4, 5 strokes) → 一, 丿, 丨 (3 strokes)",
            deepNote = "Memory Hook (not ancient origin): picture handing a square gift box (田 tin4, 'field') across a little stand (丌). Real origin: ancient verb meaning 'to bestow/grant' (preserved alive in Cantonese!). Note 比 (bei2, 'compare') is a homophone only — not the same phonetic series."
        ),
        XRayLabItem(
            charId = "xray_caa4",
            glyphHk = "茶", glyphSc = "茶",
            jyutping = "caa4", pinyin = "chá",
            meaning = "tea (iced lemon tea: 凍檸茶 dung3 ling4 caa4 / 冰柠檬茶 bing1 ling4 mung4 caa4)",
            classification = "Phono-Semantic · 形聲字 (jing4 sing1 zi6)",
            isRealEtymology = true,
            leftComponent = "艹 (top)", leftRole = "Meaning: plant / leaf (艹 'grass' radical, cou2)",
            rightComponent = "人 + 木 (bottom)", rightRole = "Abbrev. from 余 (jyu4) phonetic",
            soundFamily = listOf("茶 tea (chá/caa4)", "塗 smear (tú/tou4, hist.)", "餘 / 余 remainder (yú/jyu4)"),
            strokeCountLabel = "9 (HK/GB) · 10 (TW)",
            strokeStandardNote = "HK EDB & GB count 艹 (grass radical) as 3 strokes (9 total; TW Kangxi counts 10). Bottom 木 (muk6, wood): HK uses 亅 hook, GB uses 丨.",
            strokeOrderCue = "艹 (grass, 3) → 人 (jan4, 2) → 木/朩 (muk6, 4)",
            deepNote = "Historically derived from 荼 (tou4 / tú, bitter herb); the horizontal stroke was dropped in Tang dynasty times to form modern 茶 (caa4 / chá), the origin of English 'cha' AND 'tea' (via Min Nan!)."
        )
    )
}
