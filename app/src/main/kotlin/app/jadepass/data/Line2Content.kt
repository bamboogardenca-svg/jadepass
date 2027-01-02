package app.jadepass.data

/**
 * Line 2 — Guangzhou (廣州 · 老廣早茶): Episodes 06–10, 2 Pocket Cinema stories,
 * 6 False-Friends/Contrast Share Cards, 6 X-Ray families, and 8 gated FSRS-6 Review cards.
 *
 * Includes ALL Linguistics & UX review patches (嘩, 意思一樣叫法唔同, 叫蝦餃先↔先点虾饺,
 * 埋單 originated in Cantonese, 走辣 dedup, rev_daaptoi, rev_zaulaat, pre-assigned clipIds).
 */
object Line2Content {

    private fun syl(hk: String, r: String, tone: AcousticTone, sc: String = hk, surf: String = r, checked: Boolean = false) =
        RubySyllable(hk, hk, sc, r, surf, tone, isCheckedTone = checked)

    private fun simpleLine(textHk: String, textSc: String, reading: String, isMando: Boolean): List<WordGroup> =
        ToneLineParser.parseGroups(textHk, textSc, reading, isMando)

    val episodes: List<ChatEpisode> = listOf(
        ChatEpisode(
            episodeId = "ep_06", num = "06", title = "Yum Cha Table Grab", zhLabel = "搵位飲茶",
            zhLabelReading = "wan2 wai2 jam2 caa4",
            zhLabelSc = "搵位饮茶",
            sceneHeader = "Uncle Bo · Liwan · 9:15 am", senderName = "Uncle Bo", stampLabel = "Yum Cha",
            lineId = "line_gz", speakerId = "G1_uncle_bo", stampGlyph = "點",
            didYouKnow = DidYouKnowPill(
                "dyk_ep06",
                "Why dim sum is called 飲茶 (\"drink tea\")",
                "Tea came first — steamed snacks were created to pair with morning pots of pu-erh and jasmine (一盅兩件: one pot, two bites!). Sharing tables (搭檯, toi4 → toi2) is totally polite and normal.",
                "Culture"
            ),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = listOf(
                    WordGroup(syllables = listOf(syl("呢", "ni1", AcousticTone.HIGH), syl("度", "dou6", AcousticTone.LOW), syl("滿", "mun5", AcousticTone.RISE, sc = "满"), syl("晒", "saai3", AcousticTone.MID)), trailingPunctuation = "，"),
                    WordGroup(syllables = listOf(syl("搭", "daap3", AcousticTone.MID, checked = true), syl("檯", "toi4", AcousticTone.RISE, sc = "台", surf = "toi2"))),
                    WordGroup(syllables = listOf(syl("得", "dak1", AcousticTone.HIGH, checked = true), syl("唔", "m4", AcousticTone.LOW), syl("得", "dak1", AcousticTone.HIGH, checked = true)), trailingPunctuation = "？")
                ),
                turn1Tts = "呢度滿晒，搭檯得唔得？", turn1Reading = "ni1 dou6 mun5 saai3, daap3 toi2 dak1 m4 dak1?",
                turn1English = "It's full here — okay to share a table?",
                turn1Options = listOf(
                    ChatReplyOption("ok", "唔介意呀！", "唔介意呀！", "m4 gaai3 ji3 aa3!", "唔介意呀！", "Not at all!", true, "Warm & polite — m4 = not."),
                    ChatReplyOption("yes", "好呀，唔該晒！", "好呀，唔该晒！", "hou2 aa3, m4 goi1 saai3!", "好呀，唔該晒！", "Sure, thanks a lot!", true, "晒 (saai3) boosts warmth."),
                    ChatReplyOption("no", "我要走！", "我要走！", "ngo5 jiu3 zau2!", "我要走！", "I'm leaving!", false, "走 means \"leave\" in Cantonese — try accepting the shared seat!")
                ),
                turn2Groups = simpleLine("爽快！叫一籠蝦餃定燒賣先？", "爽快！叫一笼虾饺定烧卖先？", "song2 faai3! giu3 jat1 lung4 haa1 gaau2 ding6 siu1 maai2 sin1?", false),
                turn2Tts = "爽快！叫一籠蝦餃定燒賣先？", turn2Reading = "song2 faai3! giu3 jat1 lung4 haa1 gaau2 ding6 siu1 maai2 sin1?",
                turn2English = "Easygoing! Shrimp dumplings or siu mai first?",
                turn2Options = listOf(
                    ChatReplyOption("both", "兩籠都要！", "两笼都要！", "loeng5 lung4 dou1 jiu3!", "兩籠都要！", "Both steamers please!", true, "Classic yum cha energy."),
                    ChatReplyOption("hargow", "蝦餃先啦，唔該！", "虾饺先啦，唔该！", "haa1 gaau2 sin1 laa1, m4 goi1!", "蝦餃先啦，唔該！", "Shrimp dumplings first!", true, "Notice 先 sits at the END in Cantonese!")
                ),
                bridgeTurn1 = BridgePreview("这里坐满了，拼桌行吗？", "zhèlǐ zuò mǎn le, pīnzhuō xíng ma?", "Cantonese 搭檯 (daap3 toi2) = “share a table” ↔ Mandarin 拼桌 (pīnzhuō) = “share a table”", "zh-CN"),
                bridgeTurn2 = BridgePreview("爽快！先点一笼虾饺还是烧卖？", "shuǎngkuài! xiān diǎn yì lóng xiājiǎo háishi shāomài?", "Cantonese 叫…先 (giu3 … sin1) = “order … first” ↔ Mandarin 先点… (xiān diǎn …) = “first order …”", "zh-CN"),
                turn1SpeakerId = "G1_uncle_bo", turn2SpeakerId = "G1_uncle_bo",
                turn1ClipId = "ep06_t1_yue", turn2ClipId = "ep06_t2_yue",
                bridgeTurn1ClipId = "ep06_t1_cmn", bridgeTurn2ClipId = "ep06_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("這裡坐滿了，拼桌行嗎？", "这里坐满了，拼桌行吗？", "zhèlǐ zuò mǎn le, pīnzhuō xíng ma?", true),
                turn1Tts = "这里坐满了，拼桌行吗？", turn1Reading = "zhèlǐ zuò mǎn le, pīnzhuō xíng ma?",
                turn1English = "It's full here — okay to share a table?",
                turn1Options = listOf(
                    ChatReplyOption("ok", "沒關係，請坐！", "没关系，请坐！", "méi guānxi, qǐng zuò!", "没关系，请坐！", "No problem, please sit!", true, "Warm & welcoming."),
                    ChatReplyOption("yes", "好啊，不介意！", "好啊，不介意！", "hǎo a, bú jièyì!", "好啊，不介意！", "Sure, I don't mind!", true, "不 → bú before 4th-tone 介."),
                    ChatReplyOption("no", "我要走！", "我要走！", "wǒ yào zǒu!", "我要走！", "I'm leaving!", false, "Try inviting them to share the table!")
                ),
                turn2Groups = simpleLine("爽快！先點一籠蝦餃還是燒賣？", "爽快！先点一笼虾饺还是烧卖？", "shuǎngkuài! xiān diǎn yì lóng xiājiǎo háishi shāomài?", true),
                turn2Tts = "爽快！先点一笼虾饺还是烧卖？", turn2Reading = "shuǎngkuài! xiān diǎn yì lóng xiājiǎo háishi shāomài?",
                turn2English = "Easygoing! Shrimp dumplings or siu mai first?",
                turn2Options = listOf(
                    ChatReplyOption("both", "兩籠都要！", "两笼都要！", "liǎng lóng dōu yào!", "两笼都要！", "Both please!", true, "Classic morning dim sum!"),
                    ChatReplyOption("hargow", "先來蝦餃吧！", "先来虾饺吧！", "xiān lái xiājiǎo ba!", "先来虾饺吧！", "Shrimp dumplings first!", true, "先 sits BEFORE the verb in Mandarin.")
                ),
                bridgeTurn1 = BridgePreview("呢度滿晒，搭檯得唔得？", "ni1 dou6 mun5 saai3, daap3 toi2 dak1 m4 dak1?", "Mandarin 拼桌 (pīnzhuō) = “share a table” ↔ Cantonese 搭檯 (daap3 toi2) = “share a table”", "zh-HK"),
                bridgeTurn2 = BridgePreview("爽快！叫一籠蝦餃定燒賣先？", "song2 faai3! giu3 jat1 lung4 haa1 gaau2 ding6 siu1 maai2 sin1?", "Mandarin 先点… (xiān diǎn …) = “first order …” ↔ Cantonese 叫…先 (giu3 … sin1) = “order … first”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep06_t1_cmn", turn2ClipId = "ep06_t2_cmn",
                bridgeTurn1ClipId = "ep06_t1_yue", bridgeTurn2ClipId = "ep06_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_07", num = "07", title = "The Tea-Tapping Secret", zhLabel = "叩指禮",
            zhLabelReading = "kau3 zi2 lai5",
            zhLabelSc = "叩指礼",
            sceneHeader = "Uncle Bo · Teahouse · 9:28 am", senderName = "Uncle Bo", stampLabel = "Tea Tap",
            lineId = "line_gz", speakerId = "G1_uncle_bo", stampGlyph = "禮",
            didYouKnow = DidYouKnowPill(
                "dyk_ep07",
                "叩指禮 (kau3 zi2 lai5) — the silent two-finger bow",
                "Legend says Emperor Qianlong disguised himself and poured tea for his guard. Unable to kneel in public, the guard bent two fingers and tapped the table! Today: 2 fingers for peers, 5 for elders, 1 for juniors.",
                "Culture"
            ),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("飲杯普洱先啦，小心燙呀！", "饮杯普洱先啦，小心烫呀！", "jam2 bui1 pou2 nei2 sin1 laa1, siu2 sam1 tong3 aa3!", false),
                turn1Tts = "飲杯普洱先啦，小心燙呀！", turn1Reading = "jam2 bui1 pou2 nei2 sin1 laa1, siu2 sam1 tong3 aa3!",
                turn1English = "Have a cup of pu-erh first — careful, it's hot!",
                turn1Options = listOf(
                    ChatReplyOption("doze", "多謝波叔！", "多谢波叔！", "do1 ze6 bo1 suk1!", "多謝波叔！", "Thank you, Uncle Bo!", true, "Note: 普洱 is pou2 nei2 (colloq.) or pou2 ji5!"),
                    ChatReplyOption("tap", "輕輕叩兩下檯！", "轻轻叩两下台！", "hing1 hing1 kau3 loeng5 haa5 toi2!", "輕輕叩兩下檯！", "Tap fingers twice on the table!", true, "Authentic Cantonese silent thank-you (叩指禮)!"),
                    ChatReplyOption("bye", "再見！", "再见！", "zoi3 gin3!", "再見！", "Goodbye!", false, "You just got fresh tea — thank Uncle Bo first!")
                ),
                turn2Groups = simpleLine("嘩，你識叩檯呀？夠晒老廣！", "哗，你识叩台呀？够晒老广！", "waa3, nei5 sik1 kau3 toi2 aa3? gau3 saai3 lou5 gwong2!", false),
                turn2Tts = "嘩，你識叩檯呀？夠晒老廣！", turn2Reading = "waa3, nei5 sik1 kau3 toi2 aa3? gau3 saai3 lou5 gwong2!",
                turn2English = "Whoa, you know the finger tap? True Guangzhou local!",
                turn2Options = listOf(
                    ChatReplyOption("amei", "阿美教我㗎！", "阿美教我㗎！", "aa3 mei5 gaau3 ngo5 gaa3!", "阿美教我㗎！", "A-Mei taught me!", true, "㗎 (gaa3) adds warm explanatory flavor."),
                    ChatReplyOption("you", "跟住你學囉！", "跟住你学啰！", "gan1 zyu6 nei5 hok6 lo1!", "跟住你學囉！", "I'm learning from you!", true, "囉 (lo1) sounds friendly and playful.")
                ),
                bridgeTurn1 = BridgePreview("先喝杯普洱吧，小心烫！", "xiān hē bēi pǔ'ěr ba, xiǎoxīn tàng!", "Cantonese 飲 (jam2) = “drink” ↔ Mandarin 喝 (hē) = “drink”; 燙 (tong3) = “scalding” ↔ 烫 (tàng) = “scalding”", "zh-CN"),
                bridgeTurn2 = BridgePreview("哇，你懂叩指礼啊？真地道！", "wa, nǐ dǒng kòuzhílǐ a? zhēn dìdao!", "Cantonese 識 (sik1) = “know how to” ↔ Mandarin 懂 (dǒng) = “understand”; 夠晒老廣 (gau3 saai3 lou5 gwong2) = “so local!” ↔ 真地道 (zhēn dìdao) = “so authentic!”", "zh-CN"),
                turn1SpeakerId = "G1_uncle_bo", turn2SpeakerId = "G1_uncle_bo",
                turn1ClipId = "ep07_t1_yue", turn2ClipId = "ep07_t2_yue",
                bridgeTurn1ClipId = "ep07_t1_cmn", bridgeTurn2ClipId = "ep07_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("先喝杯普洱吧，小心燙！", "先喝杯普洱吧，小心烫！", "xiān hē bēi pǔ'ěr ba, xiǎoxīn tàng!", true),
                turn1Tts = "先喝杯普洱吧，小心烫！", turn1Reading = "xiān hē bēi pǔ'ěr ba, xiǎoxīn tàng!",
                turn1English = "Have a cup of pu-erh first — careful, it's hot!",
                turn1Options = listOf(
                    ChatReplyOption("doze", "謝謝波叔！", "谢谢波叔！", "xièxie bōshū!", "谢谢波叔！", "Thank you, Uncle Bo!", true, "Warm & respectful."),
                    ChatReplyOption("tap", "輕敲兩下桌面！", "轻敲两下桌面！", "qīng qiāo liǎng xià zhuōmiàn!", "轻敲两下桌面！", "Tap the table twice!", true, "叩指礼 (kòu zhí lǐ — 3+3 sandhi!)."),
                    ChatReplyOption("bye", "再見！", "再见！", "zàijiàn!", "再见！", "Goodbye!", false, "Try thanking Uncle Bo first!")
                ),
                turn2Groups = simpleLine("哇，你懂叩指禮啊？真地道！", "哇，你懂叩指礼啊？真地道！", "wa, nǐ dǒng kòuzhílǐ a? zhēn dìdao!", true),
                turn2Tts = "哇，你懂叩指礼啊？真地道！", turn2Reading = "wa, nǐ dǒng kòuzhílǐ a? zhēn dìdao!",
                turn2English = "Whoa, you know the finger tap? So authentic!",
                turn2Options = listOf(
                    ChatReplyOption("amei", "阿美教我的！", "阿美教我的！", "Āměi jiāo wǒ de!", "阿美教我的！", "A-Mei taught me!", true, "Great casual reply."),
                    ChatReplyOption("you", "跟您學的！", "跟您学的！", "gēn nín xué de!", "跟您学的！", "Learned it from you!", true, "Respectful 您!")
                ),
                bridgeTurn1 = BridgePreview("飲杯普洱先啦，小心燙呀！", "jam2 bui1 pou2 nei2 sin1 laa1, siu2 sam1 tong3 aa3!", "Mandarin 喝 (hē) = “drink” ↔ Cantonese 飲 (jam2) = “drink”; 先… (xiān …) = “first …” ↔ …先 (… sin1) = “… first”", "zh-HK"),
                bridgeTurn2 = BridgePreview("嘩，你識叩檯呀？夠晒老廣！", "waa3, nei5 sik1 kau3 toi2 aa3? gau3 saai3 lou5 gwong2!", "Mandarin 懂 (dǒng) = “understand” ↔ Cantonese 識 (sik1) = “know how to”; 哇 (wa) = “wow!” ↔ 嘩 (waa3) = “wow!”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep07_t1_cmn", turn2ClipId = "ep07_t2_cmn",
                bridgeTurn1ClipId = "ep07_t1_yue", bridgeTurn2ClipId = "ep07_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_08", num = "08", title = "HK vs GZ Word Swap", zhLabel = "叫法唔同",
            zhLabelReading = "giu3 faat3 m4 tung4",
            sceneHeader = "A-Mei · Shangxiajiu · 11:05 am", senderName = "A-Mei", stampLabel = "Arcade",
            lineId = "line_gz", speakerId = "A2_female_news", stampGlyph = "騎",
            didYouKnow = DidYouKnowPill(
                "dyk_ep08",
                "Same Cantonese, different everyday nouns",
                "Hong Kong loves English-inspired gems like 巴士 (bus) and 士多 (store). Guangzhou shares core Cantonese yet blends in Mainland nouns like 冰箱 (vs HK 雪櫃) and 小賣部 (vs HK 士多)!",
                "Culture"
            ),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("廣州嘅騎樓好靚呀，我哋搵間小賣部買水？", "广州嘅骑楼好靓呀，我哋搵间小卖部买水？", "gwong2 zau1 ge3 ke4 lau4 hou2 leng3 aa3, ngo5 dei6 wan2 gaan1 siu2 maai6 bou6 maai5 seoi2?", false),
                turn1Tts = "廣州嘅騎樓好靚呀，我哋搵間小賣部買水？", turn1Reading = "gwong2 zau1 ge3 ke4 lau4 hou2 leng3 aa3, ngo5 dei6 wan2 gaan1 siu2 maai6 bou6 maai5 seoi2?",
                turn1English = "Guangzhou's arcades are gorgeous — find a shop for water?",
                turn1Options = listOf(
                    ChatReplyOption("ac", "好呀，入去涼冷氣！", "好呀，入去凉冷气！", "hou2 aa3, jap6 heoi3 loeng4 laang5 hei3!", "好呀，入去涼冷氣！", "Yes, cool off in the AC!", true, "Classic humid-summer survival line."),
                    ChatReplyOption("swap", "香港叫士多，廣州仲叫小賣部！", "香港叫士多，广州仲叫小卖部！", "hoeng1 gong2 giu3 si6 do1, gwong2 zau1 zung6 giu3 siu2 maai6 bou6!", "香港叫士多，廣州仲叫小賣部！", "HK says 士多, GZ also says 小賣部!", true, "You spotted the HK vs GZ swap!"),
                    ChatReplyOption("swim", "我唔識游水。", "我唔识游水。", "ngo5 m4 sik1 jau4 seoi2.", "我唔識游水。", "I can't swim.", false, "買水 means buy water, not swimming!")
                ),
                turn2Groups = simpleLine("係呀！好似雪櫃同冰箱，意思一樣，叫法唔同！", "系呀！好似雪柜同冰箱，意思一样，叫法唔同！", "hai6 aa3! hou2 ci5 syut3 gwai6 tung4 bing1 soeng1, ji3 si1 jat1 joeng6, giu3 faat3 m4 tung4!", false),
                turn2Tts = "係呀！好似雪櫃同冰箱，意思一樣，叫法唔同！", turn2Reading = "hai6 aa3! hou2 ci5 syut3 gwai6 tung4 bing1 soeng1, ji3 si1 jat1 joeng6, giu3 faat3 m4 tung4!",
                turn2English = "Right! Like 雪櫃 and 冰箱 — same meaning, different words!",
                turn2Options = listOf(
                    ChatReplyOption("fun", "真係好過癮！", "真系好过瘾！", "zan1 hai6 hou2 gwo3 jan5!", "真係好過癮！", "That's genuinely fun!", true, "過癮 (gwo3 jan5) = awesome/satisfying!"),
                    ChatReplyOption("more", "下次再搵多啲！", "下次再搵多啲！", "haa6 ci3 zoi3 wan2 do1 di1!", "下次再搵多啲！", "Let's spot more next time!", true, "Great use of 搵 (wan2)!")
                ),
                bridgeTurn1 = BridgePreview("广州的骑楼好漂亮，我们找间小卖部买水？", "Guǎngzhōu de qílóu hǎo piàoliang, wǒmen zhǎo jiān xiǎomàibù mǎi shuǐ?", "Cantonese 搵 (wan2) = “find” ↔ Mandarin 找 (zhǎo) = “find”; 靚 (leng3) = “pretty” ↔ 漂亮 (piàoliang) = “pretty”; 士多 (si6 do1) = “corner shop” ↔ 小卖部 (xiǎomàibù) = “corner shop”", "zh-CN"),
                bridgeTurn2 = BridgePreview("对啊！就像雪柜和冰箱，意思一样说法不同！", "duì a! jiù xiàng xuěguì hé bīngxiāng, yìsi yíyàng shuōfǎ bùtóng!", "Cantonese 雪櫃 (syut3 gwai6) = “fridge” ↔ Mandarin 冰箱 (bīngxiāng) = “fridge”", "zh-CN"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep08_t1_yue", turn2ClipId = "ep08_t2_yue",
                bridgeTurn1ClipId = "ep08_t1_cmn", bridgeTurn2ClipId = "ep08_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("廣州的騎樓好漂亮，我們找間小賣部買水？", "广州的骑楼好漂亮，我们找间小卖部买水？", "Guǎngzhōu de qílóu hǎo piàoliang, wǒmen zhǎo jiān xiǎomàibù mǎi shuǐ?", true),
                turn1Tts = "广州的骑楼好漂亮，我们找间小卖部买水？", turn1Reading = "Guǎngzhōu de qílóu hǎo piàoliang, wǒmen zhǎo jiān xiǎomàibù mǎi shuǐ?",
                turn1English = "Guangzhou's arcades are gorgeous — find a shop for water?",
                turn1Options = listOf(
                    ChatReplyOption("ac", "好呀，吹吹空調！", "好呀，吹吹空调！", "hǎo ya, chuīchui kōngtiáo!", "好呀，吹吹空调！", "Yes, let's enjoy the AC!", true, "Natural Mainland phrasing."),
                    ChatReplyOption("swap", "香港叫士多對吧？", "香港叫士多对吧？", "Xiānggǎng jiào shìduō duì ba?", "香港叫士多对吧？", "HK calls it si do, right?", true, "Great regional catch!"),
                    ChatReplyOption("swim", "我不會游泳。", "我不会游泳。", "wǒ búhuì yóuyǒng.", "我不会游泳。", "I can't swim.", false, "买水 = buy water, not swimming!")
                ),
                turn2Groups = simpleLine("對啊！就像雪櫃和冰箱，意思一樣說法不同！", "对啊！就像雪柜和冰箱，意思一样说法不同！", "duì a! jiù xiàng xuěguì hé bīngxiāng, yìsi yíyàng shuōfǎ bùtóng!", true),
                turn2Tts = "对啊！就像雪柜和冰箱，意思一样说法不同！", turn2Reading = "duì a! jiù xiàng xuěguì hé bīngxiāng, yìsi yíyàng shuōfǎ bùtóng!",
                turn2English = "Right! Like 雪櫃 and 冰箱 — same meaning, different words!",
                turn2Options = listOf(
                    ChatReplyOption("fun", "真有意思！", "真有意思！", "zhēn yǒuyìsi!", "真有意思！", "So interesting!", true, "Cantonese says 好過癮!"),
                    ChatReplyOption("more", "下次再多發現幾個！", "下次再多发现几个！", "xiàcì zài duō fāxiàn jǐ gè!", "下次再多发现几个！", "Let's spot more next time!", true, "Keep spotting regional gems.")
                ),
                bridgeTurn1 = BridgePreview("廣州嘅騎樓好靚呀，我哋搵間小賣部買水？", "gwong2 zau1 ge3 ke4 lau4 hou2 leng3 aa3, ngo5 dei6 wan2 gaan1 siu2 maai6 bou6 maai5 seoi2?", "Mandarin 找 (zhǎo) = “find” ↔ Cantonese 搵 (wan2) = “find”; 骑楼 (qílóu) = “arcade building” ↔ 騎樓 (ke4 lau4) = “arcade building”", "zh-HK"),
                bridgeTurn2 = BridgePreview("係呀！好似雪櫃同冰箱，意思一樣，叫法唔同！", "hai6 aa3! hou2 ci5 syut3 gwai6 tung4 bing1 soeng1, ji3 si1 jat1 joeng6, giu3 faat3 m4 tung4!", "Mandarin 冰箱 (bīngxiāng) = “fridge” ↔ Cantonese 雪櫃 (syut3 gwai6) = “fridge”", "zh-HK"),
                turn1SpeakerId = "M1_approved", turn2SpeakerId = "M1_approved",
                turn1ClipId = "ep08_t1_cmn", turn2ClipId = "ep08_t2_cmn",
                bridgeTurn1ClipId = "ep08_t1_yue", bridgeTurn2ClipId = "ep08_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_09", num = "09", title = "Street Food Bargaining", zhLabel = "平少少啦",
            zhLabelReading = "peng4 siu2 siu2 laa1",
            sceneHeader = "Stall Owner · Shangxiajiu · 12:20 pm", senderName = "Stall Owner", stampLabel = "Market",
            lineId = "line_gz", speakerId = "A1_male_clear", stampGlyph = "平",
            didYouKnow = DidYouKnowPill(
                "dyk_ep09",
                "走 = \"hold it!\" on street food orders",
                "In Cantonese, 走 before a food word means \"leave it off\" — never running! 走冰 (no ice), 走甜 (no sugar), 走辣 (no chili), 走蔥 (no scallions). And listen for 廿蚊 (jaa6 man1) = 20 bucks!",
                "Linguistics"
            ),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("呢碟蘿蔔糕新鮮煎好，廿蚊一份！", "呢碟萝卜糕新鲜煎好，廿蚊一份！", "ni1 dip2 lo4 baak6 gou1 san1 sin1 zin1 hou2, jaa6 man1 jat1 fan6!", false),
                turn1Tts = "呢碟蘿蔔糕新鮮煎好，廿蚊一份！", turn1Reading = "ni1 dip2 lo4 baak6 gou1 san1 sin1 zin1 hou2, jaa6 man1 jat1 fan6!",
                turn1English = "Freshly pan-fried radish cake — twenty bucks a plate!",
                turn1Options = listOf(
                    ChatReplyOption("deal", "可唔可以平少少呀？", "可唔可以平少少呀？", "ho2 m4 ho2 ji5 peng4 siu2 siu2 aa3?", "可唔可以平少少呀？", "Any chance of a small discount?", true, "Friendly classic! 平 = peng4 (NOT ping4)."),
                    ChatReplyOption("spicy", "要一份，唔該！走辣！", "要一份，唔该！走辣！", "jiu3 jat1 fan6, m4 goi1! zau2 laat6!", "要一份，唔該！走辣！", "One plate please — no chili!", true, "走辣 (zau2 laat6) = hold the chili!"),
                    ChatReplyOption("drink", "我要凍飲！", "我要冻饮！", "ngo5 jiu3 dung3 jam2!", "我要凍飲！", "I want an iced drink!", false, "This stall sells radish cake — ask for a plate or discount!")
                ),
                turn2Groups = simpleLine("算你十八蚊啦！多謝幫襯！", "算你十八蚊啦！多谢帮衬！", "syun3 nei5 sap6 baat3 man1 laa1! do1 ze6 bong1 can3!", false),
                turn2Tts = "算你十八蚊啦！多謝幫襯！", turn2Reading = "syun3 nei5 sap6 baat3 man1 laa1! do1 ze6 bong1 can3!",
                turn2English = "Let's call it eighteen! Thanks for stopping by!",
                turn2Options = listOf(
                    ChatReplyOption("yummy", "多謝晒，好食呀！", "多谢晒，好食呀！", "do1 ze6 saai3, hou2 sik6 aa3!", "多謝晒，好食呀！", "Thanks so much, delicious!", true, "Everyday natural Cantonese: 好食呀!"),
                    ChatReplyOption("again", "唔該，下次再嚟！", "唔该，下次再嚟！", "m4 goi1, haa6 ci3 zoi3 lai4!", "唔該，下次再嚟！", "Thanks — I'll be back!", true, "Warm neighborhood sign-off.")
                ),
                bridgeTurn1 = BridgePreview("这盘萝卜糕刚煎好，二十块一份！", "zhè pán luóbogāo gāng jiān hǎo, èrshí kuài yí fèn!", "Cantonese 廿蚊 (jaa6 man1) = “20 dollars” ↔ Mandarin 二十块 (èrshí kuài) = “20 yuan”; 蘿蔔糕 (lo4 baak6 gou1) = “radish cake” ↔ 萝卜糕 (luóbogāo) = “radish cake”", "zh-CN"),
                bridgeTurn2 = BridgePreview("行，算你十八块吧，拿好啊！", "xíng, suàn nǐ shíbā kuài ba, ná hǎo a!", "Cantonese 多謝幫襯 (do1 ze6 bong1 can3) = “thanks for coming” ↔ Mandarin 拿好 (ná hǎo) = “here you go”", "zh-CN"),
                turn1SpeakerId = "A1_male_clear", turn2SpeakerId = "A1_male_clear",
                turn1ClipId = "ep09_t1_yue", turn2ClipId = "ep09_t2_yue",
                bridgeTurn1ClipId = "ep09_t1_cmn", bridgeTurn2ClipId = "ep09_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("這盤蘿蔔糕剛煎好，二十塊一份！", "这盘萝卜糕刚煎好，二十块一份！", "zhè pán luóbogāo gāng jiān hǎo, èrshí kuài yí fèn!", true),
                turn1Tts = "这盘萝卜糕刚煎好，二十块一份！", turn1Reading = "zhè pán luóbogāo gāng jiān hǎo, èrshí kuài yí fèn!",
                turn1English = "Freshly pan-fried radish cake — twenty yuan a plate!",
                turn1Options = listOf(
                    ChatReplyOption("deal", "能便宜一點嗎？", "能便宜一点吗？", "néng piányi yìdiǎn ma?", "能便宜一点吗？", "Could it be a bit cheaper?", true, "便宜 = piányi (NOT biànyí)."),
                    ChatReplyOption("spicy", "來一份，不要辣！", "来一份，不要辣！", "lái yí fèn, búyào là!", "来一份，不要辣！", "One plate — no chili!", true, "Cantonese calls 不要辣 → 走辣!"),
                    ChatReplyOption("drink", "我要冰飲料！", "我要冰饮料！", "wǒ yào bīng yǐnliào!", "我要冰饮料！", "I want an iced drink!", false, "Try ordering the radish cake!")
                ),
                turn2Groups = simpleLine("行，算你十八塊吧，拿好啊！", "行，算你十八块吧，拿好啊！", "xíng, suàn nǐ shíbā kuài ba, ná hǎo a!", true),
                turn2Tts = "行，算你十八块吧，拿好啊！", turn2Reading = "xíng, suàn nǐ shíbā kuài ba, ná hǎo a!",
                turn2English = "Deal, let's call it eighteen — here you go!",
                turn2Options = listOf(
                    ChatReplyOption("yummy", "謝謝，真好吃！", "谢谢，真好吃！", "xièxie, zhēn hǎochī!", "谢谢，真好吃！", "Thanks, so tasty!", true, "Warm foodie reply."),
                    ChatReplyOption("again", "下次再來！", "下次再来！", "xiàcì zài lái!", "下次再来！", "I'll come back next time!", true, "Friendly neighborhood vibe.")
                ),
                bridgeTurn1 = BridgePreview("呢碟蘿蔔糕新鮮煎好，廿蚊一份！", "ni1 dip2 lo4 baak6 gou1 san1 sin1 zin1 hou2, jaa6 man1 jat1 fan6!", "Mandarin 二十块 (èrshí kuài) = “20 yuan” ↔ Cantonese 廿蚊 (jaa6 man1) = “20 dollars”; 一份 (yí fèn) = “one portion” ↔ 一碟 (jat1 dip2) = “one plate”", "zh-HK"),
                bridgeTurn2 = BridgePreview("算你十八蚊啦！多謝幫襯！", "syun3 nei5 sap6 baat3 man1 laa1! do1 ze6 bong1 can3!", "Mandarin 拿好 (ná hǎo) = “here you go” ↔ Cantonese 多謝幫襯 (do1 ze6 bong1 can3) = “thanks for coming”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep09_t1_cmn", turn2ClipId = "ep09_t2_cmn",
                bridgeTurn1ClipId = "ep09_t1_yue", bridgeTurn2ClipId = "ep09_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_10", num = "10", title = "Last Pot & See You", zhLabel = "埋單定結賬",
            zhLabelReading = "maai4 daan1 ding6 git3 zoeng3",
            zhLabelSc = "埋单定结账",
            sceneHeader = "Uncle Bo · Liwan · 1:40 pm", senderName = "Uncle Bo", stampLabel = "GZ Pass",
            lineId = "line_gz", speakerId = "G1_uncle_bo", stampGlyph = "茶",
            didYouKnow = DidYouKnowPill(
                "dyk_ep10",
                "How 埋單 (maai4 daan1) traveled from Cantonese to all of China",
                "埋單 (maai4 daan1, \"tally the bill\") originated in Cantonese (HK & Guangzhou) and spread nationwide into Mandarin as 买单 (mǎidān), right alongside 结账 (jiézhàng)! Next stop: Line 3 Beijing (Mandarin-first with Cantonese Bridge!).",
                "Culture"
            ),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("食飽未呀？喺廣州同香港，叫埋單或者結賬都得！", "食饱未呀？喺广州同香港，叫埋单或者结账都得！", "sik6 baau2 mei6 aa3? hai2 gwong2 zau1 tung4 hoeng1 gong2, giu3 maai4 daan1 waak6 ze2 git3 zoeng3 dou1 dak1!", false),
                turn1Tts = "食飽未呀？喺廣州同香港，叫埋單或者結賬都得！", turn1Reading = "sik6 baau2 mei6 aa3? hai2 gwong2 zau1 tung4 hoeng1 gong2, giu3 maai4 daan1 waak6 ze2 git3 zoeng3 dou1 dak1!",
                turn1English = "Full yet? In HK it's mostly 埋單; in GZ both 埋單 & 結賬 work!",
                turn1Options = listOf(
                    ChatReplyOption("full", "飽到行唔郁喇！", "饱到行唔郁喇！", "baau2 dou3 haang4 m4 juk1 laa3!", "飽到行唔郁喇！", "So full I can't even walk!", true, "Peak idiomatic Cantonese!"),
                    ChatReplyOption("bill", "結賬，唔該！今日好開心！", "结账，唔该！今日好开心！", "git3 zoeng3, m4 goi1! gam1 jat6 hou2 hoi1 sam1!", "結賬，唔該！今日好開心！", "Check please! Today was so fun!", true, "Natural & appreciative."),
                    ChatReplyOption("hungry", "我未肚餓。", "我未肚饿。", "ngo5 mei6 tou5 ngo6.", "我未肚餓。", "I'm not hungry yet.", false, "You just finished yum cha — say you're full or ask for the bill!")
                ),
                turn2Groups = simpleLine("下站去北京？記得帶厚衫呀！", "下站去北京？记得带厚衫呀！", "haa6 zaam6 heoi3 bak1 ging1? gei3 dak1 daai3 hau5 saam1 aa3!", false),
                turn2Tts = "下站去北京？記得帶厚衫呀！", turn2Reading = "haa6 zaam6 heoi3 bak1 ging1? gei3 dak1 daai3 hau5 saam1 aa3!",
                turn2English = "Next stop Beijing? Remember a thick jacket!",
                turn2Options = listOf(
                    ChatReplyOption("bye", "好呀，下次見！", "好呀，下次见！", "hou2 aa3, haa6 ci3 gin3!", "好呀，下次見！", "Will do, see you next time!", true, "Line 2 complete!"),
                    ChatReplyOption("return", "一定會返嚟飲茶！", "一定会返嚟饮茶！", "jat1 ding6 wui5 faan1 lai4 jam2 caa4!", "一定會返嚟飲茶！", "I'll definitely come back for yum cha!", true, "See you in Line 3 Beijing!")
                ),
                bridgeTurn1 = BridgePreview("吃饱了吗？在广州和香港说买单或结账都行！", "chī bǎo le ma? zài Guǎngzhōu hé Xiānggǎng shuō mǎidān huò jiézhàng dōu xíng!", "Cantonese 埋單 (maai4 daan1) = “pay the bill” ↔ Mandarin 买单 (mǎidān) = “pay the bill” — from Cantonese!", "zh-CN"),
                bridgeTurn2 = BridgePreview("下一站去北京？记得带厚衣服啊！", "xià yí zhàn qù Běijīng? jìde dài hòu yīfu a!", "Cantonese 厚衫 (hau5 saam1) = “thick coat” ↔ Mandarin 厚衣服 (hòu yīfu) = “thick clothes”", "zh-CN"),
                turn1SpeakerId = "G1_uncle_bo", turn2SpeakerId = "G1_uncle_bo",
                turn1ClipId = "ep10_t1_yue", turn2ClipId = "ep10_t2_yue",
                bridgeTurn1ClipId = "ep10_t1_cmn", bridgeTurn2ClipId = "ep10_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("吃飽了嗎？在廣州和香港說買單或結賬都行！", "吃饱了吗？在广州和香港说买单或结账都行！", "chī bǎo le ma? zài Guǎngzhōu hé Xiānggǎng shuō mǎidān huò jiézhàng dōu xíng!", true),
                turn1Tts = "吃饱了吗？在广州和香港说买单或结账都行！", turn1Reading = "chī bǎo le ma? zài Guǎngzhōu hé Xiānggǎng shuō mǎidān huò jiézhàng dōu xíng!",
                turn1English = "Full yet? In Guangzhou & HK, 买单 or 结账 both work!",
                turn1Options = listOf(
                    ChatReplyOption("full", "飽到走不動了！", "饱到走不动了！", "bǎo dào zǒubúdòng le!", "饱到走不动了！", "Too full to move!", true, "Mirrors Cantonese 飽到行唔郁喇!"),
                    ChatReplyOption("bill", "結賬，謝謝！", "结账，谢谢！", "jiézhàng, xièxie!", "结账，谢谢！", "Check please, thanks!", true, "Classic close."),
                    ChatReplyOption("hungry", "我還不餓。", "我还不饿。", "wǒ hái bú è.", "我还不饿。", "I'm not hungry yet.", false, "You just finished a whole dim sum meal!")
                ),
                turn2Groups = simpleLine("下一站去北京？記得帶厚衣服啊！", "下一站去北京？记得带厚衣服啊！", "xià yí zhàn qù Běijīng? jìde dài hòu yīfu a!", true),
                turn2Tts = "下一站去北京？记得带厚衣服啊！", turn2Reading = "xià yí zhàn qù Běijīng? jìde dài hòu yīfu a!",
                turn2English = "Next stop Beijing? Remember a thick jacket!",
                turn2Options = listOf(
                    ChatReplyOption("bye", "好的，下次見！", "好的，下次见！", "hǎo de, xiàcì jiàn!", "好的，下次见！", "Will do, see you next time!", true, "Line 2 complete!"),
                    ChatReplyOption("return", "一定會再回來喝茶！", "一定会再回来喝茶！", "yídìng huì zài huílai hēchá!", "一定会再回来喝茶！", "I'll be back for tea!", true, "Line 3 Beijing awaits!")
                ),
                bridgeTurn1 = BridgePreview("食飽未呀？喺廣州同香港，叫埋單或者結賬都得！", "sik6 baau2 mei6 aa3? hai2 gwong2 zau1 tung4 hoeng1 gong2, giu3 maai4 daan1 waak6 ze2 git3 zoeng3 dou1 dak1!", "Mandarin 买单 (mǎidān) = “pay the bill” ↔ Cantonese 埋單 (maai4 daan1) = “pay the bill” — from Cantonese!", "zh-HK"),
                bridgeTurn2 = BridgePreview("下站去北京？記得帶厚衫呀！", "haa6 zaam6 heoi3 bak1 ging1? gei3 dak1 daai3 hau5 saam1 aa3!", "Mandarin 厚衣服 (hòu yīfu) = “thick clothes” ↔ Cantonese 厚衫 (hau5 saam1) = “thick coat”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep10_t1_cmn", turn2ClipId = "ep10_t2_cmn",
                bridgeTurn1ClipId = "ep10_t1_yue", bridgeTurn2ClipId = "ep10_t2_yue"
            )
        )
    )

    val stories: List<PocketStory> = listOf(
        PocketStory(
            storyId = "story_tea_tapping", level = StoryLevel.L1, genre = "Culture",
            titleEn = "The Tea-Tapping Secret", titleZh = "叩指禮嘅秘密",
            titleZhSc = "叩指礼嘅秘密",
            titleReading = "kau3 zi2 lai5 ge3 bei3 mat6",
            setting = "Liwan · Guangzhou", readTimeMin = 2, lineId = "line_gz", cityTag = "GZ",
            hook = "A-Mei worries about interrupting Uncle Bo — and discovers the coolest silent thank-you in Asia.",
            paragraphs = listOf(
                StoryParagraph("tt_1", null, simpleLine("禮拜日朝早，茶樓好熱鬧。", "礼拜日朝早，茶楼好热闹。", "lai5 baai3 jat6 ziu1 zou2, caa4 lau4 hou2 jit6 naau6.", false), "禮拜日朝早，茶樓好熱鬧。", simpleLine("周日早上，茶樓很熱鬧。", "周日早上，茶楼很热闹。", "zhōurì zǎoshang, chálóu hěn rènao.", true), "周日早上，茶楼很热闹。", "On Sunday morning, the teahouse is buzzing.", "Cantonese 朝早 (ziu1 zou2) = “morning” ↔ Mandarin 早上 (zǎoshang) = “morning”", "tt_1_yue", "tt_1_cmn"),
                StoryParagraph("tt_2", "Uncle Bo", simpleLine("阿美，飲杯茶先，唔使客氣！", "阿美，饮杯茶先，唔使客气！", "aa3 mei5, jam2 bui1 caa4 sin1, m4 sai2 haak3 hei3!", false), "阿美，飲杯茶先，唔使客氣！", simpleLine("阿美，先喝杯茶，別客氣！", "阿美，先喝杯茶，别客气！", "Āměi, xiān hē bēi chá, bié kèqi!", true), "阿美，先喝杯茶，别客气！", "A-Mei, have some tea first — don't be shy!", "Cantonese 唔使客氣 (m4 sai2 haak3 hei3) = “you're welcome” ↔ Mandarin 别客气 (bié kèqi) = “you're welcome”", "tt_2_yue", "tt_2_cmn"),
                StoryParagraph("tt_3", "A-Mei", simpleLine("唔該！原來輕輕叩兩下檯就得！", "唔该！原来轻轻叩两下台就得！", "m4 goi1! jyun4 loi4 hing1 hing1 kau3 loeng5 haa5 toi2 zau6 dak1!", false), "唔該！原來輕輕叩兩下檯就得！", simpleLine("謝謝！原來輕敲兩下桌子就行！", "谢谢！原来轻敲两下桌子就行！", "xièxie! yuánlái qīng qiāo liǎng xià zhuōzi jiù xíng!", true), "谢谢！原来轻敲两下桌子就行！", "Thanks! Turns out two gentle table taps say it all!", "Cantonese 就得 (zau6 dak1) = “that works” ↔ Mandarin 就行 (jiù xíng) = “that works”", "tt_3_yue", "tt_3_cmn")
            )
        ),
        PocketStory(
            storyId = "story_receipt_fortune", level = StoryLevel.L2, genre = "Mystery",
            titleEn = "The Two-Dollar Receipt Fortune", titleZh = "發票中獎",
            titleZhSc = "发票中奖",
            titleReading = "faat3 piu3 zung3 zoeng2",
            setting = "Taipei Teaser · TW", readTimeMin = 2, lineId = "line_gz", cityTag = "TW",
            hook = "A-Mei's friend Lin sends a surprising photo from Taipei: every bubble-tea receipt is a lottery ticket!",
            paragraphs = listOf(
                StoryParagraph("rf_1", null, simpleLine("阿美嘅朋友喺台北寄咗張相嚟。", "阿美嘅朋友喺台北寄咗张相嚟。", "aa3 mei5 ge3 pang4 jau5 hai2 toi4 bak1 gei3 zo2 zoeng1 soeng2 lai4.", false), "阿美嘅朋友喺台北寄咗張相嚟。", simpleLine("阿美的朋友從台北寄了張照片來。", "阿美的朋友从台北寄了张照片来。", "Āměi de péngyou cóng Táiběi jì le zhāng zhàopiàn lái.", true), "阿美的朋友从台北寄了张照片来。", "A-Mei's friend sent a photo from Taipei.", "Cantonese 張相 (zoeng1 soeng2) = “a photo” ↔ Mandarin 张照片 (zhāng zhàopiàn) = “a photo”", "rf_1_yue", "rf_1_cmn"),
                StoryParagraph("rf_2", "Lin", simpleLine("買杯奶茶嘅發票可以對獎㗎！", "买杯奶茶嘅发票可以对奖㗎！", "maai5 bui1 naai5 caa4 ge3 faat3 piu3 ho2 ji5 deoi3 zoeng2 gaa3!", false), "買杯奶茶嘅發票可以對獎㗎！", simpleLine("買杯奶茶的發票可以對獎喔！", "买杯奶茶的发票可以对奖喔！", "mǎi bēi nǎichá de fāpiào kěyǐ duìjiǎng o!", true), "买杯奶茶的发票可以对奖喔！", "Your bubble-tea receipt can win a real lottery prize!", "Mandarin (TW) 喔 (o) = “soft particle” ↔ Cantonese 㗎 (gaa3) = “soft particle”", "rf_2_yue", "rf_2_cmn"),
                StoryParagraph("rf_3", "A-Mei", simpleLine("唔係啩！咁下次一定去台北試下！", "唔系啩！咁下次一定去台北试下！", "m4 hai6 gwaa3! gam2 haa6 ci3 jat1 ding6 heoi3 toi4 bak1 si3 haa5!", false), "唔係啩！咁下次一定去台北試下！", simpleLine("不會吧！那下次一定去台北試試！", "不会吧！那下次一定去台北试试！", "búhuì ba! nà xiàcì yídìng qù Táiběi shìshi!", true), "不会吧！那下次一定去台北试试！", "No way! I'm definitely going to Taipei to try that!", "Cantonese 唔係啩 (m4 hai6 gwaa3) = “no way!” ↔ Mandarin 不会吧 (búhuì ba) = “no way!”", "rf_3_yue", "rf_3_cmn")
            )
        )
    )

    val shareCards: List<BridgeSharePayload> = listOf(
        BridgeSharePayload("GZ · 走 (zau2) = HOLD", "走辣 / 走甜", "zau2 laat6 / zau2 tim4", "不要辣 / 不加糖", "不要辣 / 不加糖", "búyào là / bù jiā táng", listOf("走 (zau2) = leave off / hold", "NOT walk!"), "“No chili / no sugar!”", "line_gz", "False Friend", "sc_gz_zau_yue", "sc_gz_zau_cmn"),
        BridgeSharePayload("GZ · FIND", "搵朋友", "wan2 pang4 jau5", "找朋友", "找朋友", "zhǎo péngyou", listOf("搵 (wan2) ↔ 找 (zhǎo) = look for", "colloquial verb"), "“Looking for a friend.”", "line_gz", "Word Swap", "sc_gz_wan_yue", "sc_gz_wan_cmn"),
        BridgeSharePayload("GZ · SLEEP", "瞓覺", "fan3 gaau3", "睡觉", "睡覺", "shuìjiào", listOf("瞓 (fan3) ↔ 睡 (shuì) = sleep", "覺 (gaau3) = sleep (in 瞓覺)"), "“Going to sleep.”", "line_gz", "Word Swap", "sc_gz_fan_yue", "sc_gz_fan_cmn", cantoTextSc = "瞓觉", shiftsSc = listOf("瞓 (fan3) ↔ 睡 (shuì) = sleep", "觉 (gaau3) = sleep (in 瞓觉)")),
        BridgeSharePayload("GZ · THANKS", "唔該 vs 多謝", "m4 goi1 vs do1 ze6", "谢谢", "謝謝", "xièxie", listOf("service vs gift", "2 words!"), "“Picking the right thank you.”", "line_gz", "Culture", "sc_gz_thanks_yue", "sc_gz_thanks_cmn", cantoTextSc = "唔该 vs 多谢"),
        BridgeSharePayload("ORDER FLIP · 先 (sin1)", "叫蝦餃先", "giu3 haa1 gaau2 sin1", "先点虾饺", "先點蝦餃", "xiān diǎn xiājiǎo", listOf("V + 先 (sin1) = do V first (Cantonese)", "先 (xiān) + V = first do V (Mandarin)"), "“Order shrimp dumplings first.”", "line_gz", "Grammar", "sc_gz_sin_yue", "sc_gz_sin_cmn", cantoTextSc = "叫虾饺先"),
        BridgeSharePayload("HK ↔ GZ", "雪櫃", "syut3 gwai6", "冰箱", "冰箱", "bīngxiāng", listOf("snow cabinet", "ice box"), "“Refrigerator (HK vs GZ/CN).”", "line_gz", "HK vs GZ", "sc_gz_fridge_yue", "sc_gz_fridge_cmn", cantoTextSc = "雪柜")
    )

    val xrayItems: List<XRayLabItem> = listOf(
        XRayLabItem("x_ma", "馬", "马", "maa5", "mǎ", "horse", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "馬", "Sound core (maa5 / mǎ)", "女/口/石", "Meaning radical: 女 neoi5 woman, 口 hau2 mouth, 石 sek6 stone", listOf("媽 mom (mā/maa1)", "嗎 question (ma/maa3)", "罵 scold (mà/maa6)", "碼 number/pier (mǎ/maa5)"), "10 strokes", "HK/TW traditional 馬 (maa5, horse) · SC simplified 马 (maa5, horse)", "One sound core unlocks 5 everyday words!", "Real etymology: 馬 (maa5 / mǎ, 'horse') serves as the phonetic hint across mom, question, scold, and pier!"),
        XRayLabItem("x_baau", "包", "包", "baau1", "bāo", "wrap / bun", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "包", "Sound core (baau1 / bāo)", "扌/足/食/氵", "Meaning radical: 扌 sau2 hand, 足 zuk1 foot, 食 sik6 food, 氵 seoi2 water", listOf("抱 hug (bào/pou5)", "跑 run (pǎo/paau2)", "飽 full (bǎo/baau2)", "泡 bubble (pào/pou5; brew=pou3)"), "5 strokes", "Shared across HK/TW/SC", "Hand hugs, feet run, food fills, water bubbles!", "Memory boost: every radical tells you *how* it's wrapped — hand, foot, stomach, or bubble tea!"),
        XRayLabItem("x_fong", "方", "方", "fong1", "fāng", "direction / square", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "方", "Sound core (fong1 / fāng)", "戶/攵/訁/阝", "Meaning radical: 戶 wu6 door, 攵 pok3 action, 訁 jin4 speech, 阝 fau6 place", listOf("房 room (fáng/fong4*2)", "放 release (fàng/fong3)", "訪 visit (fǎng/fong2)", "防 guard (fáng/fong4)"), "4 strokes", "Shared across HK/TW/SC", "Spot 方 (fong1, square/direction) inside room, release, visit, and defend.", "Real etymology: 方 (fong1 / fāng) carries the shared -ang/-ong rhyme across the whole family."),
        XRayLabItem("x_ho", "可", "可", "ho2", "kě", "able / okay", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "可", "Sound core (ho2 / kě)", "氵/亻/欠", "Meaning radical: 氵 seoi2 water, 亻 jan4 person, 欠 him3 breath", listOf("河 river (hé/ho4)", "何 what (hé/ho4)", "哥 older bro (gē/go1)", "歌 song (gē/go1)"), "5 strokes", "Shared across HK/TW/SC", "Double 可 (ho2) to sing like an older brother 哥 (go1) → 歌 (go1)!", "Real etymology: 可 (ho2 / kě) supplies the phonetic core for river, what/who, brother, and song."),
        XRayLabItem("x_gung", "工", "工", "gung1", "gōng", "work / craft", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "工", "Sound core (gung1 / gōng)", "糹/穴/氵/力", "Meaning radical: 糹 si1 silk, 穴 jyut6 cave, 氵 seoi2 water, 力 lik6 strength", listOf("紅 red (hóng/hung4)", "空 empty (kōng/hung1)", "江 river (jiāng/gong1)", "功 effort (gōng/gung1)"), "3 strokes", "Shared across HK/TW/SC", "3 strokes that power red, empty, river, and skill.", "Real etymology: 工 (gung1 / gōng) anchors the phonetic series for 紅 (hung4, 'red'), 空 (hung1, 'empty'), 江 (gong1, 'river'), and 功 (gung1, 'effort')."),
        XRayLabItem("x_gaau", "交", "交", "gaau1", "jiāo", "cross / exchange", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "交", "Sound core (gaau1 / jiāo)", "車/木/口/月", "Meaning radical: 車 ce1 car, 木 muk6 wood/tree, 口 hau2 mouth, 月 jyut6 moon", listOf("較 compare (jiào/gaau3)", "校 school (xiào/haau6)", "咬 bite (yǎo/ngaau5)", "膠 plastic (jiāo/gaau1)"), "6 strokes", "Shared across HK/TW/SC", "Crossing ideas: compare, school, bite, glue/plastic!", "Real etymology: 交 (gaau1 / jiāo) links the phonetic stem behind 校 (haau6, 'school'), 較 (gaau3, 'compare'), 咬 (ngaau5, 'bite'), and 膠 (gaau1, 'plastic'), as in 膠袋 (gaau1 doi2, 'plastic bag')!")
    )

    val reviewCards: List<ReviewCardItem> = listOf(
        ReviewCardItem("rev_daaptoi", "yue_daap3toi2", "Yum Cha", ReviewCardSide("zh-HK", "daap3 toi2", "搭檯", simpleLine("搭檯", "搭台", "daap3 toi2", false), "rev_daaptoi_yue"), ReviewCardSide("zh-CN", "pīnzhuō", "拼桌", simpleLine("拼桌", "拼桌", "pīnzhuō", true), "rev_daaptoi_cmn"), "Share a table (busy dim sum)", "Changed tone: toi4 → toi2.", "Mandarin uses 拼桌 (pool/combine tables).", "Mandarin: 拼桌 (pīnzhuō).", "Cantonese: 搭檯 (daap3 toi2).", "line_gz", "ep_06", "HK & GZ"),
        ReviewCardItem("rev_kautzi", "yue_kau3zi2lai5", "Culture", ReviewCardSide("zh-HK", "kau3 zi2 lai5", "叩指禮", simpleLine("叩指禮", "叩指礼", "kau3 zi2 lai5", false), "rev_kautzi_yue"), ReviewCardSide("zh-CN", "kòuzhílǐ", "叩指礼", simpleLine("叩指禮", "叩指礼", "kòuzhílǐ", true), "rev_kautzi_cmn"), "Two-finger table-tap thank you", "2 fingers peers · 5 elders · 1 juniors.", "3+3 sandhi: kòu zhí lǐ.", "Mandarin: 叩指礼 (kòuzhílǐ).", "Cantonese: 叩指禮 (kau3 zi2 lai5).", "line_gz", "ep_07", "Yum Cha"),
        ReviewCardItem("rev_syutgwai", "yue_syut3gwai6", "HK ↔ GZ", ReviewCardSide("zh-HK", "syut3 gwai6", "雪櫃", simpleLine("雪櫃", "雪柜", "syut3 gwai6", false), "rev_syutgwai_yue"), ReviewCardSide("zh-CN", "bīngxiāng", "冰箱", simpleLine("冰箱", "冰箱", "bīngxiāng", true), "rev_syutgwai_cmn"), "Refrigerator", "HK says 雪櫃 (\"snow cabinet\").", "GZ & Mainland widely say 冰箱 (\"ice box\").", "GZ / Mandarin: 冰箱 (bīngxiāng).", "Cantonese (HK): 雪櫃 (syut3 gwai6).", "line_gz", "ep_08", "HK vs GZ"),
        ReviewCardItem("rev_wan", "yue_wan2", "Daily Verb", ReviewCardSide("zh-HK", "wan2", "搵", simpleLine("搵", "搵", "wan2", false), "rev_wan_yue"), ReviewCardSide("zh-CN", "zhǎo", "找", simpleLine("找", "找", "zhǎo", true), "rev_wan_cmn"), "Look for / find", "Core everyday Cantonese verb.", "Mandarin uses 找 (zhǎo).", "Mandarin: 找 (zhǎo).", "Cantonese: 搵 (wan2).", "line_gz", "ep_08", null),
        ReviewCardItem("rev_zaulaat", "yue_zau2laat6", "Street Food", ReviewCardSide("zh-HK", "zau2 laat6", "走辣", simpleLine("走辣", "走辣", "zau2 laat6", false), "rev_zaulaat_yue"), ReviewCardSide("zh-CN", "búyào là", "不要辣", simpleLine("不要辣", "不要辣", "búyào là", true), "rev_zaulaat_cmn"), "No chili / hold the spice", "走 = hold/leave off (走冰/走甜/走辣).", "不 → bú before 4th-tone 要.", "Mandarin: 不要辣 (búyào là).", "Cantonese: 走辣 (zau2 laat6).", "line_gz", "ep_09", "False Friend"),
        ReviewCardItem("rev_gitzoeng", "yue_git3zoeng3", "HK ↔ GZ", ReviewCardSide("zh-HK", "git3 zoeng3", "結賬", simpleLine("結賬", "结账", "git3 zoeng3", false), "rev_gitzoeng_yue"), ReviewCardSide("zh-CN", "jiézhàng", "结账", simpleLine("結賬", "结账", "jiézhàng", true), "rev_gitzoeng_cmn"), "Pay the bill (GZ/CN pair to 埋單)", "埋單 started in Cantonese and became 买单!", "TW writes 結帳 (with 巾).", "Mandarin: 结账 (jiézhàng).", "Cantonese: 埋單 / 結賬.", "line_gz", "ep_10", "HK vs GZ"),
        ReviewCardItem("rev_fangaau", "yue_fan3gaau3", "Daily Verb", ReviewCardSide("zh-HK", "fan3 gaau3", "瞓覺", simpleLine("瞓覺", "瞓觉", "fan3 gaau3", false), "rev_fangaau_yue"), ReviewCardSide("zh-CN", "shuìjiào", "睡觉", simpleLine("睡覺", "睡觉", "shuìjiào", true), "rev_fangaau_cmn"), "Go to sleep", "覺 is gaau3 here (NOT gok3!).", "Mandarin uses 睡觉 (shuìjiào).", "Mandarin: 睡觉 (shuìjiào).", "Cantonese: 瞓覺 (fan3 gaau3).", "line_gz", "ep_08", null),
        ReviewCardItem("rev_haagaau", "yue_haa1gaau2", "Dim Sum", ReviewCardSide("zh-HK", "haa1 gaau2", "蝦餃", simpleLine("蝦餃", "虾饺", "haa1 gaau2", false), "rev_haagaau_yue"), ReviewCardSide("zh-CN", "xiājiǎo", "虾饺", simpleLine("蝦餃", "虾饺", "xiājiǎo", true), "rev_haagaau_cmn"), "Shrimp dumplings (har gow)", "Counted in steamers: 一籠蝦餃.", "Mandarin: 虾饺 (xiājiǎo).", "Mandarin: 虾饺 (xiājiǎo).", "Cantonese: 蝦餃 (haa1 gaau2).", "line_gz", "ep_06", null)
    )
}
