package app.jadepass.data

/**
 * Line 4 — Taipei (台北 · 夜市便利店): Episodes 16–20, 2 Pocket Cinema stories,
 * 6 Bridge Share Cards (incl. TriBridge 土豆!), and 8 gated FSRS-6 Review cards.
 *
 * Includes ALL Linguistics & UX review patches (電子單/對發票, 一個胡椒餅, 滷土豆,
 * 拍條片, 深圳跟香港, 躲一下雨, 要統編嗎/有會員嗎, boba sugar ladder, zh-TW tags).
 */
object Line4Content {

    private fun simpleLine(textHk: String, textSc: String, reading: String, isMando: Boolean): List<WordGroup> =
        ToneLineParser.parseGroups(textHk, textSc, reading, isMando)

    val episodes: List<ChatEpisode> = listOf(
        ChatEpisode(
            episodeId = "ep_16", num = "16", title = "Bubble Tea Custom Order", zhLabel = "微糖去冰",
            zhLabelReading = "wéitáng qùbīng",
            sceneHeader = "Xiao Lin · Ximending · 2:10 pm", senderName = "Xiao Lin", stampLabel = "Boba",
            lineId = "line_tw", speakerId = "T1_xiao_lin", stampGlyph = "茶",
            didYouKnow = DidYouKnowPill("dyk_ep16", "Taiwan's boba sugar ladder + eco cup", "Full sugar 全糖 (quántáng) 100% · less sugar 少糖 (shǎotáng) 70% · half sugar 半糖 (bàntáng) 50% · light sugar 微糖 (wéitáng) 30% · one-tenth sugar 一分糖 (yìfēntáng) 10% · no sugar 無糖 (wútáng) 0%. Bringing your own reusable cup 環保杯 (huánbǎobēi) saves 5 TWD at almost every shop!", "Culture"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("歡迎光臨！請問要幾甜幾凍呀？", "欢迎光临！请问要几甜几冻呀？", "fun1 jing4 gwong1 lam4! cing2 man6 jiu3 gei2 tim4 gei2 dung3 aa3?", false),
                turn1Tts = "歡迎光臨！請問要幾甜幾凍呀？", turn1Reading = "fun1 jing4 gwong1 lam4! cing2 man6 jiu3 gei2 tim4 gei2 dung3 aa3?",
                turn1English = "Welcome! How sweet and how iced would you like?",
                turn1Options = listOf(
                    ChatReplyOption("wt", "一杯珍奶，少甜走冰！", "一杯珍奶，少甜走冰！", "jat1 bui1 zan1 naai5, siu2 tim4 zau2 bing1!", "一杯珍奶，少甜走冰！", "One boba, less sweet, no ice!", true, "HK classic!"),
                    ChatReplyOption("half", "半甜少冰，唔該！", "半甜少冰，唔该！", "bun3 tim4 siu2 bing1, m4 goi1!", "半甜少冰，唔該！", "Half sweet, less ice!", true, "Easy everyday order."),
                    ChatReplyOption("box", "我要一個飯盒。", "我要一个饭盒。", "ngo5 jiu3 jat1 go3 faan6 hap6.", "我要一個飯盒。", "One lunch box.", false, "You're at a boba counter!")
                ),
                turn2Groups = simpleLine("好呀！請問要唔要膠袋呀？", "好呀！请问要唔要胶袋呀？", "hou2 aa3! cing2 man6 jiu3 m4 jiu3 gaau1 doi2 aa3?", false),
                turn2Tts = "好呀！請問要唔要膠袋呀？", turn2Reading = "hou2 aa3! cing2 man6 jiu3 m4 jiu3 gaau1 doi2 aa3?",
                turn2English = "Got it! Need a plastic bag?",
                turn2Options = listOf(
                    ChatReplyOption("no", "唔使喇，唔該晒！", "唔使喇，唔该晒！", "m4 sai2 laa3, m4 goi1 saai3!", "唔使喇，唔該晒！", "No need, thanks!", true, "唔使 = no need."),
                    ChatReplyOption("cup", "我自備咗環保杯！", "我自备咗环保杯！", "ngo5 zi6 bei6 zo2 waan4 bou2 bui1!", "我自備咗環保杯！", "I brought my own cup!", true, "Eco move!")
                ),
                bridgeTurn1 = BridgePreview("歡迎光臨！請問甜度冰塊怎麼調整？", "huānyíng guānglín! qǐngwèn tiándù bīngkuài zěnme tiáozhěng?", "Cantonese 少甜走冰 (siu2 tim4 zau2 bing1) = “less sweet, no ice” ↔ Mandarin 微糖去冰 (wéitáng qùbīng) = “30% sugar, no ice”", "zh-TW"),
                bridgeTurn2 = BridgePreview("好喔！請問需要袋子嗎？", "hǎo o! qǐngwèn xūyào dàizi ma?", "Cantonese 呀 (aa3) = “soft particle” ↔ Mandarin 喔 (o) = “soft particle”; 膠袋 (gaau1 doi2) = “plastic bag” ↔ 袋子 (dàizi) = “bag”", "zh-TW"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep16_t1_yue", turn2ClipId = "ep16_t2_yue",
                bridgeTurn1ClipId = "ep16_t1_tw", bridgeTurn2ClipId = "ep16_t2_tw"
            ),
            mando = ChatLessonData(
                langTag = "zh-TW",
                turn1Groups = simpleLine("歡迎光臨！請問甜度冰塊怎麼調整？", "欢迎光临！请问甜度冰块怎么调整？", "huānyíng guānglín! qǐngwèn tiándù bīngkuài zěnme tiáozhěng?", true),
                turn1Tts = "歡迎光臨！請問甜度冰塊怎麼調整？", turn1Reading = "huānyíng guānglín! qǐngwèn tiándù bīngkuài zěnme tiáozhěng?",
                turn1English = "Welcome! How would you like your sweetness & ice?",
                turn1Options = listOf(
                    ChatReplyOption("wt", "一杯珍奶，微糖去冰！", "一杯珍奶，微糖去冰！", "yì bēi zhēnnǎi, wéitáng qùbīng!", "一杯珍奶，微糖去冰！", "One boba, 30% sugar, no ice!", true, "TW reads 微糖 as wéitáng (CN: wēitáng)!"),
                    ChatReplyOption("half", "半糖少冰，謝謝！", "半糖少冰，谢谢！", "bàntáng shǎobīng, xièxie!", "半糖少冰，谢谢！", "Half sugar, less ice!", true, "Classic TW drink line."),
                    ChatReplyOption("box", "我要一個便當。", "我要一个便当。", "wǒ yào yí ge biàndāng.", "我要一個便當。", "One bento box.", false, "You're at a boba shop!")
                ),
                turn2Groups = simpleLine("好喔！請問需要袋子嗎？", "好喔！请问需要袋子吗？", "hǎo o! qǐngwèn xūyào dàizi ma?", true),
                turn2Tts = "好喔！請問需要袋子嗎？", turn2Reading = "hǎo o! qǐngwèn xūyào dàizi ma?",
                turn2English = "Sure thing! Need a bag?",
                turn2Options = listOf(
                    ChatReplyOption("no", "不用，謝謝你喔！", "不用，谢谢你喔！", "búyòng, xièxie nǐ o!", "不用，谢谢你喔！", "No thanks!", true, "Warm Taiwan 喔!"),
                    ChatReplyOption("cup", "我有自備環保杯！", "我有自备环保杯！", "wǒ yǒu zìbèi huánbǎobēi!", "我有自备环保杯！", "I brought a reusable cup!", true, "Saves 5 TWD at most shops!")
                ),
                bridgeTurn1 = BridgePreview("歡迎光臨！請問要幾甜幾凍呀？", "fun1 jing4 gwong1 lam4! cing2 man6 jiu3 gei2 tim4 gei2 dung3 aa3?", "Mandarin 微糖去冰 (wéitáng qùbīng) = “30% sugar, no ice” ↔ Cantonese 少甜走冰 (siu2 tim4 zau2 bing1) = “less sweet, no ice”", "zh-HK"),
                bridgeTurn2 = BridgePreview("好呀！請問要唔要膠袋呀？", "hou2 aa3! cing2 man6 jiu3 m4 jiu3 gaau1 doi2 aa3?", "Mandarin 袋子 (dàizi) = “bag” ↔ Cantonese 膠袋 (gaau1 doi2) = “plastic bag”", "zh-HK"),
                turn1SpeakerId = "T1_xiao_lin", turn2SpeakerId = "T1_xiao_lin",
                turn1ClipId = "ep16_t1_tw", turn2ClipId = "ep16_t2_tw",
                bridgeTurn1ClipId = "ep16_t1_yue", bridgeTurn2ClipId = "ep16_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_17", num = "17", title = "7-ELEVEN Everything Counter", zhLabel = "便利商店",
            zhLabelReading = "biànlì shāngdiàn",
            sceneHeader = "Clerk · Taipei Main · 4:35 pm", senderName = "Xiao Lin", stampLabel = "Konbini",
            lineId = "line_tw", speakerId = "T1_xiao_lin", stampGlyph = "票",
            didYouKnow = DidYouKnowPill("dyk_ep17", "Taiwan's free receipt lottery (統一發票 tǒngyī fāpiào)", "Every receipt is a real lottery ticket drawn every 2 months (top prize: 10 million TWD!). At checkout, expect three rapid-fire questions: 發票要存載具嗎？ (fāpiào yào cún zàijù ma? — 'save the receipt to an e-receipt?'), 要統編嗎？ (yào tǒngbiān ma? — 'tax ID?'), and 有會員嗎？ (yǒu huìyuán ma? — 'loyalty member?').", "Culture"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("唔好意思，要唔要留電子收據？", "唔好意思，要唔要留电子收据？", "m4 hou2 ji3 si1, jiu3 m4 jiu3 lau4 din6 zi2 sau1 geoi3?", false),
                turn1Tts = "唔好意思，要唔要留電子收據？", turn1Reading = "m4 hou2 ji3 si1, jiu3 m4 jiu3 lau4 din6 zi2 sau1 geoi3?",
                turn1English = "Excuse me, save the receipt to an e-receipt app?",
                turn1Options = listOf(
                    ChatReplyOption("paper", "唔使，畀張紙本單我！", "唔使，畀张纸本单我！", "m4 sai2, bei2 zoeng1 zi2 bun2 daan1 ngo5!", "唔使，畀張紙本單我！", "No thanks, paper receipt please!", true, "So you can check lottery numbers!"),
                    ChatReplyOption("card", "可唔可以拍悠遊卡？", "可唔可以拍悠游卡？", "ho2 m4 ho2 ji5 paak3 jau4 jau4 kaa1?", "可唔可以拍悠遊卡？", "Can I tap my EasyCard?", true, "EasyCard ↔ HK 八達通!"),
                    ChatReplyOption("car", "我唔買車。", "我唔买车。", "ngo5 m4 maai5 ce1.", "我唔買車。", "I'm not buying a car.", false, "載具 means e-receipt barcode, not a vehicle!")
                ),
                turn2Groups = simpleLine("冇問題！祝你對發票中大獎呀！", "冇问题！祝你对发票中大奖呀！", "mou5 man6 tai4! zuk1 nei5 deoi3 faat3 piu3 zung3 daai6 zoeng2 aa3!", false),
                turn2Tts = "冇問題！祝你對發票中大獎呀！", turn2Reading = "mou5 man6 tai4! zuk1 nei5 deoi3 faat3 piu3 zung3 daai6 zoeng2 aa3!",
                turn2English = "No problem! Good luck winning the receipt lottery!",
                turn2Options = listOf(
                    ChatReplyOption("luck", "哈哈，承你貴言！", "哈哈，承你贵言！", "haa1 haa1, sing4 nei5 gwai3 jin4!", "哈哈，承你貴言！", "From your lips to luck's ears!", true, "Elegant idiom."),
                    ChatReplyOption("boba", "中咗請你飲珍奶！", "中咗请你饮珍奶！", "zung3 zo2 ceng2 nei5 jam2 zan1 naai5!", "中咗請你飲珍奶！", "If I win, boba's on me!", true, "中 = zung3 (win)!")
                ),
                bridgeTurn1 = BridgePreview("不好意思，發票要存載具嗎？", "bù hǎoyìsi, fāpiào yào cún zàijù ma?", "Cantonese 八達通 (baat3 daat6 tung1) = “Octopus card” ↔ Mandarin (TW) 悠遊卡 (Yōuyóukǎ) = “EasyCard”; 電子收據 (din6 zi2 sau1 geoi3) = “e-receipt” ↔ 載具 (zàijù) = “e-receipt code”", "zh-TW"),
                bridgeTurn2 = BridgePreview("沒問題！祝你對獎中大獎喔！", "méi wèntí! zhù nǐ duìjiǎng zhòng dàjiǎng o!", "Cantonese 中 (zung3) = “win!” ↔ Mandarin 中 (zhòng) = “win!”", "zh-TW"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep17_t1_yue", turn2ClipId = "ep17_t2_yue",
                bridgeTurn1ClipId = "ep17_t1_tw", bridgeTurn2ClipId = "ep17_t2_tw"
            ),
            mando = ChatLessonData(
                langTag = "zh-TW",
                turn1Groups = simpleLine("不好意思，發票要存載具嗎？", "不好意思，发票要存载具吗？", "bù hǎoyìsi, fāpiào yào cún zàijù ma?", true),
                turn1Tts = "不好意思，發票要存載具嗎？", turn1Reading = "bù hǎoyìsi, fāpiào yào cún zàijù ma?",
                turn1English = "Excuse me, save the receipt to your e-receipt barcode?",
                turn1Options = listOf(
                    ChatReplyOption("paper", "不用，給我紙本發票！", "不用，给我纸本发票！", "búyòng, gěi wǒ zhǐběn fāpiào!", "不用，給我紙本發票！", "No thanks, paper receipt please!", true, "Iconic TW travel moment!"),
                    ChatReplyOption("card", "可以幫我刷悠遊卡嗎？", "可以帮我刷悠游卡吗？", "kěyǐ bāng wǒ shuā Yōuyóukǎ ma?", "可以幫我刷悠遊卡嗎？", "Can I tap my EasyCard?", true, "EasyCard = Taiwan's Octopus card!"),
                    ChatReplyOption("car", "我不想買車。", "我不想买车。", "wǒ bù xiǎng mǎi chē.", "我不想買車。", "I'm not buying a car.", false, "載具 means e-receipt barcode here!")
                ),
                turn2Groups = simpleLine("沒問題！祝你對獎中大獎喔！", "没问题！祝你对奖中大奖喔！", "méi wèntí! zhù nǐ duìjiǎng zhòng dàjiǎng o!", true),
                turn2Tts = "沒問題！祝你對獎中大獎喔！", turn2Reading = "méi wèntí! zhù nǐ duìjiǎng zhòng dàjiǎng o!",
                turn2English = "No problem! Hope you win big on the lottery!",
                turn2Options = listOf(
                    ChatReplyOption("luck", "哈哈，借你吉言！", "哈哈，借你吉言！", "hāha, jiè nǐ jíyán!", "哈哈，借你吉言！", "From your lips to luck's ears!", true, "Warm & natural."),
                    ChatReplyOption("boba", "中了請你喝珍奶！", "中了请你喝珍奶！", "zhòng le qǐng nǐ hē zhēnnǎi!", "中了請你喝珍奶！", "If I win, boba's on me!", true, "中 = zhòng (win)!")
                ),
                bridgeTurn1 = BridgePreview("唔好意思，要唔要留電子收據？", "m4 hou2 ji3 si1, jiu3 m4 jiu3 lau4 din6 zi2 sau1 geoi3?", "Mandarin (TW) 載具 (zàijù) = “e-receipt code” ↔ Cantonese 電子收據 (din6 zi2 sau1 geoi3) = “e-receipt”", "zh-HK"),
                bridgeTurn2 = BridgePreview("冇問題！祝你對發票中大獎呀！", "mou5 man6 tai4! zuk1 nei5 deoi3 faat3 piu3 zung3 daai6 zoeng2 aa3?", "Mandarin (TW) 對獎 (duìjiǎng) = “check the lottery” ↔ Cantonese 對發票 (deoi3 faat3 piu3) = “check the lottery”", "zh-HK"),
                turn1SpeakerId = "T1_xiao_lin", turn2SpeakerId = "T1_xiao_lin",
                turn1ClipId = "ep17_t1_tw", turn2ClipId = "ep17_t2_tw",
                bridgeTurn1ClipId = "ep17_t1_yue", bridgeTurn2ClipId = "ep17_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_18", num = "18", title = "MRT vs Subway", zhLabel = "捷運怎麼走",
            zhLabelReading = "jiéyùn zěnme zǒu",
            zhLabelSc = "捷运怎么走",
            sceneHeader = "Traveler · Zhongshan · 6:05 pm", senderName = "Traveler", stampLabel = "MRT",
            lineId = "line_tw", speakerId = "T1_xiao_lin", stampGlyph = "捷",
            didYouKnow = DidYouKnowPill("dyk_ep18", "Taiwan's superpower reply: 不會! (búhuì, 'no trouble!')", "Mainland China says 不客气 (bú kèqi) for \"you're welcome\" — Taiwan says 不會! (búhuì, literally \"won't / no trouble!\") ten times more often. Try it and watch locals smile!", "Culture"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("請問地鐵站點行呀？", "请问地铁站点行呀？", "cing2 man6 dei6 tit3 zaam6 dim2 haang4 aa3?", false),
                turn1Tts = "請問地鐵站點行呀？", turn1Reading = "cing2 man6 dei6 tit3 zaam6 dim2 haang4 aa3?",
                turn1English = "Excuse me, how do I get to the subway station?",
                turn1Options = listOf(
                    ChatReplyOption("go", "直行轉右就到囉！", "直行转右就到啰！", "zik6 haang4 zyun3 jau6 zau6 dou3 lo1!", "直行轉右就到囉！", "Go straight and turn right!", true, "Clean direction line."),
                    ChatReplyOption("water", "記得入去唔好飲水！", "记得入去唔好饮水！", "gei3 dak1 jap6 heoi3 m4 hou2 jam2 seoi2!", "記得入去唔好飲水！", "Remember: no drinking inside Taipei MRT!", true, "Strict & famous MRT rule!"),
                    ChatReplyOption("name", "我唔知你叫咩名。", "我唔知你叫咩名。", "ngo5 m4 zi1 nei5 giu3 me1 meng2.", "我唔知你叫咩名。", "I don't know your name.", false, "They asked for directions!")
                ),
                turn2Groups = simpleLine("真㗎？唔該提我，爭啲畀人罰錢！", "真㗎？唔该提我，争啲畀人罚钱！", "zan1 gaa3? m4 goi1 tai4 ngo5, zaang1 di1 bei2 jan4 fat6 cin4*2!", false),
                turn2Tts = "真㗎？唔該提我，爭啲畀人罰錢！", turn2Reading = "zan1 gaa3? m4 goi1 tai4 ngo5, zaang1 di1 bei2 jan4 fat6 cin4*2!",
                turn2English = "Really? Thanks — almost got fined!",
                turn2Options = listOf(
                    ChatReplyOption("yw", "唔使客氣，玩得開心啲！", "唔使客气，玩得开心啲！", "m4 sai2 haak3 hei3, waan2 dak1 hoi1 sam1 di1!", "唔使客氣，玩得開心啲！", "No problem, have fun!", true, "Warm close."),
                    ChatReplyOption("ok", "唔使多謝啦！", "唔使多谢啦！", "m4 sai2 do1 ze6 laa1!", "唔使多謝啦！", "Don't mention it!", true, "Natural reply.")
                ),
                bridgeTurn1 = BridgePreview("請問一下，捷運站怎麼走？", "qǐngwèn yíxià, jiéyùn zhàn zěnme zǒu?", "Cantonese 地鐵 (dei6 tit3) = “metro” ↔ Mandarin (TW) 捷運 (jiéyùn) = “MRT”", "zh-TW"),
                bridgeTurn2 = BridgePreview("真的嗎？謝謝提醒，差點被罰錢！", "zhēn de ma? xièxie tíxǐng, chàdiǎn bèi fáqián!", "Cantonese 爭啲 (zaang1 di1) = “almost” ↔ Mandarin 差點 (chàdiǎn) = “almost”; 罰錢 (fat6 cin4*2) = “get fined” ↔ 罚钱 fáqián (cin4*2) = “get fined”", "zh-TW"),
                turn1SpeakerId = "A1_male_clear", turn2SpeakerId = "A1_male_clear",
                turn1ClipId = "ep18_t1_yue", turn2ClipId = "ep18_t2_yue",
                bridgeTurn1ClipId = "ep18_t1_tw", bridgeTurn2ClipId = "ep18_t2_tw"
            ),
            mando = ChatLessonData(
                langTag = "zh-TW",
                turn1Groups = simpleLine("請問一下，捷運站怎麼走？", "请问一下，捷运站怎么走？", "qǐngwèn yíxià, jiéyùn zhàn zěnme zǒu?", true),
                turn1Tts = "請問一下，捷運站怎麼走？", turn1Reading = "qǐngwèn yíxià, jiéyùn zhàn zěnme zǒu?",
                turn1English = "Excuse me, how do I get to the MRT station?",
                turn1Options = listOf(
                    ChatReplyOption("go", "直走右轉就到囉！", "直走右转就到啰！", "zhí zǒu yòu zhuǎn jiù dào lo!", "直走右轉就到囉！", "Straight ahead, turn right!", true, "Gentle TW 囉!"),
                    ChatReplyOption("water", "搭捷運超方便，記得別喝水！", "搭捷运超方便，记得别喝水！", "dā jiéyùn chāo fāngbiàn, jìde bié hē shuǐ!", "搭捷運超方便，記得別喝水！", "Super handy — just no water inside!", true, "Famous MRT fine rule!"),
                    ChatReplyOption("name", "我不知道你叫什麼。", "我不知道你叫什么。", "wǒ bù zhīdào nǐ jiào shénme.", "我不知道你叫什麼。", "I don't know your name.", false, "Give directions to the MRT!")
                ),
                turn2Groups = simpleLine("真的嗎？謝謝提醒，差點被罰錢！", "真的吗？谢谢提醒，差点被罚钱！", "zhēn de ma? xièxie tíxǐng, chàdiǎn bèi fáqián!", true),
                turn2Tts = "真的嗎？謝謝提醒，差點被罰錢！", turn2Reading = "zhēn de ma? xièxie tíxǐng, chàdiǎn bèi fáqián!",
                turn2English = "Really? Thanks — almost got fined!",
                turn2Options = listOf(
                    ChatReplyOption("yw", "不會啦，祝你玩得開心！", "不会啦，祝你玩得开心！", "búhuì la, zhù nǐ wán de kāixīn!", "不會啦，祝你玩得開心！", "No problem at all — have fun!", true, "Signature TW 不會!"),
                    ChatReplyOption("ok", "不用客氣喔！", "不用客气喔！", "búyòng kèqì o!", "不用客氣喔！", "Don't mention it!", true, "TW standard: kèqì (CN: kèqi)!")
                ),
                bridgeTurn1 = BridgePreview("請問地鐵站點行呀？", "cing2 man6 dei6 tit3 zaam6 dim2 haang4 aa3?", "Mandarin (TW) 捷運 (jiéyùn) = “MRT” ↔ Cantonese 地鐵 (dei6 tit3) = “metro”", "zh-HK"),
                bridgeTurn2 = BridgePreview("真㗎？唔該提我，爭啲畀人罰錢！", "zan1 gaa3? m4 goi1 tai4 ngo5, zaang1 di1 bei2 jan4 fat6 cin4*2!", "Mandarin 差點 (chàdiǎn) = “almost” ↔ Cantonese 爭啲 (zaang1 di1) = “almost”", "zh-HK"),
                turn1SpeakerId = "T1_xiao_lin", turn2SpeakerId = "T1_xiao_lin",
                turn1ClipId = "ep18_t1_tw", turn2ClipId = "ep18_t2_tw",
                bridgeTurn1ClipId = "ep18_t1_yue", bridgeTurn2ClipId = "ep18_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_19", num = "19", title = "Night Market Mix-Up", zhLabel = "土豆是花生？",
            zhLabelReading = "tǔdòu shì huāshēng?",
            sceneHeader = "Xiao Lin · Raohe Night Market · 7:50 pm", senderName = "Xiao Lin", stampLabel = "Night Mkt",
            lineId = "line_tw", speakerId = "T1_xiao_lin", stampGlyph = "豆",
            didYouKnow = DidYouKnowPill("dyk_ep19", "The legendary 土豆 (tǔdòu, 'potato/peanut') triple false friend", "Taiwan uses BOTH 土豆 (tǔdòu, peanut) and 花生 (huāshēng, peanut) for PEANUTS (potato = 馬鈴薯 mǎlíngshǔ). Mainland China uses 土豆 (tǔdòu, potato) for POTATO (peanut = 花生 huāshēng). Hong Kong & Guangzhou say 薯仔 (syu4 zai2, potato) for potato!", "Linguistics"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("食唔食呢間滷花生，再買個胡椒餅？", "食唔食呢间卤花生，再买个胡椒饼？", "sik6 m4 sik6 ni1 gaan1 lou5 faa1 sang1, zoi3 maai5 go3 wu4 ziu1 beng2?", false),
                turn1Tts = "食唔食呢間滷花生，再買個胡椒餅？", turn1Reading = "sik6 m4 sik6 ni1 gaan1 lou5 faa1 sang1, zoi3 maai5 go3 wu4 ziu1 beng2?",
                turn1English = "Want braised peanuts here, plus a pepper bun?",
                turn1Options = listOf(
                    ChatReplyOption("wait", "等等，台灣叫花生做土豆㗎？", "等等，台湾叫花生做土豆㗎？", "dang2 dang2, toi4 waan1 giu3 faa1 sang1 zou6 tou2 dau2 gaa3?", "等等，台灣叫花生做土豆㗎？", "Wait — Taiwan calls peanuts 土豆?!", true, "Changed tone: dau6→dau2 (tou2 dau6*2)!"),
                    ChatReplyOption("yes", "超正！我要一個胡椒餅！", "超正！我要一个胡椒饼！", "ciu1 zeng3! ngo5 jiu3 jat1 go3 wu4 ziu1 beng2!", "超正！我要一個胡椒餅！", "Awesome — one pepper bun!", true, "Counted individually with 個!"),
                    ChatReplyOption("pot", "我要兩個薯仔。", "我要两个薯仔。", "ngo5 jiu3 loeng5 go3 syu4 zai2.", "我要兩個薯仔。", "Two potatoes please.", false, "土豆 means peanut in Taiwan, not 薯仔!")
                ),
                turn2Groups = simpleLine("係呀！喺內地薯仔先叫土豆！", "系呀！喺内地薯仔先叫土豆！", "hai6 aa3! hai2 noi6 dei6 syu4 zai2 sin1 giu3 tou2 dau2!", false),
                turn2Tts = "係呀！喺內地薯仔先叫土豆！", turn2Reading = "hai6 aa3! hai2 noi6 dei6 syu4 zai2 sin1 giu3 tou2 dau2!",
                turn2English = "Yes! On the Mainland, potatoes are called 土豆!",
                turn2Options = listOf(
                    ChatReplyOption("phew", "好彩冇叫錯，好好笑！", "好彩冇叫错，好好笑！", "hou2 coi2 mou5 giu3 co3, hou2 hou2 siu3!", "好彩冇叫錯，好好笑！", "Glad I didn't mix it up!", true, "好彩 = luckily in Cantonese."),
                    ChatReplyOption("aha", "原來係咁，學到嘢喇！", "原来系咁，学到嘢喇！", "jyun4 loi4 hai6 gam2, hok6 dou2 je5 laa3!", "原來係咁，學到嘢喇！", "Oh that explains it — learned something!", true, "學到嘢 = learned something cool!")
                ),
                bridgeTurn1 = BridgePreview("要不要吃這家滷土豆，再買個胡椒餅？", "yào bú yào chī zhè jiā lǔ tǔdòu, zài mǎi ge hújiāobǐng?", "Mandarin (TW) 土豆 (tǔdòu) = “peanut” ↔ Cantonese 花生 (faa1 sang1) = “peanut” — CN = “potato”!", "zh-TW"),
                bridgeTurn2 = BridgePreview("對啊！在大陸馬鈴薯才叫土豆喔！", "duì a! zài dàlù mǎlíngshǔ cái jiào tǔdòu o!", "Cantonese (HK) 薯仔 (syu4 zai2) = “potato” ↔ Mandarin (TW) 馬鈴薯 (mǎlíngshǔ) = “potato” ↔ Mandarin (CN) 土豆 (tǔdòu) = “potato”", "zh-TW"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep19_t1_yue", turn2ClipId = "ep19_t2_yue",
                bridgeTurn1ClipId = "ep19_t1_tw", bridgeTurn2ClipId = "ep19_t2_tw"
            ),
            mando = ChatLessonData(
                langTag = "zh-TW",
                turn1Groups = simpleLine("要不要吃這家滷土豆，再買個胡椒餅？", "要不要吃这家卤土豆，再买个胡椒饼？", "yào bú yào chī zhè jiā lǔ tǔdòu, zài mǎi ge hújiāobǐng?", true),
                turn1Tts = "要不要吃這家滷土豆，再買個胡椒餅？", turn1Reading = "yào bú yào chī zhè jiā lǔ tǔdòu, zài mǎi ge hújiāobǐng?",
                turn1English = "Want braised peanuts here, plus a pepper bun?",
                turn1Options = listOf(
                    ChatReplyOption("wait", "等等，土豆在這裡是花生嗎？", "等等，土豆在这里是花生吗？", "děngděng, tǔdòu zài zhèlǐ shì huāshēng ma?", "等等，土豆在這裡是花生嗎？", "Wait — 土豆 means peanut here?!", true, "False friend nailed!"),
                    ChatReplyOption("yes", "超讚！我要一個胡椒餅！", "超赞！我要一个胡椒饼！", "chāo zàn! wǒ yào yí ge hújiāobǐng!", "超讚！我要一個胡椒餅！", "Awesome — one pepper bun!", true, "讚 (zàn) = classic TW praise!"),
                    ChatReplyOption("pot", "我要兩個馬鈴薯。", "我要两个马铃薯。", "wǒ yào liǎng ge mǎlíngshǔ.", "我要兩個馬鈴薯。", "Two potatoes please.", false, "土豆 is peanut in Taiwan!")
                ),
                turn2Groups = simpleLine("對啊！在大陸馬鈴薯才叫土豆喔！", "对啊！在大陆马铃薯才叫土豆喔！", "duì a! zài dàlù mǎlíngshǔ cái jiào tǔdòu o!", true),
                turn2Tts = "對啊！在大陸馬鈴薯才叫土豆喔！", turn2Reading = "duì a! zài dàlù mǎlíngshǔ cái jiào tǔdòu o!",
                turn2English = "Yes! On the Mainland, potatoes are called 土豆!",
                turn2Options = listOf(
                    ChatReplyOption("phew", "好險沒點錯，好好笑！", "好险没点错，好好笑！", "hǎoxiǎn méi diǎn cuò, hǎo hǎoxiào!", "好險沒點錯，好好笑！", "Good thing I didn't order wrong!", true, "好險 = whew/luckily in TW."),
                    ChatReplyOption("aha", "原來如此，學到了！", "原来如此，学到了！", "yuánlái rúcǐ, xuédào le!", "原來如此，學到了！", "Learned something new!", true, "Great curiosity payoff.")
                ),
                bridgeTurn1 = BridgePreview("食唔食呢間滷花生，再買個胡椒餅？", "sik6 m4 sik6 ni1 gaan1 lou5 faa1 sang1, zoi3 maai5 go3 wu4 ziu1 beng2?", "Mandarin (TW) 土豆 (tǔdòu) = “peanut” ↔ Cantonese 花生 (faa1 sang1) = “peanut”", "zh-HK"),
                bridgeTurn2 = BridgePreview("係呀！喺內地薯仔先叫土豆！", "hai6 aa3! hai2 noi6 dei6 syu4 zai2 sin1 giu3 tou2 dau2!", "Mandarin (TW) 馬鈴薯 (mǎlíngshǔ) = “potato” ↔ Cantonese 薯仔 (syu4 zai2) = “potato”", "zh-HK"),
                turn1SpeakerId = "T1_xiao_lin", turn2SpeakerId = "T1_xiao_lin",
                turn1ClipId = "ep19_t1_tw", turn2ClipId = "ep19_t2_tw",
                bridgeTurn1ClipId = "ep19_t1_yue", bridgeTurn2ClipId = "ep19_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_20", num = "20", title = "Passport Complete & Teaser", zhLabel = "下次見！",
            zhLabelReading = "xiàcì jiàn!",
            zhLabelSc = "下次见！",
            sceneHeader = "A-Mei & Xiao Lin · Elephant Mt. · 9:10 pm", senderName = "Xiao Lin", stampLabel = "TW Pass",
            lineId = "line_tw", speakerId = "T1_xiao_lin", stampGlyph = "台",
            didYouKnow = DidYouKnowPill("dyk_ep20", "4 cities bridged — one connected language map", "One idea shifts naturally across cities: video clip — 影片 (yǐngpiàn, TW) / 视频 (shìpín, CN) / 條片 (tiu4 pin2, HK); metro — 捷運 (jiéyùn, TW) / 地鐵 (dìtiě / dei6 tit3); fridge — 雪櫃 (syut3 gwai6, HK) / 冰箱 (bīngxiāng, CN)! Next stop: Line 5 Cross-Border & Slang.", "Culture"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("呢個夜景超正，拍唔拍條片？", "呢个夜景超正，拍唔拍条片？", "ni1 go3 je6 ging2 ciu1 zeng3, paak3 m4 paak3 tiu4 pin2?", false),
                turn1Tts = "呢個夜景超正，拍唔拍條片？", turn1Reading = "ni1 go3 je6 ging2 ciu1 zeng3, paak3 m4 paak3 tiu4 pin2?",
                turn1English = "This night view is epic — shoot a video clip?",
                turn1Options = listOf(
                    ChatReplyOption("send", "拍！send 入群組威下先！", "拍！send 入群组威下先！", "paak3! send jap6 kwan4 zou2 wai1 haa5 sin1!", "拍！send 入群組威下先！", "Yes — send it to the group chat!", true, "Classic HK code-switch!"),
                    ChatReplyOption("thx", "好呀，多謝你帶我玩！", "好呀，多谢你带我玩！", "hou2 aa3, do1 ze6 nei5 daai3 ngo5 waan2!", "好呀，多謝你帶我玩！", "Thanks for showing me around!", true, "Warm friendship close."),
                    ChatReplyOption("ret", "我要退貨。", "我要退货。", "ngo5 jiu3 teoi3 fo3.", "我要退貨。", "I want a refund.", false, "The Taipei 101 view is free!")
                ),
                turn2Groups = simpleLine("唔使！下次一齊去深圳同香港跨城玩！", "唔使！下次一齐去深圳同香港跨城玩！", "m4 sai2! haa6 ci3 jat1 cai4 heoi3 sam1 zan3 tung4 hoeng1 gong2 kwaa3 sing4 waan2!", false),
                turn2Tts = "唔使！下次一齊去深圳同香港跨城玩！", turn2Reading = "m4 sai2! haa6 ci3 jat1 cai4 heoi3 sam1 zan3 tung4 hoeng1 gong2 kwaa3 sing4 waan2!",
                turn2English = "No need! Next time Shenzhen & HK together!",
                turn2Options = listOf(
                    ChatReplyOption("deal", "一言為定！", "一言为定！", "jat1 jin4 wai4 ding6!", "一言為定！", "It's a deal!", true, "Line 4 complete!"),
                    ChatReplyOption("bye", "下次見，拜拜！", "下次见，拜拜！", "haa6 ci3 gin3, baai1 baai3!", "下次見，拜拜！", "See you next time!", true, "On to Line 5 finale!")
                ),
                bridgeTurn1 = BridgePreview("這個夜景超讚，要不要拍個影片？", "zhège yèjǐng chāo zàn, yào bú yào pāi ge yǐngpiàn?", "Cantonese (HK) 條片 (tiu4 pin2) = “video clip” ↔ Mandarin (TW) 影片 (yǐngpiàn) = “video clip” ↔ Mandarin (CN) 视频 (shìpín) = “video clip”", "zh-TW"),
                bridgeTurn2 = BridgePreview("不會！下次一起去深圳跟香港玩！", "búhuì! xiàcì yìqǐ qù Shēnzhèn gēn Xiānggǎng wán!", "Next stop: Line 5 — the Shenzhen–HK border hop!", "zh-TW"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep20_t1_yue", turn2ClipId = "ep20_t2_yue",
                bridgeTurn1ClipId = "ep20_t1_tw", bridgeTurn2ClipId = "ep20_t2_tw"
            ),
            mando = ChatLessonData(
                langTag = "zh-TW",
                turn1Groups = simpleLine("這個夜景超讚，要不要拍支影片？", "这个夜景超赞，要不要拍支影片？", "zhège yèjǐng chāo zàn, yào bú yào pāi zhī yǐngpiàn?", true),
                turn1Tts = "這個夜景超讚，要不要拍支影片？", turn1Reading = "zhège yèjǐng chāo zàn, yào bú yào pāi zhī yǐngpiàn?",
                turn1English = "This night view is amazing — shoot a video?",
                turn1Options = listOf(
                    ChatReplyOption("send", "拍！我要傳到群組炫耀！", "拍！我要传到群组炫耀！", "pāi! wǒ yào chuán dào qúnzǔ xuànyào!", "拍！我要傳到群組炫耀！", "Yes — brag in the group chat!", true, "Fun social phrase."),
                    ChatReplyOption("thx", "好喔，謝謝你帶我玩！", "好喔，谢谢你带我玩！", "hǎo o, xièxie nǐ dài wǒ wán!", "好喔，謝謝你帶我玩！", "Thanks for showing me around!", true, "Warm close."),
                    ChatReplyOption("ret", "我要退貨。", "我要退货。", "wǒ yào tuìhuò.", "我要退貨。", "I want a refund.", false, "Enjoy the free night view!")
                ),
                turn2Groups = simpleLine("不會！下次一起去深圳跟香港玩！", "不会！下次一起去深圳跟香港玩！", "búhuì! xiàcì yìqǐ qù Shēnzhèn gēn Xiānggǎng wán!", true),
                turn2Tts = "不會！下次一起去深圳跟香港玩！", turn2Reading = "búhuì! xiàcì yìqǐ qù Shēnzhèn gēn Xiānggǎng wán!",
                turn2English = "No trouble! Next time Shenzhen & HK together!",
                turn2Options = listOf(
                    ChatReplyOption("deal", "一言為定！", "一言为定！", "yìyán wéidìng!", "一言為定！", "It's a deal!", true, "Line 4 complete!"),
                    ChatReplyOption("bye", "下次見，拜拜！", "下次见，拜拜！", "xiàcì jiàn, bāibāi!", "下次見，拜拜！", "See you next time!", true, "On to Line 5 finale!")
                ),
                bridgeTurn1 = BridgePreview("呢個夜景超正，拍唔拍條片？", "ni1 go3 je6 ging2 ciu1 zeng3, paak3 m4 paak3 tiu4 pin2?", "Mandarin (TW) 影片 (yǐngpiàn) = “video clip” ↔ Cantonese 條片 (tiu4 pin2) = “video clip”", "zh-HK"),
                bridgeTurn2 = BridgePreview("唔使！下次一齊去深圳同香港玩！", "m4 sai2! haa6 ci3 jat1 cai4 heoi3 sam1 zan3 tung4 hoeng1 gong2 waan2!", "Next stop: Line 5 — the Shenzhen–HK border hop!", "zh-HK"),
                turn1SpeakerId = "T1_xiao_lin", turn2SpeakerId = "T1_xiao_lin",
                turn1ClipId = "ep20_t1_tw", turn2ClipId = "ep20_t2_tw",
                bridgeTurn1ClipId = "ep20_t1_yue", bridgeTurn2ClipId = "ep20_t2_yue"
            )
        )
    )

    val stories: List<PocketStory> = listOf(
        PocketStory(
            storyId = "story_night_market_rain", level = StoryLevel.L1, genre = "Slice of Life",
            titleEn = "Umbrella Under the Red Lantern", titleZh = "夜市小雨",
            titleReading = "yèshì xiǎoyǔ",
            setting = "Raohe · Taipei", readTimeMin = 2, lineId = "line_tw", cityTag = "TW",
            hook = "A warm summer drizzle brings everyone closer under the glowing night-market awnings.",
            paragraphs = listOf(
                StoryParagraph("nm_1", null, simpleLine("突然落微雨，夜市入面大家都開遮。", "突然落微雨，夜市入面大家都开遮。", "dak6 jin4 lok6 mei4 jyu5, je6 si5 jap6 min6 daai6 gaa1 dou1 hoi1 ze1.", false), "突然落微雨，夜市入面大家都開遮。", simpleLine("突然飄小雨，夜市裡大家都撐起傘。", "突然飘小雨，夜市里大家都撑起伞。", "tūrán piāo xiǎoyǔ, yèshì lǐ dàjiā dōu chēng qǐ sǎn.", true), "突然飄小雨，夜市裡大家都撐起傘。", "A light drizzle starts, and umbrellas open across the night market.", "Cantonese 開遮 (hoi1 ze1) = “open an umbrella” ↔ Mandarin 撐起傘 (chēng qǐ sǎn) = “open an umbrella”", "nm_1_yue", "nm_1_cmn", "zh-TW"),
                StoryParagraph("nm_2", "Xiao Lin", simpleLine("唔好意思，借個位避一避雨，呢檔飯盒超好食！", "唔好意思，借个位避一避雨，呢档饭盒超好食！", "m4 hou2 ji3 si1, ze3 go3 wai2 bei6 jat1 bei6 jyu5, ni1 dong3 faan6 hap6 ciu1 hou2 sik6!", false), "唔好意思，借個位避一避雨，呢檔飯盒超好食！", simpleLine("不好意思，借我躲一下雨，這攤便當超好吃！", "不好意思，借我躲一下雨，这摊便当超好吃！", "bù hǎoyìsi, jiè wǒ duǒ yíxià yǔ, zhè tān biàndāng chāo hǎochī!", true), "不好意思，借我躲一下雨，這攤便當超好吃！", "Excuse me, let me duck out of the rain — this bento stall is amazing!", "Cantonese 飯盒 (faan6 hap6) = “lunch box” ↔ Mandarin 便當 (biàndāng) = “bento box”", "nm_2_yue", "nm_2_cmn", "zh-TW"),
                StoryParagraph("nm_3", "A-Mei", simpleLine("停雨前食啖先，旅行就係要咁！", "停雨前食啖先，旅行就系要咁！", "ting4 jyu5 cin4 sik6 daam6 sin1, leoi5 hang4 zau6 hai6 jiu3 gam2!", false), "停雨前食啖先，旅行就係要咁！", simpleLine("雨停前先吃一口，旅行就是要這樣！", "雨停前先吃一口，旅行就是要这样！", "yǔ tíng qián xiān chī yì kǒu, lǚxíng jiù shì yào zhèyàng!", true), "雨停前先吃一口，旅行就是要這樣！", "A bite before the rain stops — that's what travel is all about!", "Cantonese 食啖先 (sik6 daam6 sin1) = “take a bite first” ↔ Mandarin 先吃一口 (xiān chī yì kǒu) = “take a bite first”", "nm_3_yue", "nm_3_cmn", "zh-TW")
            )
        ),
        PocketStory(
            storyId = "story_midnight_711", level = StoryLevel.L2, genre = "Everyday",
            titleEn = "Midnight at 7-ELEVEN", titleZh = "半夜便利店",
            titleReading = "bànyè biànlì shāngdiàn",
            setting = "Taipei · TW", readTimeMin = 2, lineId = "line_tw", cityTag = "TW",
            hook = "At midnight in Taipei, one glowing corner store can basically run your whole life.",
            paragraphs = listOf(
                StoryParagraph("m7_1", null, simpleLine("半夜十二點，台北嘅便利店仲著住燈。", "半夜十二点，台北嘅便利店仲著住灯。", "bun3 je6 sap6 ji6 dim2, toi4 bak1 ge3 bin6 lei6 dim3 zung6 zoek6 zyu6 dang1.", false), "半夜十二點，台北嘅便利店仲著住燈。", simpleLine("半夜十二點，台北的便利商店還亮著燈。", "半夜十二点，台北的便利商店还亮着灯。", "bànyè shí'èr diǎn, Táiběi de biànlì shāngdiàn hái liàng zhe dēng.", true), "半夜十二點，台北的便利商店還亮著燈。", "At midnight, Taipei's convenience store still glows brightly.", "Cantonese 著住燈 (zoek6 zyu6 dang1) = “light is on” ↔ Mandarin 亮著燈 (liàng zhe dēng) = “light is on”", "m7_1_yue", "m7_1_cmn", "zh-TW"),
                StoryParagraph("m7_2", "Xiao Lin", simpleLine("可以寄件、印嘢、交電費，仲有得買宵夜！", "可以寄件、印嘢、交电费，仲有得买宵夜！", "ho2 ji5 gei3 gin6, jan3 je5, gaau1 din6 fai3, zung6 jau5 dak1 maai5 siu1 je6!", false), "可以寄件、印嘢、交電費，仲有得買宵夜！", simpleLine("可以寄包裹、印文件、繳電費，還能買宵夜！", "可以寄包裹、印文件、缴电费，还能买宵夜！", "kěyǐ jì bāoguǒ, yìn wénjiàn, jiǎo diànfèi, hái néng mǎi xiāoyè!", true), "可以寄包裹、印文件、繳電費，還能買宵夜！", "Ship parcels, print docs, pay bills — and grab midnight snacks!", "Cantonese 印嘢 (jan3 je5) = “print stuff” ↔ Mandarin 印文件 (yìn wénjiàn) = “print documents”", "m7_2_yue", "m7_2_cmn", "zh-TW"),
                StoryParagraph("m7_3", "A-Mei", simpleLine("簡直係萬能基地呀！", "简直系万能基地呀！", "gaan2 zik6 hai6 maan6 nang4 gei1 dei6 aa3!", false), "簡直係萬能基地呀！", simpleLine("簡直是萬能基地啊！", "简直是万能基地啊！", "jiǎnzhí shì wànnéng jīdì a!", true), "簡直是萬能基地啊！", "It's basically an all-purpose headquarters!", "Cantonese 簡直係 (gaan2 zik6 hai6) = “is simply” ↔ Mandarin 簡直是 (jiǎnzhí shì) = “is simply” — cognate!", "m7_3_yue", "m7_3_cmn", "zh-TW")
            )
        )
    )

    val shareCards: List<BridgeSharePayload> = listOf(
        BridgeSharePayload(
            lineLabel = "TRIPLE FALSE FRIEND",
            cantoText = "薯仔 (potato)",
            cantoReading = "syu4 zai2",
            mandoTextSc = "土豆 (potato)",
            mandoTextHant = "土豆 (potato)",
            mandoReading = "tǔdòu",
            shifts = listOf("TW 土豆 (tǔdòu) = peanut", "CN 土豆 (tǔdòu) = potato", "HK 薯仔 (syu4 zai2) = potato"),
            gloss = "“TW 土豆 = peanut; CN 土豆 = potato; HK/GZ 薯仔 = potato; 花生 = peanut”",
            lineId = "line_tw",
            category = "False Friend",
            cantoClipId = "sc_tw_tudou_yue",
            mandoClipId = "sc_cn_tudou_cmn",
            mandoLangTag = "zh-CN",
            thirdLabel = "Taiwan Mandarin",
            thirdText = "土豆 (TW = peanut; 花生 = peanut)",
            thirdReading = "tǔdòu",
            thirdLangTag = "zh-TW",
            thirdClipId = "sc_tw_tudou_tw"
        ),
        BridgeSharePayload(
            lineLabel = "TRANSIT NAME", cantoText = "地鐵", cantoReading = "dei6 tit3",
            cantoTextSc = "地铁",
            mandoTextSc = "地铁", mandoTextHant = "地鐵", mandoReading = "dìtiě",
            shifts = listOf("TW 捷運 (jiéyùn) = MRT", "HK/CN 地鐵 (dei6 tit3 / dìtiě) = metro"), gloss = "“City rail, two names.”",
            shiftsSc = listOf("TW 捷运 (jiéyùn) = MRT", "HK/CN 地铁 (dei6 tit3 / dìtiě) = metro"),
            lineId = "line_tw", category = "TW vs CN",
            cantoClipId = "sc_tw_mrt_yue", mandoClipId = "sc_cn_mrt_cmn", mandoLangTag = "zh-CN",
            thirdLabel = "Taiwan Mandarin", thirdText = "捷運", thirdTextSc = "捷运", thirdReading = "jiéyùn",
            thirdLangTag = "zh-TW", thirdClipId = "sc_tw_mrt_tw"
        ),
        BridgeSharePayload(
            lineLabel = "YOU'RE WELCOME", cantoText = "唔使客氣", cantoReading = "m4 sai2 haak3 hei3",
            cantoTextSc = "唔使客气",
            mandoTextSc = "不客气", mandoTextHant = "不客氣", mandoReading = "bú kèqi",
            shifts = listOf("no trouble!", "warm TW reply"), gloss = "“You're welcome — 3 styles.”",
            lineId = "line_tw", category = "Culture",
            cantoClipId = "sc_tw_yw_yue", mandoClipId = "sc_cn_yw_cmn", mandoLangTag = "zh-CN",
            thirdLabel = "Taiwan Mandarin", thirdText = "不會！", thirdTextSc = "不会！", thirdReading = "búhuì!",
            thirdLangTag = "zh-TW", thirdClipId = "sc_tw_yw_tw"
        ),
        BridgeSharePayload(
            lineLabel = "VIDEO SWAP", cantoText = "條片", cantoReading = "tiu4 pin2",
            cantoTextSc = "条片",
            mandoTextSc = "视频", mandoTextHant = "視頻", mandoReading = "shìpín",
            shifts = listOf("TW 影片 (yǐngpiàn) = video clip", "CN 視頻 (shìpín) = video clip", "HK 條片 (tiu4 pin2) = video clip"), gloss = "“Watch this clip!”",
            shiftsSc = listOf("TW 影片 (yǐngpiàn) = video clip", "CN 视频 (shìpín) = video clip", "HK 条片 (tiu4 pin2) = video clip"),
            lineId = "line_tw", category = "TW vs CN",
            cantoClipId = "sc_tw_vid_yue", mandoClipId = "sc_cn_vid_cmn", mandoLangTag = "zh-CN",
            thirdLabel = "Taiwan Mandarin", thirdText = "影片", thirdReading = "yǐngpiàn",
            thirdLangTag = "zh-TW", thirdClipId = "sc_tw_vid_tw"
        ),
        BridgeSharePayload(
            lineLabel = "TRANSIT CARD", cantoText = "八達通", cantoReading = "baat3 daat6 tung1",
            cantoTextSc = "八达通",
            mandoTextSc = "交通卡", mandoTextHant = "交通卡", mandoReading = "jiāotōngkǎ",
            shifts = listOf("1-tap pass", "3 cities"), gloss = "“City transit card.”",
            lineId = "line_tw", category = "TW vs CN",
            cantoClipId = "sc_tw_card_yue", mandoClipId = "sc_cn_card_cmn", mandoLangTag = "zh-CN",
            thirdLabel = "Taiwan Mandarin", thirdText = "悠遊卡", thirdTextSc = "悠游卡", thirdReading = "Yōuyóukǎ",
            thirdLangTag = "zh-TW", thirdClipId = "sc_tw_card_tw"
        ),
        BridgeSharePayload(
            lineLabel = "MEAL BOX", cantoText = "飯盒", cantoReading = "faan6 hap6",
            cantoTextSc = "饭盒",
            mandoTextSc = "盒饭", mandoTextHant = "盒飯", mandoReading = "héfàn",
            shifts = listOf("TW 便當 (biàndāng) = bento", "HK 飯盒 (faan6 hap6) = lunchbox"), gloss = "“Lunchbox meal.”",
            shiftsSc = listOf("TW 便当 (biàndāng) = bento", "HK 饭盒 (faan6 hap6) = lunchbox"),
            lineId = "line_tw", category = "TW vs CN",
            cantoClipId = "sc_tw_box_yue", mandoClipId = "sc_cn_box_cmn", mandoLangTag = "zh-CN",
            thirdLabel = "Taiwan Mandarin", thirdText = "便當", thirdTextSc = "便当", thirdReading = "biàndāng",
            thirdLangTag = "zh-TW", thirdClipId = "sc_tw_box_tw"
        )
    )

    val reviewCards: List<ReviewCardItem> = listOf(
        ReviewCardItem("rev_weitang", "cmn_wei2tang2", "Boba", ReviewCardSide("zh-HK", "siu2 tim4 zau2 bing1", "少甜走冰", simpleLine("少甜走冰", "少甜走冰", "siu2 tim4 zau2 bing1", false), "rev_wt_yue"), ReviewCardSide("zh-TW", "wéitáng qùbīng", "微糖去冰", simpleLine("微糖去冰", "微糖去冰", "wéitáng qùbīng", true), "rev_wt_tw"), "30% sugar, no ice", "HK says 少甜走冰.", "TW reads wéitáng (CN: wēitáng)!", "Taiwan: 微糖去冰 (wéitáng).", "Cantonese: 少甜走冰.", "line_tw", "ep_16", "TW Boba"),
        ReviewCardItem("rev_fapiao", "cmn_fa1piao4", "Culture", ReviewCardSide("zh-HK", "faat3 piu3", "發票", simpleLine("發票", "发票", "faat3 piu3", false), "rev_fp_yue"), ReviewCardSide("zh-TW", "tǒngyī fāpiào", "統一發票", simpleLine("統一發票", "统一发票", "tǒngyī fāpiào", true), "rev_fp_tw"), "Receipt (TW lottery ticket!)", "HK uses 收據/單 for retail (發票 = B2B invoice).", "Drawn every 2 months — 10M TWD top prize!", "TW: 統一發票.", "HK: 收據 / 單.", "line_tw", "ep_17", "Taipei"),
        ReviewCardItem("rev_zaiju", "cmn_zai4ju4", "7-ELEVEN", ReviewCardSide("zh-HK", "din6 zi2 daan1", "電子單", simpleLine("電子單", "电子单", "din6 zi2 daan1", false), "rev_zj_yue"), ReviewCardSide("zh-TW", "zàijù", "載具", simpleLine("載具", "载具", "zàijù", true), "rev_zj_tw"), "E-receipt barcode app", "Cantonese: 電子單 / 電子收據.", "載 = zài (NOT zǎi!).", "TW: 載具 (zàijù).", "HK: 電子單.", "line_tw", "ep_17", "Taipei"),
        ReviewCardItem("rev_jieyun", "cmn_jie2yun4", "Transit", ReviewCardSide("zh-HK", "dei6 tit3", "地鐵", simpleLine("地鐵", "地铁", "dei6 tit3", false), "rev_jy_yue"), ReviewCardSide("zh-TW", "jiéyùn", "捷運", simpleLine("捷運", "捷运", "jiéyùn", true), "rev_jy_tw"), "MRT / Metro", "HK & CN both say 地鐵/地铁.", "Taipei uses 捷運 (no water/food!).", "TW: 捷運.", "HK/CN: 地鐵.", "line_tw", "ep_18", "TW vs CN"),
        ReviewCardItem("rev_buhui", "cmn_bu2hui4", "Politeness", ReviewCardSide("zh-HK", "m4 sai2", "唔使", simpleLine("唔使", "唔使", "m4 sai2", false), "rev_bh_yue"), ReviewCardSide("zh-TW", "búhuì!", "不會！", simpleLine("不會！", "不会！", "búhuì!", true), "rev_bh_tw"), "You're welcome! (no trouble)", "Cantonese: 唔使 / 唔使客氣.", "TW signature warm reply!", "TW: 不會! (CN: 不客气).", "HK: 唔使客氣.", "line_tw", "ep_18", "TW vs CN"),
        ReviewCardItem("rev_tudou", "cmn_tu3dou4", "False Friend", ReviewCardSide("zh-HK", "syu4 zai2", "薯仔", simpleLine("薯仔", "薯仔", "syu4 zai2", false), "rev_td_yue"), ReviewCardSide("zh-TW", "tǔdòu (花生)", "土豆", simpleLine("土豆", "土豆", "tǔdòu", true), "rev_td_tw"), "Peanut (TW) vs Potato (CN)", "HK says 薯仔 for potato, 花生 for peanut.", "Taiwan uses 土豆 & 花生 for peanuts!", "TW: peanut · CN: potato.", "HK: 薯仔 (potato).", "line_tw", "ep_19", "TW vs CN"),
        ReviewCardItem("rev_biandang", "cmn_bian4dang", "Food", ReviewCardSide("zh-HK", "faan6 hap6", "飯盒", simpleLine("飯盒", "饭盒", "faan6 hap6", false), "rev_bd_yue"), ReviewCardSide("zh-TW", "biàndāng", "便當", simpleLine("便當", "便当", "biàndāng", true), "rev_bd_tw"), "Bento box lunch", "HK says 飯盒.", "CN says 盒饭.", "TW: 便當 · CN: 盒饭.", "HK: 飯盒.", "line_tw", "ep_16", "TW vs CN"),
        ReviewCardItem("rev_yingpian", "cmn_ying3pian4", "Media", ReviewCardSide("zh-HK", "tiu4 pin2", "條片", simpleLine("條片", "条片", "tiu4 pin2", false), "rev_yp_yue"), ReviewCardSide("zh-TW", "yǐngpiàn", "影片", simpleLine("影片", "影片", "yǐngpiàn", true), "rev_yp_tw"), "Video clip", "HK: 條片 (pin2 changed tone!).", "CN says 视频 (shìpín).", "TW: 影片 · CN: 视频.", "HK: 條片.", "line_tw", "ep_20", "TW vs CN")
    )
}
