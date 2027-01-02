package app.jadepass.data

/**
 * Line 3 — Beijing (北京 · 胡同日常): Episodes 11–15, 2 Pocket Cinema stories,
 * 6 Bridge Share Cards, and 8 gated FSRS-6 Review cards.
 *
 * Includes ALL Linguistics & UX review patches (地铁晚高峰, 好啦出發啦, 八一二四, wáng lǐ,
 * wǒ sáo nǐ, 您慢走, 救大命了, 地铁站 no fake erhua, 黑咗屏, HK slang tag on 尿袋).
 */
object Line3Content {

    private fun simpleLine(textHk: String, textSc: String, reading: String, isMando: Boolean): List<WordGroup> =
        ToneLineParser.parseGroups(textHk, textSc, reading, isMando)

    val episodes: List<ChatEpisode> = listOf(
        ChatEpisode(
            episodeId = "ep_11", num = "11", title = "Hutong Breakfast Cart", zhLabel = "胡同早點",
            zhLabelReading = "hútòng zǎodiǎn",
            zhLabelSc = "胡同早点",
            sceneHeader = "Auntie Zhang · Nanluoguxiang · 7:40 am", senderName = "Auntie Zhang", stampLabel = "Hutong",
            lineId = "line_bj", speakerId = "B1_auntie_zhang", stampGlyph = "北",
            didYouKnow = DidYouKnowPill("dyk_ep11", "Track Flip: Mandarin First + polite 您 (nín)", "In Beijing, 您 isn't just for elders — locals use it with drivers, cashiers, and strangers to sound warm and respectful. Cantonese Bridge stays one tap away!", "Culture"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("你好，今日想食啲咩呀？", "你好，今日想食啲咩呀？", "nei5 hou2, gam1 jat6 soeng2 sik6 di1 me1 aa3?", false),
                turn1Tts = "你好，今日想食啲咩呀？", turn1Reading = "nei5 hou2, gam1 jat6 soeng2 sik6 di1 me1 aa3?",
                turn1English = "Hello, what are you eating today?",
                turn1Options = listOf(
                    ChatReplyOption("jb", "要一份煎餅果子！", "要一份煎饼果子！", "jiu3 jat1 fan6 zin1 beng2 gwo2 zi2!", "要一份煎餅果子！", "One jianbing please!", true, "Classic Beijing street breakfast!"),
                    ChatReplyOption("no", "唔要芫茜，唔該！", "唔要芫茜，唔该！", "m4 jiu3 jim4 sai1, m4 goi1!", "唔要芫茜，唔該！", "No cilantro, please!", true, "HK/GZ says 芫茜 (jim4 sai1) for 香菜!"),
                    ChatReplyOption("late", "我今晚先食。", "我今晚先食。", "ngo5 gam1 maan5 sin1 sik6.", "我今晚先食。", "I'll eat tonight.", false, "It's 7:40 am — grab breakfast!")
                ),
                turn2Groups = simpleLine("得喇！試唔試下豆汁呀？", "得喇！试唔试下豆汁呀？", "dak1 laa3! si3 m4 si3 haa5 dau6 zap1 aa3?", false),
                turn2Tts = "得喇！試唔試下豆汁呀？", turn2Reading = "dak1 laa3! si3 m4 si3 haa5 dau6 zap1 aa3?",
                turn2English = "Got it! Want to try fermented bean juice?",
                turn2Options = listOf(
                    ChatReplyOption("try", "得，我敢試下！", "得，我敢试下！", "dak1, ngo5 gam2 si3 haa5!", "得，我敢試下！", "Sure, I'll dare try it!", true, "豆汁儿 is Beijing's famous acquired taste!"),
                    ChatReplyOption("next", "哈哈，下次再講啦！", "哈哈，下次再讲啦！", "haa1 haa1, haa6 ci3 zoi3 gong2 laa1!", "哈哈，下次再講啦！", "Haha, maybe next time!", true, "Friendly dodge!")
                ),
                bridgeTurn1 = BridgePreview("您好，今天吃点儿啥？", "nín hǎo, jīntiān chī diǎnr shá?", "Cantonese 你 (nei5) = “you” ↔ Mandarin 您 (nín) = “you (polite)”; 咩 (me1) = “what?” ↔ 啥 (shá) = “what” ↔ 什么 (shénme) = “what”", "zh-CN"),
                bridgeTurn2 = BridgePreview("得嘞！要试试豆汁儿吗？", "délei! yào shìshi dòuzhīr ma?", "Cantonese 得喇 (dak1 laa3) = “got it!” ↔ Mandarin 得嘞 (délei) = “got it!”", "zh-CN"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep11_t1_yue", turn2ClipId = "ep11_t2_yue",
                bridgeTurn1ClipId = "ep11_t1_cmn", bridgeTurn2ClipId = "ep11_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("您好，今天吃點兒啥？", "您好，今天吃点儿啥？", "nín hǎo, jīntiān chī diǎnr shá?", true),
                turn1Tts = "您好，今天吃点儿啥？", turn1Reading = "nín hǎo, jīntiān chī diǎnr shá?",
                turn1English = "Hello, what would you like to eat today?",
                turn1Options = listOf(
                    ChatReplyOption("jb", "來一套煎餅果子！", "来一套煎饼果子！", "lái yí tào jiānbing guǒzi!", "来一套煎饼果子！", "One jianbing combo please!", true, "一 → yí before 4th-tone 套."),
                    ChatReplyOption("no", "不要香菜，謝謝您！", "不要香菜，谢谢您！", "búyào xiāngcài, xièxie nín!", "不要香菜，谢谢您！", "No cilantro, thank you!", true, "不 → bú before 4th-tone 要."),
                    ChatReplyOption("late", "我晚上吃。", "我晚上吃。", "wǒ wǎnshang chī.", "我晚上吃。", "I'll eat tonight.", false, "Breakfast is sizzling right now!")
                ),
                turn2Groups = simpleLine("得嘞！要試試豆汁兒嗎？", "得嘞！要试试豆汁儿吗？", "délei! yào shìshi dòuzhīr ma?", true),
                turn2Tts = "得嘞！要试试豆汁儿吗？", turn2Reading = "délei! yào shìshi dòuzhīr ma?",
                turn2English = "Got it! Brave enough to try fermented bean juice?",
                turn2Options = listOf(
                    ChatReplyOption("try", "行，我敢試試！", "行，我敢试试！", "xíng, wó gǎn shìshi!", "行，我敢试试！", "Deal — I dare try it!", true, "行 (xíng) = Beijing's go-to OK!"),
                    ChatReplyOption("next", "哈哈，下次再說吧！", "哈哈，下次再说吧！", "hāha, xiàcì zài shuō ba!", "哈哈，下次再说吧！", "Haha, maybe next time!", true, "Warm northern dodge!")
                ),
                bridgeTurn1 = BridgePreview("你好，今日想食啲咩呀？", "nei5 hou2, gam1 jat6 soeng2 sik6 di1 me1 aa3?", "Mandarin 您 (nín) = “you (polite)” ↔ Cantonese 你 (nei5) = “you”; 点儿啥 (diǎnr shá) = “what” ↔ 啲咩 (di1 me1) = “what”", "zh-HK"),
                bridgeTurn2 = BridgePreview("得喇！試唔試下豆汁呀？", "dak1 laa3! si3 m4 si3 haa5 dau6 zap1 aa3?", "Mandarin 得嘞 (délei) = “got it!” ↔ Cantonese 得喇 (dak1 laa3) = “got it!”", "zh-HK"),
                turn1SpeakerId = "B1_auntie_zhang", turn2SpeakerId = "B1_auntie_zhang",
                turn1ClipId = "ep11_t1_cmn", turn2ClipId = "ep11_t2_cmn",
                bridgeTurn1ClipId = "ep11_t1_yue", bridgeTurn2ClipId = "ep11_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_12", num = "12", title = "Didi Pickup Confusion", zhLabel = "找車尾號",
            zhLabelReading = "zhǎo chē wěihào",
            zhLabelSc = "找车尾号",
            sceneHeader = "Driver · Sanlitun · 10:15 am", senderName = "Driver", stampLabel = "Ride",
            lineId = "line_bj", speakerId = "M2_male_clear", stampGlyph = "車",
            didYouKnow = DidYouKnowPill("dyk_ep12", "Why phone digits say yāo instead of yī", "In noisy streets, yī (1) sounds too close to qī (7). So Mandarin speakers read digit 1 as yāo (幺) in phone numbers, room numbers, and ride-share codes! Also 咱们 (zánmen) warmly includes YOU.", "Linguistics"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("你好，請問電話尾數幾多號？", "你好，请问电话尾数几多号？", "nei5 hou2, cing2 man6 din6 waa2 mei5 sou3 gei2 do1 hou6?", false),
                turn1Tts = "你好，請問電話尾數幾多號？", turn1Reading = "nei5 hou2, cing2 man6 din6 waa2 mei5 sou3 gei2 do1 hou6?",
                turn1English = "Hi, what are the last 4 digits of your phone?",
                turn1Options = listOf(
                    ChatReplyOption("num", "尾數八一二四！", "尾数八一二四！", "mei5 sou3 baat3 jat1 ji6 sei3!", "尾數八一二四！", "Last four: 8-1-2-4!", true, "電話 uses changed tone waa2."),
                    ChatReplyOption("sec", "即刻到，等我一陣！", "即刻到，等我一阵！", "zik1 hak1 dou3, dang2 ngo5 jat1 zan6!", "即刻到，等我一陣！", "Right there, one sec!", true, "Natural HK pickup reply."),
                    ChatReplyOption("off", "我要落車。", "我要落车。", "ngo5 jiu3 lok6 ce1.", "我要落車。", "I want to get off.", false, "You haven't even boarded yet!")
                ),
                turn2Groups = simpleLine("好啦，扣好安全帶，出發啦！", "好啦，扣好安全带，出发啦！", "hou2 laa1, kau3 hou2 on1 cyun4 daai3, ceot1 faat3 laa1!", false),
                turn2Tts = "好啦，扣好安全帶，出發啦！", turn2Reading = "hou2 laa1, kau3 hou2 on1 cyun4 daai3, ceot1 faat3 laa1!",
                turn2English = "Alright, buckle up — let's roll!",
                turn2Options = listOf(
                    ChatReplyOption("ok", "扣好喇，唔該司機！", "扣好喇，唔该司机！", "kau3 hou2 laa3, m4 goi1 si1 gei1!", "扣好喇，唔該司機！", "Buckled up, thanks driver!", true, "Polite service thanks = 唔該."),
                    ChatReplyOption("ac", "唔該開冷氣，有啲熱！", "唔该开冷气，有啲热！", "m4 goi1 hoi1 laang5 hei3, jau5 di1 jit6!", "唔該開冷氣，有啲熱！", "Mind turning on the AC?", true, "Super useful summer line!")
                ),
                bridgeTurn1 = BridgePreview("您好，请问手机尾号多少？", "nín hǎo, qǐngwèn shǒujī wěihào duōshao?", "Cantonese 尾數 (mei5 sou3) = “last digits” ↔ Mandarin 尾号 (wěihào) = “last digits”; Call車 (ko1 ce1) = “hail a car” ↔ 打车 (dǎchē) = “hail a taxi”", "zh-CN"),
                bridgeTurn2 = BridgePreview("好嘞，您系好安全带，咱们走啦！", "hǎo lei, nín jì hǎo ānquándài, zánmen zǒu la!", "Cantonese 扣 (kau3) = “fasten” ↔ Mandarin 系 (jì) = “fasten”; 我哋 (ngo5 dei6) = “we (incl. you)” ↔ 咱们 (zánmen) = “we (incl. you)”", "zh-CN"),
                turn1SpeakerId = "A1_male_clear", turn2SpeakerId = "A1_male_clear",
                turn1ClipId = "ep12_t1_yue", turn2ClipId = "ep12_t2_yue",
                bridgeTurn1ClipId = "ep12_t1_cmn", bridgeTurn2ClipId = "ep12_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("您好，請問手機尾號多少？", "您好，请问手机尾号多少？", "nín hǎo, qǐngwèn shǒujī wěihào duōshao?", true),
                turn1Tts = "您好，请问手机尾号多少？", turn1Reading = "nín hǎo, qǐngwèn shǒujī wěihào duōshao?",
                turn1English = "Hi, what are the last 4 digits of your phone?",
                turn1Options = listOf(
                    ChatReplyOption("num", "尾號八一二四！", "尾号八一二四！", "wěihào bā yāo èr sì!", "尾号八一二四！", "Last four: 8-1-2-4!", true, "Notice 1 is read yāo in phone digits!"),
                    ChatReplyOption("sec", "馬上就到，等我一下兒！", "马上就到，等我一下儿！", "mǎshàng jiù dào, déng wǒ yíxiàr!", "马上就到，等我一下儿！", "Right there, give me a sec!", true, "一 → yí before 4th-tone 下."),
                    ChatReplyOption("off", "我要下車。", "我要下车。", "wǒ yào xiàchē.", "我要下车。", "I want to get off.", false, "Give your last 4 digits first!")
                ),
                turn2Groups = simpleLine("好嘞，您系好安全帶，咱們走啦！", "好嘞，您系好安全带，咱们走啦！", "hǎo lei, nín jì hǎo ānquándài, zánmen zǒu la!", true),
                turn2Tts = "好嘞，您系好安全带，咱们走啦！", turn2Reading = "hǎo lei, nín jì hǎo ānquándài, zánmen zǒu la!",
                turn2English = "Alrighty, buckle up — let's go!",
                turn2Options = listOf(
                    ChatReplyOption("ok", "系好了，謝謝師傅！", "系好了，谢谢师傅！", "jì hǎo le, xièxie shīfu!", "系好了，谢谢师傅！", "Buckled up, thanks driver!", true, "师傅 (shīfu) = respectful term for drivers!"),
                    ChatReplyOption("ac", "麻煩開空調，有點兒熱！", "麻烦开空调，有点儿热！", "máfan kāi kōngtiáo, yǒudiǎnr rè!", "麻烦开空调，有点儿热！", "Mind turning on the AC?", true, "Mild Beijing erhua!")
                ),
                bridgeTurn1 = BridgePreview("你好，請問電話尾數幾多號？", "nei5 hou2, cing2 man6 din6 waa2 mei5 sou3 gei2 do1 hou6?", "Mandarin 尾号 (wěihào) = “last digits” ↔ Cantonese 尾數 (mei5 sou3) = “last digits”", "zh-HK"),
                bridgeTurn2 = BridgePreview("好啦，扣好安全帶，出發啦！", "hou2 laa1, kau3 hou2 on1 cyun4 daai3, ceot1 faat3 laa1!", "Mandarin 好嘞 (hǎo lei) = “alright!” ↔ Cantonese 好啦 (hou2 laa1) = “alright!”; 咱们 (zánmen) = “we (incl. you)” ↔ 我哋 (ngo5 dei6) = “we (incl. you)”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep12_t1_cmn", turn2ClipId = "ep12_t2_cmn",
                bridgeTurn1ClipId = "ep12_t1_yue", bridgeTurn2ClipId = "ep12_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_13", num = "13", title = "Subway Rush Hour", zhLabel = "地鐵晚高峰",
            zhLabelReading = "dìtiě wǎn gāofēng",
            zhLabelSc = "地铁晚高峰",
            sceneHeader = "Commuter · Line 10 · 5:55 pm", senderName = "Commuter", stampLabel = "Subway",
            lineId = "line_bj", speakerId = "M1_approved", stampGlyph = "站",
            didYouKnow = DidYouKnowPill("dyk_ep13", "Two metaphors for squeezing off the train", "Cantonese says 借借 (ze3 ze3, \"borrow [a bit of space]\") while Beijing says 让一下儿 (ràng yíxiàr, \"yield a moment\"). Same polite move, totally different imagery!", "Linguistics"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("唔該借借，我要落車！", "唔该借借，我要落车！", "m4 goi1 ze3 ze3, ngo5 jiu3 lok6 ce1!", false),
                turn1Tts = "唔該借借，我要落車！", turn1Reading = "m4 goi1 ze3 ze3, ngo5 jiu3 lok6 ce1!",
                turn1English = "Excuse me, I'm getting off!",
                turn1Options = listOf(
                    ChatReplyOption("pass", "唔好意思，你過先！", "唔好意思，你过先！", "m4 hou2 ji3 si1, nei5 gwo3 sin1!", "唔好意思，你過先！", "Sorry — go right ahead!", true, "Polite & natural."),
                    ChatReplyOption("in", "好呀，我企入啲！", "好呀，我企入啲！", "hou2 aa3, ngo5 kei5 jap6 di1!", "好呀，我企入啲！", "Sure, I'll step further in!", true, "企 = stand in Cantonese!"),
                    ChatReplyOption("stay", "我唔想走。", "我唔想走。", "ngo5 m4 soeng2 zau2.", "我唔想走。", "I don't want to leave.", false, "Someone needs to squeeze past!")
                ),
                turn2Groups = simpleLine("唔該晒，今日地鐵真係逼！", "唔该晒，今日地铁真系逼！", "m4 goi1 saai3, gam1 jat6 dei6 tit3 zan1 hai6 bik1!", false),
                turn2Tts = "唔該晒，今日地鐵真係逼！", turn2Reading = "m4 goi1 saai3, gam1 jat6 dei6 tit3 zan1 hai6 bik1!",
                turn2English = "Thanks so much, the subway is packed today!",
                turn2Options = listOf(
                    ChatReplyOption("rush", "係囉，放工時間！", "系啰，放工时间！", "hai6 lo1, fong3 gung1 si4 gaan3!", "係囉，放工時間！", "Right, after-work rush!", true, "放工 = get off work in HK/GZ."),
                    ChatReplyOption("ok", "唔使客氣，慢慢行！", "唔使客气，慢慢行！", "m4 sai2 haak3 hei3, maan6 maan2 haang4!", "唔使客氣，慢慢行！", "No worries, take care!", true, "Warm everyday close.")
                ),
                bridgeTurn1 = BridgePreview("麻烦让一下儿，我要下车！", "máfan ràng yíxiàr, wǒ yào xiàchē!", "Cantonese 借借 (ze3 ze3) = “excuse me” ↔ Mandarin 让一下儿 (ràng yíxiàr) = “excuse me”; 落車 (lok6 ce1) = “get off” ↔ 下车 (xiàchē) = “get off”", "zh-CN"),
                bridgeTurn2 = BridgePreview("谢谢啊，今天地铁真挤！", "xièxie a, jīntiān dìtiě zhēn jǐ!", "Cantonese 逼 (bik1) = “crowded” ↔ Mandarin 挤 (jǐ) = “crowded”", "zh-CN"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep13_t1_yue", turn2ClipId = "ep13_t2_yue",
                bridgeTurn1ClipId = "ep13_t1_cmn", bridgeTurn2ClipId = "ep13_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("麻煩讓一下兒，我要下車！", "麻烦让一下儿，我要下车！", "máfan ràng yíxiàr, wǒ yào xiàchē!", true),
                turn1Tts = "麻烦让一下儿，我要下车！", turn1Reading = "máfan ràng yíxiàr, wǒ yào xiàchē!",
                turn1English = "Excuse me, I'm getting off!",
                turn1Options = listOf(
                    ChatReplyOption("pass", "不好意思，您先過！", "不好意思，您先过！", "bù hǎoyìsi, nín xiān guò!", "不好意思，您先过！", "Sorry, go right ahead!", true, "Warm & polite."),
                    ChatReplyOption("in", "好嘞，我往裡站一點兒！", "好嘞，我往里站一点儿！", "hǎo lei, wǒ wáng lǐ zhàn yìdiǎnr!", "好嘞，我往里站一点儿！", "Sure, I'll step further in!", true, "3+3 sandhi: 往里 → wáng lǐ!"),
                    ChatReplyOption("stay", "我不想走。", "我不想走。", "wǒ bù xiǎng zǒu.", "我不想走。", "I don't want to leave.", false, "Let them squeeze past!")
                ),
                turn2Groups = simpleLine("謝謝啊，今天地鐵真擠！", "谢谢啊，今天地铁真挤！", "xièxie a, jīntiān dìtiě zhēn jǐ!", true),
                turn2Tts = "谢谢啊，今天地铁真挤！", turn2Reading = "xièxie a, jīntiān dìtiě zhēn jǐ!",
                turn2English = "Thanks, the subway is really packed today!",
                turn2Options = listOf(
                    ChatReplyOption("rush", "是啊，下班高峰嘛！", "是啊，下班高峰嘛！", "shì a, xiàbān gāofēng ma!", "是啊，下班高峰嘛！", "Yeah, evening rush hour!", true, "嘛 (ma) = \"well, obviously!\""),
                    ChatReplyOption("ok", "沒事兒，您慢走！", "没事儿，您慢走！", "méishìr, nín màn zǒu!", "没事儿，您慢走！", "No problem, take care!", true, "Authentic Beijing send-off (您慢走)!")
                ),
                bridgeTurn1 = BridgePreview("唔該借借，我要落車！", "m4 goi1 ze3 ze3, ngo5 jiu3 lok6 ce1!", "Mandarin 让一下儿 (ràng yíxiàr) = “excuse me” ↔ Cantonese 借借 (ze3 ze3) = “excuse me”", "zh-HK"),
                bridgeTurn2 = BridgePreview("唔該晒，今日地鐵真係逼！", "m4 goi1 saai3, gam1 jat6 dei6 tit3 zan1 hai6 bik1!", "Mandarin 挤 (jǐ) = “crowded” ↔ Cantonese 逼 (bik1) = “crowded”", "zh-HK"),
                turn1SpeakerId = "M1_approved", turn2SpeakerId = "M1_approved",
                turn1ClipId = "ep13_t1_cmn", turn2ClipId = "ep13_t2_cmn",
                bridgeTurn1ClipId = "ep13_t1_yue", bridgeTurn2ClipId = "ep13_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_14", num = "14", title = "Dumpling Stall Banter", zhLabel = "加個微信",
            zhLabelReading = "jiā ge Wēixìn",
            zhLabelSc = "加个微信",
            sceneHeader = "A-Mei · Guijie · 8:20 pm", senderName = "A-Mei", stampLabel = "Dumpling",
            lineId = "line_bj", speakerId = "M1_approved", stampGlyph = "餃",
            didYouKnow = DidYouKnowPill("dyk_ep14", "QR codes & sticker icebreakers", "In Chinese chat culture, 扫你 (sǎo nǐ, \"I'll scan you\") replaced swapping phone numbers — and a funny 表情包 (biǎoqíngbāo, CN meme sticker) / 貼圖 (tip3 tou4, HK/TW sticker) breaks the ice faster than any textbook greeting!", "Slang"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("呢間餃子好正！不如加個微信啦？", "呢间饺子好正！不如加个微信啦？", "ni1 gaan1 gaau2 zi2 hou2 zeng3! bat1 jyu4 gaa1 go3 mei4 seon3 laa1?", false),
                turn1Tts = "呢間餃子好正！不如加個微信啦？", turn1Reading = "ni1 gaan1 gaau2 zi2 hou2 zeng3! bat1 jyu4 gaa1 go3 mei4 seon3 laa1?",
                turn1English = "These dumplings are unreal! Want to add WeChat?",
                turn1Options = listOf(
                    ChatReplyOption("scan", "好呀，我掃你！", "好呀，我扫你！", "hou2 aa3, ngo5 sou3 nei5!", "好呀，我掃你！", "Sure, I'll scan your QR!", true, "Modern everyday greeting!"),
                    ChatReplyOption("next", "太正喇，下次再食！", "太正喇，下次再食！", "taai3 zeng3 laa3, haa6 ci3 zoi3 sik6!", "太正喇，下次再食！", "Awesome, let's eat again!", true, "Note 正 = zeng3!"),
                    ChatReplyOption("write", "我唔識寫字。", "我唔识写字。", "ngo5 m4 sik1 se2 zi6.", "我唔識寫字。", "I can't write.", false, "No pen needed — scan the QR!")
                ),
                turn2Groups = simpleLine("得！發個貼圖打聲招呼！", "得！发个贴图打声招呼！", "dak1! faat3 go3 tip3 tou4 daa2 seng1 ziu1 fu1!", false),
                turn2Tts = "得！發個貼圖打聲招呼！", turn2Reading = "dak1! faat3 go3 tip3 tou4 daa2 seng1 ziu1 fu1!",
                turn2English = "Deal! Send a sticker to say hi!",
                turn2Options = listOf(
                    ChatReplyOption("sent", "哈哈，發咗過去喇！", "哈哈，发咗过去喇！", "haa1 haa1, faat3 zo2 gwo3 heoi3 laa3!", "哈哈，發咗過去喇！", "Haha, just sent it!", true, "咗 (zo2) marks completed action."),
                    ChatReplyOption("got", "收到！聽日去邊玩？", "收到！听日去边玩？", "sau1 dou2! ting1 jat6 heoi3 bin1 waan2?", "收到！聽日去邊玩？", "Got it! Where to tomorrow?", true, "聽日 = tomorrow in Cantonese.")
                ),
                bridgeTurn1 = BridgePreview("这家饺子绝了！咱们加个微信吧？", "zhè jiā jiǎozi jué le! zánmen jiā ge Wēixìn ba?", "Cantonese 好正 (hou2 zeng3) = “awesome!” ↔ Mandarin 绝了 (jué le) = “unreal!”", "zh-CN"),
                bridgeTurn2 = BridgePreview("行！发个表情包打个招呼！", "xíng! fā ge biǎoqíngbāo dǎ ge zhāohu!", "Cantonese 貼圖 (tip3 tou4) = “sticker” ↔ Mandarin 表情包 (biǎoqíngbāo) = “meme sticker”", "zh-CN"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep14_t1_yue", turn2ClipId = "ep14_t2_yue",
                bridgeTurn1ClipId = "ep14_t1_cmn", bridgeTurn2ClipId = "ep14_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("這家餃子絕了！咱們加個微信吧？", "这家饺子绝了！咱们加个微信吧？", "zhè jiā jiǎozi jué le! zánmen jiā ge Wēixìn ba?", true),
                turn1Tts = "这家饺子绝了！咱们加个微信吧？", turn1Reading = "zhè jiā jiǎozi jué le! zánmen jiā ge Wēixìn ba?",
                turn1English = "These dumplings are unreal! Want to add WeChat?",
                turn1Options = listOf(
                    ChatReplyOption("scan", "好啊，我掃你！", "好啊，我扫你！", "hǎo a, wǒ sáo nǐ!", "好啊，我扫你！", "Sure, I'll scan your QR!", true, "3+3 sandhi: [我][扫你] → wǒ sáo nǐ!"),
                    ChatReplyOption("next", "太棒了，下次一起吃！", "太棒了，下次一起吃！", "tài bàng le, xiàcì yìqǐ chī!", "太棒了，下次一起吃！", "Awesome, let's eat again!", true, "一 → yì before 3rd-tone 起."),
                    ChatReplyOption("write", "我不會寫字。", "我不会写字。", "wǒ búhuì xiě zì.", "我不会写字。", "I can't write.", false, "Just scan the QR code!")
                ),
                turn2Groups = simpleLine("行！發個表情包打個招呼！", "行！发个表情包打个招呼！", "xíng! fā ge biǎoqíngbāo dǎ ge zhāohu!", true),
                turn2Tts = "行！发个表情包打个招呼！", turn2Reading = "xíng! fā ge biǎoqíngbāo dǎ ge zhāohu!",
                turn2English = "Deal! Send a sticker to say hi!",
                turn2Options = listOf(
                    ChatReplyOption("sent", "哈哈，發過去了！", "哈哈，发过去了！", "hāha, fā guòqu le!", "哈哈，发过去了！", "Haha, just sent it!", true, "Natural chat reply."),
                    ChatReplyOption("got", "收到！明天去哪兒玩兒？", "收到！明天去哪儿玩儿？", "shōudào! míngtiān qù nǎr wánr?", "收到！明天去哪儿玩儿？", "Got it! Where to tomorrow?", true, "Northern erhua combo: 哪儿玩儿.")
                ),
                bridgeTurn1 = BridgePreview("呢間餃子好正！不如加個微信啦？", "ni1 gaan1 gaau2 zi2 hou2 zeng3! bat1 jyu4 gaa1 go3 mei4 seon3 laa1?", "Mandarin 绝了 (jué le) = “unreal!” ↔ Cantonese 好正 (hou2 zeng3) = “awesome!”", "zh-HK"),
                bridgeTurn2 = BridgePreview("得！發個貼圖打聲招呼！", "dak1! faat3 go3 tip3 tou4 daa2 seng1 ziu1 fu1!", "Mandarin 表情包 (biǎoqíngbāo) = “meme sticker” ↔ Cantonese 貼圖 (tip3 tou4) = “sticker”", "zh-HK"),
                turn1SpeakerId = "M1_approved", turn2SpeakerId = "M1_approved",
                turn1ClipId = "ep14_t1_cmn", turn2ClipId = "ep14_t2_cmn",
                bridgeTurn1ClipId = "ep14_t1_yue", bridgeTurn2ClipId = "ep14_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_15", num = "15", title = "Power Bank Panic", zhLabel = "借充電寶",
            zhLabelReading = "jiè chōngdiànbǎo",
            zhLabelSc = "借充电宝",
            sceneHeader = "A-Mei · Wangfujing · 9:45 pm", senderName = "A-Mei", stampLabel = "BJ Pass",
            lineId = "line_bj", speakerId = "M1_approved", stampGlyph = "北",
            didYouKnow = DidYouKnowPill("dyk_ep15", "Why HK jokes about a \"urine bag\" (尿袋 niu6 doi2)", "HK Cantonese humorously calls a portable power bank 尿袋 (niu6 doi2, \"urine bag\") because the dangling cable reminded people of an IV bag! Mainland says 充电宝 (chōngdiànbǎo, \"charge treasure\") and Guangzhou also uses 充電寶 (chōngdiànbǎo).", "Slang"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("死啦，電話就嚟冇電！附近有冇尿袋呀？", "死啦，电话就嚟冇电！附近有冇尿袋呀？", "sei2 laa1, din6 waa2 zau6 lai4 mou5 din6! fu6 gan6 jau5 mou5 niu6 doi2 aa3?", false),
                turn1Tts = "死啦，電話就嚟冇電！附近有冇尿袋呀？", turn1Reading = "sei2 laa1, din6 waa2 zau6 lai4 mou5 din6! fu6 gan6 jau5 mou5 niu6 doi2 aa3?",
                turn1English = "Oh no, battery's dying! Any power bank nearby?",
                turn1Options = listOf(
                    ChatReplyOption("shop", "前面便利店有得借！", "前面便利店有得借！", "cin4 min6 bin6 lei6 dim3 jau5 dak1 ze3!", "前面便利店有得借！", "The convenience store ahead rents them!", true, "Very realistic across China & HK."),
                    ChatReplyOption("mine", "唔使慌，用我個啦！", "唔使慌，用我个啦！", "m4 sai2 fong1, jung6 ngo5 go3 laa1!", "唔使慌，用我個啦！", "Don't panic, use mine!", true, "Lifesaver friend move!"),
                    ChatReplyOption("umb", "我帶咗遮。", "我带咗遮。", "ngo5 daai3 zo2 ze1.", "我帶咗遮。", "I brought an umbrella.", false, "A-Mei needs battery juice, not rain gear!")
                ),
                turn2Groups = simpleLine("救返一命！下一站飛台北飲珍珠奶茶！", "救返一命！下一站飞台北饮珍珠奶茶！", "gau3 faan1 jat1 meng6! haa6 jat1 zaam6 fei1 toi4 bak1 jam2 zan1 zyu1 naai5 caa4!", false),
                turn2Tts = "救返一命！下一站飛台北飲珍珠奶茶！", turn2Reading = "gau3 faan1 jat1 meng6! haa6 jat1 zaam6 fei1 toi4 bak1 jam2 zan1 zyu1 naai5 caa4!",
                turn2English = "Life saved! Next stop Taipei for bubble tea!",
                turn2Options = listOf(
                    ChatReplyOption("go", "好期待呀，出發！", "好期待呀，出发！", "hou2 kei4 doi6 aa3, ceot1 faat3!", "好期待呀，出發！", "Can't wait — let's go!", true, "Line 3 complete!"),
                    ChatReplyOption("lotto", "記得對發票抽獎呀！", "记得对发票抽奖呀！", "gei3 dak1 deoi3 faat3 piu3 cau1 zoeng2 aa3!", "記得對發票抽獎呀！", "Remember the receipt lottery!", true, "Line 4 Taipei awaits!")
                ),
                bridgeTurn1 = BridgePreview("惨了，手机快没电了！附近有充电宝吗？", "cǎn le, shǒujī kuài méidiàn le! fùjìn yǒu chōngdiànbǎo ma?", "Cantonese 尿袋 (niu6 doi2) = “power bank (slang)” ↔ Mandarin 充电宝 (chōngdiànbǎo) = “power bank”", "zh-CN"),
                bridgeTurn2 = BridgePreview("救大命了！下一站飞台北喝珍珠奶茶！", "jiù dàmìng le! xià yí zhàn fēi Táiběi hē zhēnzhū nǎichá!", "Next stop: Line 4 Taipei — bubble tea and night markets!", "zh-CN"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep15_t1_yue", turn2ClipId = "ep15_t2_yue",
                bridgeTurn1ClipId = "ep15_t1_cmn", bridgeTurn2ClipId = "ep15_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("慘了，手機快沒電了！附近有充電寶嗎？", "惨了，手机快没电了！附近有充电宝吗？", "cǎn le, shǒujī kuài méidiàn le! fùjìn yǒu chōngdiànbǎo ma?", true),
                turn1Tts = "惨了，手机快没电了！附近有充电宝吗？", turn1Reading = "cǎn le, shǒujī kuài méidiàn le! fùjìn yǒu chōngdiànbǎo ma?",
                turn1English = "Oh no, battery's dying! Any power bank nearby?",
                turn1Options = listOf(
                    ChatReplyOption("shop", "前面便利店能借！", "前面便利店能借！", "qiánmiàn biànlìdiàn néng jiè!", "前面便利店能借！", "The convenience store ahead rents them!", true, "Handy travel phrase."),
                    ChatReplyOption("mine", "別慌，用我的吧！", "别慌，用我的吧！", "bié huāng, yòng wǒ de ba!", "别慌，用我的吧！", "Don't panic, use mine!", true, "Warm friend reply."),
                    ChatReplyOption("umb", "我帶了雨傘。", "我带了雨伞。", "wǒ dài le yǔsǎn.", "我带了雨伞。", "I brought an umbrella.", false, "Needs a charger, not an umbrella!")
                ),
                turn2Groups = simpleLine("救大命了！下一站飛台北喝珍珠奶茶！", "救大命了！下一站飞台北喝珍珠奶茶！", "jiù dàmìng le! xià yí zhàn fēi Táiběi hē zhēnzhū nǎichá!", true),
                turn2Tts = "救大命了！下一站飞台北喝珍珠奶茶！", turn2Reading = "jiù dàmìng le! xià yí zhàn fēi Táiběi hē zhēnzhū nǎichá!",
                turn2English = "Absolute lifesaver! Next stop Taipei for bubble tea!",
                turn2Options = listOf(
                    ChatReplyOption("go", "太期待了，出發！", "太期待了，出发！", "tài qīdài le, chūfā!", "太期待了，出发！", "Can't wait — let's go!", true, "Line 3 complete!"),
                    ChatReplyOption("lotto", "記得去對發票抽獎！", "记得去对发票抽奖！", "jìde qù duì fāpiào chōujiǎng!", "记得去对发票抽奖！", "Remember the receipt lottery!", true, "On to Line 4 Taipei!")
                ),
                bridgeTurn1 = BridgePreview("死啦，電話就嚟冇電！附近有冇尿袋呀？", "sei2 laa1, din6 waa2 zau6 lai4 mou5 din6! fu6 gan6 jau5 mou5 niu6 doi2 aa3?", "Mandarin 充电宝 (chōngdiànbǎo) = “power bank” ↔ Cantonese 尿袋 (niu6 doi2) = “power bank (slang)”", "zh-HK"),
                bridgeTurn2 = BridgePreview("救返一命！下一站飛台北飲珍珠奶茶！", "gau3 faan1 jat1 meng6! haa6 jat1 zaam6 fei1 toi4 bak1 jam2 zan1 zyu1 naai5 caa4!", "Next stop: Line 4 Taipei — bubble tea and night markets!", "zh-HK"),
                turn1SpeakerId = "M1_approved", turn2SpeakerId = "M1_approved",
                turn1ClipId = "ep15_t1_cmn", turn2ClipId = "ep15_t2_cmn",
                bridgeTurn1ClipId = "ep15_t1_yue", bridgeTurn2ClipId = "ep15_t2_yue"
            )
        )
    )

    val stories: List<PocketStory> = listOf(
        PocketStory(
            storyId = "story_wrong_gate_dumplings", level = StoryLevel.L2, genre = "Slice of Life",
            titleEn = "Wrong Gate, Best Dumplings", titleZh = "走錯胡同",
            titleZhSc = "走错胡同",
            titleReading = "zǒu cuò hútòng",
            setting = "Hutong · Beijing", readTimeMin = 2, lineId = "line_bj", cityTag = "BJ",
            hook = "A wrong turn down a quiet hutong leads straight to grandma's sizzling pan of dumplings.",
            paragraphs = listOf(
                StoryParagraph("wg_1", null, simpleLine("夜晚八點，阿美喺胡同入面蕩失路。", "夜晚八点，阿美喺胡同入面荡失路。", "je6 maan5 baat3 dim2, aa3 mei5 hai2 wu4 tung4 jap6 min6 dong6 sat1 lou6.", false), "夜晚八點，阿美喺胡同入面蕩失路。", simpleLine("晚上八點，阿美在胡同裡迷路了。", "晚上八点，阿美在胡同里迷路了。", "wǎnshang bā diǎn, Āměi zài hútòng lǐ mílù le.", true), "晚上八点，阿美在胡同里迷路了。", "At 8 pm, A-Mei got lost inside a hutong.", "Cantonese 蕩失路 (dong6 sat1 lou6) = “get lost” ↔ Mandarin 迷路 (mílù) = “get lost”", "wg_1_yue", "wg_1_cmn"),
                StoryParagraph("wg_2", "Auntie Zhang", simpleLine("妹妹，唔使驚！前面轉右就係地鐵站，食碟餃子頂住先？", "妹妹，唔使惊！前面转右就系地铁站，食碟饺子顶住先？", "mui4 mui2, m4 sai2 geng1! cin4 min6 zyun3 jau6 zau6 hai6 dei6 tit3 zaam6, sik6 dip2 gaau2 zi2 ding2 zyu6 sin1?", false), "妹妹，唔使驚！前面轉右就係地鐵站，食碟餃子頂住先？", simpleLine("姑娘，別慌！前面右拐就是地鐵站，先來盤餃子墊墊肚子？", "姑娘，别慌！前面右拐就是地铁站，先来盘饺子垫垫肚子？", "gūniang, bié huāng! qiánmiàn yòuguǎi jiù shì dìtiězhàn, xiān lái pán jiǎozi diàndian dùzi?", true), "姑娘，别慌！前面右拐就是地铁站，先来盘饺子垫垫肚子？", "Don't panic! Turn right ahead for the subway — want a plate of dumplings first?", "Cantonese 頂住先 (ding2 zyu6 sin1) = “tide you over” ↔ Mandarin 垫垫肚子 (diàndian dùzi) = “fill up a bit”", "wg_2_yue", "wg_2_cmn"),
                StoryParagraph("wg_3", "A-Mei", simpleLine("呢個先係北京最好食嘅驚喜！", "呢个先系北京最好食嘅惊喜！", "ni1 go3 sin1 hai6 bak1 ging1 zeoi3 hou2 sik6 ge3 ging1 hei2!", false), "呢個先係北京最好食嘅驚喜！", simpleLine("這才是北京最好吃的驚喜！", "这才是北京最好吃的惊喜！", "zhè cái shì Běijīng zuì hǎochī de jīngxǐ!", true), "这才是北京最好吃的惊喜！", "Turns out getting lost was Beijing's best surprise!", "Cantonese 先係 (sin1 hai6) = “is really” ↔ Mandarin 才是 (cái shì) = “is really”", "wg_3_yue", "wg_3_cmn")
            )
        ),
        PocketStory(
            storyId = "story_powerbank_rescue", level = StoryLevel.L1, genre = "Comedy",
            titleEn = "1% Battery Rescue", titleZh = "百分之一電量",
            titleZhSc = "百分之一电量",
            titleReading = "bǎifēn zhī yī diànliàng",
            setting = "Wangfujing · Beijing", readTimeMin = 2, lineId = "line_bj", cityTag = "BJ",
            hook = "One percent left — then the map goes dark right outside the exit.",
            paragraphs = listOf(
                StoryParagraph("pb_1", null, simpleLine("手機得返百分之一，地圖突然黑咗屏。", "手机得返百分之一，地图突然黑咗屏。", "sau2 gei1 dak1 faan1 baak3 fan6 zi1 jat1, dei6 tou4 dak6 jin4 hak1 zo2 ping4.", false), "手機得返百分之一，地圖突然黑咗屏。", simpleLine("手機只剩百分之一，地圖突然黑屏了。", "手机只剩百分之一，地图突然黑屏了。", "shǒujī zhǐ shèng bǎifēn zhī yī, dìtú tūrán hēipíng le.", true), "手机只剩百分之一，地图突然黑屏了。", "One percent left — then the map went black.", "Cantonese 得返 (dak1 faan1) = “only … left” ↔ Mandarin 只剩 (zhǐ shèng) = “only … left”", "pb_1_yue", "pb_1_cmn"),
                StoryParagraph("pb_2", "Clerk", simpleLine("掃呢度借尿袋，一個鐘三蚊。", "扫呢度借尿袋，一个钟三蚊。", "sou3 ni1 dou6 ze3 niu6 doi2, jat1 go3 zung1 saam1 man1.", false), "掃呢度借尿袋，一個鐘三蚊。", simpleLine("掃這兒借充電寶，一小時三塊錢。", "扫这儿借充电宝，一小时三块钱。", "sǎo zhèr jiè chōngdiànbǎo, yì xiǎoshí sān kuài qián.", true), "扫这儿借充电宝，一小时三块钱。", "Scan here to borrow a power bank — three yuan an hour.", "Cantonese 一個鐘 (jat1 go3 zung1) = “one hour” ↔ Mandarin 一小时 (yì xiǎoshí) = “one hour”; 尿袋 (niu6 doi2) = “power bank (slang)” ↔ 充电宝 (chōngdiànbǎo) = “power bank”", "pb_2_yue", "pb_2_cmn"),
                StoryParagraph("pb_3", "A-Mei", simpleLine("嘩，爭啲返唔到酒店，真係唔該晒！", "哗，争啲返唔到酒店，真系唔该晒！", "waa3, zaang1 di1 faan1 m4 dou3 zau2 dim3, zan1 hai6 m4 goi1 saai3!", false), "嘩，爭啲返唔到酒店，真係唔該晒！", simpleLine("哇，差點兒回不了酒店，太感謝了！", "哇，差点儿回不了酒店，太感谢了！", "wa, chàdiǎnr huí bu liǎo jiǔdiàn, tài gǎnxiè le!", true), "哇，差点儿回不了酒店，太感谢了！", "Whoa, almost couldn't get back — life saved!", "Cantonese 爭啲 (zaang1 di1) = “almost” ↔ Mandarin 差点儿 (chàdiǎnr) = “almost”; Mandarin 不了 (bu liǎo) = “can't”", "pb_3_yue", "pb_3_cmn")
            )
        )
    )

    val shareCards: List<BridgeSharePayload> = listOf(
        BridgeSharePayload("BJ · SLANG SHOCK", "尿袋 (HK slang)", "niu6 doi2", "充电宝", "充電寶", "chōngdiànbǎo", listOf("pee bag! (HK)", "charge treasure (CN)"), "“Portable power bank.”", "line_bj", "Slang", "sc_bj_pb_yue", "sc_bj_pb_cmn"),
        BridgeSharePayload("BJ · POLITE POWER", "你", "nei5", "您", "您", "nín", listOf("heart on top!", "everyday respect"), "“Respectful 'you' in Beijing.”", "line_bj", "Culture", "sc_bj_nin_yue", "sc_bj_nin_cmn"),
        BridgeSharePayload("BJ · SUBWAY", "借借", "ze3 ze3", "让一下儿", "讓一下兒", "ràng yíxiàr", listOf("borrow space", "yield a sec"), "“Excuse me, getting off!”", "line_bj", "Word Swap", "sc_bj_sub_yue", "sc_bj_sub_cmn"),
        BridgeSharePayload("BJ · DEAL!", "得！", "dak1", "行！", "行！", "xíng", listOf("1-syllable yes", "northern vibe"), "“Okay / sounds good!”", "line_bj", "Word Swap", "sc_bj_ok_yue", "sc_bj_ok_cmn"),
        BridgeSharePayload("BJ · AMAZING", "好正！", "hou2 zeng3", "绝了！", "絕了！", "jué le", listOf("unreal!", "awesome!"), "“Best food compliment.”", "line_bj", "Slang", "sc_bj_jue_yue", "sc_bj_jue_cmn"),
        BridgeSharePayload("BJ · INCLUSIVE WE", "我哋", "ngo5 dei6", "咱们", "咱們", "zánmen", listOf("includes YOU", "warm tone"), "“We (you and me together).”", "line_bj", "Grammar", "sc_bj_zan_yue", "sc_bj_zan_cmn")
    )

    val reviewCards: List<ReviewCardItem> = listOf(
        ReviewCardItem("rev_nin", "cmn_nin2", "Respect", ReviewCardSide("zh-HK", "nei5", "你", simpleLine("你", "你", "nei5", false), "rev_nin_yue"), ReviewCardSide("zh-CN", "nín", "您", simpleLine("您", "您", "nín", true), "rev_nin_cmn"), "You (polite / respectful)", "Cantonese uses 你 for everyone.", "Beijing uses 您 even with strangers & drivers.", "Mandarin: 您 (nín).", "Cantonese: 你 (nei5).", "line_bj", "ep_11", "Beijing"),
        ReviewCardItem("rev_xing", "cmn_xing2", "Daily", ReviewCardSide("zh-HK", "dak1", "得", simpleLine("得", "得", "dak1", false), "rev_xing_yue"), ReviewCardSide("zh-CN", "xíng", "行", simpleLine("行", "行", "xíng", true), "rev_xing_cmn"), "Okay / Deal / Works for me", "Cantonese counterpart: 得 (dak1).", "Northern Mandarin's signature 'OK!'.", "Mandarin: 行 (xíng).", "Cantonese: 得 (dak1).", "line_bj", "ep_11", null),
        ReviewCardItem("rev_zanmen", "cmn_zan2men", "Pronoun", ReviewCardSide("zh-HK", "ngo5 dei6", "我哋", simpleLine("我哋", "我哋", "ngo5 dei6", false), "rev_zanmen_yue"), ReviewCardSide("zh-CN", "zánmen", "咱们", simpleLine("咱們", "咱们", "zánmen", true), "rev_zanmen_cmn"), "We / us (including you!)", "Cantonese uses 我哋 for both.", "Always includes the listener.", "Mandarin: 咱们 (zánmen).", "Cantonese: 我哋 (ngo5 dei6).", "line_bj", "ep_12", "Beijing"),
        ReviewCardItem("rev_rangyixiar", "cmn_rang4", "Transit", ReviewCardSide("zh-HK", "ze3 ze3", "借借", simpleLine("借借", "借借", "ze3 ze3", false), "rev_rang_yue"), ReviewCardSide("zh-CN", "ràng yíxiàr", "让一下儿", simpleLine("讓一下兒", "让一下儿", "ràng yíxiàr", true), "rev_rang_cmn"), "Excuse me (stepping past)", "Literally 'borrow space'.", "Literally 'yield a moment'.", "Mandarin: 让一下儿.", "Cantonese: 借借.", "line_bj", "ep_13", null),
        ReviewCardItem("rev_meishir", "cmn_mei2shi4r", "Daily", ReviewCardSide("zh-HK", "mou5 si6", "冇事", simpleLine("冇事", "冇事", "mou5 si6", false), "rev_meishir_yue"), ReviewCardSide("zh-CN", "méishìr", "没事儿", simpleLine("沒事兒", "没事儿", "méishìr", true), "rev_meishir_cmn"), "No worries / all good", "Cantonese: 冇事 / 唔緊要.", "Effortless Beijing reassurance.", "Mandarin: 没事儿.", "Cantonese: 冇事.", "line_bj", "ep_13", null),
        ReviewCardItem("rev_juele", "cmn_jue2le", "Slang", ReviewCardSide("zh-HK", "hou2 zeng3", "好正", simpleLine("好正", "好正", "hou2 zeng3", false), "rev_juele_yue"), ReviewCardSide("zh-CN", "jué le", "绝了", simpleLine("絕了", "绝了", "jué le", true), "rev_juele_cmn"), "Unreal! / So good!", "Remember 正 = zeng3!", "Trendy compliment for food & moments.", "Mandarin: 绝了.", "Cantonese: 好正.", "line_bj", "ep_14", null),
        ReviewCardItem("rev_chongdianbao", "cmn_powerbank", "Slang Shock", ReviewCardSide("zh-HK", "niu6 doi2", "尿袋", simpleLine("尿袋", "尿袋", "niu6 doi2", false), "rev_pb_yue"), ReviewCardSide("zh-CN", "chōngdiànbǎo", "充电宝", simpleLine("充電寶", "充电宝", "chōngdiànbǎo", true), "rev_pb_cmn"), "Portable power bank", "Playful HK slang (GZ prefers 充電寶).", "Standard Mainland word.", "Mandarin: 充电宝.", "HK slang: 尿袋.", "line_bj", "ep_15", "HK Slang"),
        ReviewCardItem("rev_shifu", "cmn_shi1fu", "Respect", ReviewCardSide("zh-HK", "si1 gei1", "司機", simpleLine("司機", "司机", "si1 gei1", false), "rev_shifu_yue"), ReviewCardSide("zh-CN", "shīfu", "师傅", simpleLine("師傅", "师傅", "shīfu", true), "rev_shifu_cmn"), "Driver / skilled master", "Cantonese says 司機.", "Warm polite address for drivers & artisans.", "Mandarin: 师傅.", "Cantonese: 司機.", "line_bj", "ep_12", null)
    )
}
