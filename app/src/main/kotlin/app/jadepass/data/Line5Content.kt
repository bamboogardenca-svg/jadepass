package app.jadepass.data

/**
 * Line 5 — Cross-Border & Slang (深港跨城 · 潮語社交): Episodes 21–25, 2 Finale stories,
 * 6 Bridge Share Cards, 4 bonus X-Ray families, and 8 gated FSRS-6 Review cards.
 *
 * Includes ALL Linguistics & UX review patches (gwong2 dung1 waa2, 游水, HK +1/俾個 Like,
 * 約唔約, 一定要打卡, 886 note, 視像, 翻譯軟件, 協音).
 */
object Line5Content {

    private fun simpleLine(textHk: String, textSc: String, reading: String, isMando: Boolean): List<WordGroup> =
        ToneLineParser.parseGroups(textHk, textSc, reading, isMando)

    val episodes: List<ChatEpisode> = listOf(
        ChatEpisode(
            episodeId = "ep_21", num = "21", title = "Border Run in 14 Minutes", zhLabel = "過關北上",
            zhLabelReading = "gwo3 gwaan1 bak1 soeng5",
            zhLabelSc = "过关北上",
            sceneHeader = "Wing · West Kowloon HSR · 10:05 am", senderName = "Wing", stampLabel = "Border",
            lineId = "line_slang", speakerId = "A1_male_clear", stampGlyph = "關",
            didYouKnow = DidYouKnowPill("dyk_ep21", "Two worlds, 14 minutes apart", "High-speed rail from West Kowloon (HK) to Futian (Shenzhen) takes just 14 minutes — people seamlessly code-switch (撈埋講 lou1 maai4 gong2, 'mix them together') between Cantonese and Mandarin on both sides.", "Culture"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("搭高鐵去深圳，十四分鐘就到！帶齊證件未？", "搭高铁去深圳，十四分钟就到！带齐证件未？", "daap3 gou1 tit3 heoi3 sam1 zan3, sap6 sei3 fan1 zung1 zau6 dou3! daai3 cai4 zing3 gin6 mei6?", false),
                turn1Tts = "搭高鐵去深圳，十四分鐘就到！帶齊證件未？", turn1Reading = "daap3 gou1 tit3 heoi3 sam1 zan3, sap6 sei3 fan1 zung1 zau6 dou3! daai3 cai4 zing3 gin6 mei6?",
                turn1English = "14 minutes by HSR to Shenzhen! Got all your IDs?",
                turn1Options = listOf(
                    ChatReplyOption("ready", "帶齊喇，準備出發！", "带齐喇，准备出发！", "daai3 cai4 laa3, zeon2 bei6 ceot1 faat3!", "帶齊喇，準備出發！", "All packed — ready to go!", true, "Clean Cantonese completion!"),
                    ChatReplyOption("wallet", "記得開漫遊同電子錢包！", "记得开漫游同电子钱包！", "gei3 dak1 hoi1 maan6 jau4 tung4 din6 zi2 cin4 baau1!", "記得開漫遊同電子錢包！", "Remember roaming & e-wallets!", true, "Real cross-border tip!"),
                    ChatReplyOption("swim", "我要游水過關。", "我要游水过关。", "ngo5 jiu3 jau4 seoi2 gwo3 gwaan1.", "我要游水過關。", "I'll swim across.", false, "Take the 14-min HSR and stay dry!")
                ),
                turn2Groups = simpleLine("過咗關仲可以廣東話同普通話撈埋講！", "过咗关仲可以广东话同普通话捞埋讲！", "gwo3 zo2 gwaan1 zung6 ho2 ji5 gwong2 dung1 waa2 tung4 pou2 tung1 waa2 lou1 maai4 gong2!", false),
                turn2Tts = "過咗關仲可以廣東話同普通話撈埋講！", turn2Reading = "gwo3 zo2 gwaan1 zung6 ho2 ji5 gwong2 dung1 waa2 tung4 pou2 tung1 waa2 lou1 maai4 gong2!",
                turn2English = "After crossing, you can mix Cantonese & Mandarin freely!",
                turn2Options = listOf(
                    ChatReplyOption("both", "終於用到雙語技能！", "终于用到双语技能！", "zung1 jyu1 jung6 dou2 soeng1 jyu5 gei6 nang4!", "終於用到雙語技能！", "Finally using both languages!", true, "Your JadePass superpower!"),
                    ChatReplyOption("easy", "真係好方便！", "真系好方便！", "zan1 hai6 hou2 fong1 bin6!", "真係好方便！", "Seriously convenient!", true, "Classic close.")
                ),
                bridgeTurn1 = BridgePreview("坐高铁去深圳，十四分钟就到！证件带齐了吗？", "zuò gāotiě qù Shēnzhèn, shísì fēnzhōng jiù dào! zhèngjiàn dài qí le ma?", "Cantonese 搭 (daap3) = “ride” ↔ Mandarin 坐 (zuò) = “ride”; 帶齊…未 (daai3 cai4 … mei6) = “got everything?” ↔ 带齐…了吗 (dài qí … le ma) = “got everything?”", "zh-CN"),
                bridgeTurn2 = BridgePreview("过了关还可以粤语、普通话随时切换！", "guò le guān hái kěyǐ Yuèyǔ, Pǔtōnghuà suíshí qiēhuàn!", "Cantonese 撈埋 (lou1 maai4) = “mix together” ↔ Mandarin 随时切换 (suíshí qiēhuàn) = “switch anytime”", "zh-CN"),
                turn1SpeakerId = "A1_male_clear", turn2SpeakerId = "A1_male_clear",
                turn1ClipId = "ep21_t1_yue", turn2ClipId = "ep21_t2_yue",
                bridgeTurn1ClipId = "ep21_t1_cmn", bridgeTurn2ClipId = "ep21_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("坐高鐵去深圳，十四分鐘就到！證件帶齊了嗎？", "坐高铁去深圳，十四分钟就到！证件带齐了吗？", "zuò gāotiě qù Shēnzhèn, shísì fēnzhōng jiù dào! zhèngjiàn dài qí le ma?", true),
                turn1Tts = "坐高铁去深圳，十四分钟就到！证件带齐了吗？", turn1Reading = "zuò gāotiě qù Shēnzhèn, shísì fēnzhōng jiù dào! zhèngjiàn dài qí le ma?",
                turn1English = "14 minutes by HSR to Shenzhen! Got all your IDs?",
                turn1Options = listOf(
                    ChatReplyOption("ready", "帶齊了，準備出發！", "带齐了，准备出发！", "dài qí le, zhǔnbèi chūfā!", "带齐了，准备出发！", "All packed — let's go!", true, "Ready for the hop!"),
                    ChatReplyOption("wallet", "記得開漫遊和電子錢包！", "记得开漫游和电子钱包！", "jìde kāi mànyóu hé diànzǐ qiánbāo!", "记得开漫游和电子钱包！", "Roaming & e-wallets ready!", true, "Pro tip."),
                    ChatReplyOption("swim", "我要游泳過關。", "我要游泳过关。", "wǒ yào yóuyǒng guòguān.", "我要游泳过关。", "I'll swim across.", false, "Take the 14-min HSR!")
                ),
                turn2Groups = simpleLine("過了關還可以粵語、普通話隨時切換！", "过了关还可以粤语、普通话随时切换！", "guò le guān hái kěyǐ Yuèyǔ, Pǔtōnghuà suíshí qiēhuàn!", true),
                turn2Tts = "过了关还可以粤语、普通话随时切换！", turn2Reading = "guò le guān hái kěyǐ Yuèyǔ, Pǔtōnghuà suíshí qiēhuàn!",
                turn2English = "After crossing, switch between Cantonese & Mandarin freely!",
                turn2Options = listOf(
                    ChatReplyOption("both", "終於用上雙語技能了！", "终于用上双语技能了！", "zhōngyú yòngshàng shuāngyǔ jìnéng le!", "终于用上双语技能了！", "Putting both languages to work!", true, "Bridge unlocked!"),
                    ChatReplyOption("easy", "真的太方便了！", "真的太方便了！", "zhēn de tài fāngbiàn le!", "真的太方便了！", "So convenient!", true, "Smooth ride!")
                ),
                bridgeTurn1 = BridgePreview("搭高鐵去深圳，十四分鐘就到！帶齊證件未？", "daap3 gou1 tit3 heoi3 sam1 zan3, sap6 sei3 fan1 zung1 zau6 dou3! daai3 cai4 zing3 gin6 mei6?", "Mandarin 坐 (zuò) = “ride” ↔ Cantonese 搭 (daap3) = “ride”", "zh-HK"),
                bridgeTurn2 = BridgePreview("過咗關仲可以廣東話同普通話撈埋講！", "gwo3 zo2 gwaan1 zung6 ho2 ji5 gwong2 dung1 waa2 tung4 pou2 tung1 waa2 lou1 maai4 gong2!", "Mandarin 切换 (qiēhuàn) = “switch” ↔ Cantonese 撈埋 (lou1 maai4) = “mix together”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep21_t1_cmn", turn2ClipId = "ep21_t2_cmn",
                bridgeTurn1ClipId = "ep21_t1_yue", bridgeTurn2ClipId = "ep21_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_22", num = "22", title = "Group Chat Codes", zhLabel = "群組暗號",
            zhLabelReading = "kwan4 zou2 am3 hou6",
            zhLabelSc = "群组暗号",
            sceneHeader = "4-City Group Chat · 3:20 pm", senderName = "A-Mei · Wing · Bo · Lin", stampLabel = "Slang",
            lineId = "line_slang", speakerId = "A2_female_news", stampGlyph = "潮",
            didYouKnow = DidYouKnowPill("dyk_ep22", "Number slang is pure Mandarin sound play", "88 (bābā) = bye-bye (Taiwan adds 886, bā bā liù, = bye-bye-lo!). 666 (liù liù liù) sounds like 溜 (liū, slick/smooth), and 520 (wǔ èr líng) ≈ 我爱你 (wǒ ài nǐ, 'I love you')! Note yyds peaked around 2020–22 (still a classic GOAT meme alongside 封神, fēngshén, 'deified').", "Slang"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("呢間奶茶世一！大家快啲加一俾個 Like！", "呢间奶茶世一！大家快啲加一俾个 Like！", "ni1 gaan1 naai5 caa4 sai3 jat1! daai6 gaa1 faai3 di1 gaa1 jat1 bei2 go3 Like!", false),
                turn1Tts = "呢間奶茶世一！大家快啲加一俾個 Like！", turn1Reading = "ni1 gaan1 naai5 caa4 sai3 jat1! daai6 gaa1 faai3 di1 gaa1 jat1 bei2 go3 Like!",
                turn1English = "This milk tea is world #1! Drop a +1 and Like!",
                turn1Options = listOf(
                    ChatReplyOption("lol", "笑死，你哋太識玩喇！", "笑死，你哋太识玩喇！", "siu3 sei2, nei5 dei6 taai3 sik1 waan2 laa3!", "笑死，你哋太識玩喇！", "I'm dead laughing — you know all the slang!", true, "笑死 = LOL across HK/CN/TW!"),
                    ChatReplyOption("pic", "世一奶茶，一定要打卡！", "世一奶茶，一定要打卡！", "sai3 jat1 naai5 caa4, jat1 ding6 jiu3 daa2 kaa1!", "世一奶茶，一定要打卡！", "GOAT tea — gotta snap & check in!", true, "Authentic HK phrasing: 一定要!"),
                    ChatReplyOption("no", "我唔鍾意數字。", "我唔钟意数字。", "ngo5 m4 zung1 ji3 sou3 zi6.", "我唔鍾意數字。", "I don't like numbers.", false, "It's chat slang (+1 = count me in)!")
                ),
                turn2Groups = simpleLine("今晚約唔約？得就覆加一，拜拜！", "今晚约唔约？得就覆加一，拜拜！", "gam1 maan5 joek3 m4 joek3? dak1 zau6 fuk1 gaa1 jat1, baai1 baai3!", false),
                turn2Tts = "今晚約唔約？得就覆加一，拜拜！", turn2Reading = "gam1 maan5 joek3 m4 joek3? dak1 zau6 fuk1 gaa1 jat1, baai1 baai3!",
                turn2English = "Hanging tonight? Reply +1 if you're in, bye!",
                turn2Options = listOf(
                    ChatReplyOption("in", "加一！準時到！", "加一！准时到！", "gaa1 jat1! zeon2 si4 dou3!", "加一！準時到！", "+1! I'll be on time!", true, "覆 (fuk1) = reply in HK texting."),
                    ChatReplyOption("bye", "收到！陣間見，拜拜！", "收到！阵间见，拜拜！", "sau1 dou2! zan6 gaan1 gin3, baai1 baai3!", "收到！陣間見，拜拜！", "Copy that — see you soon!", true, "Classic group chat sign-off.")
                ),
                bridgeTurn1 = BridgePreview("这家奶茶yyds！大家快刷666！", "zhè jiā nǎichá yyds! dàjiā kuài shuā liù liù liù!", "Cantonese 世一 (sai3 jat1) = “GOAT” ↔ Mandarin yyds (yǒngyuǎn de shén) = “GOAT”; 加一 (gaa1 jat1) = “count me in” ↔ 666 (liù liù liù) = “slick”", "zh-CN"),
                bridgeTurn2 = BridgePreview("今晚约吗？行就扣一，八八！", "jīnwǎn yuē ma? xíng jiù kòu yī, bābā!", "Cantonese 覆加一 (fuk1 gaa1 jat1) = “reply +1” ↔ Mandarin 扣一 (kòu yī) = “type 1”; 拜拜 (baai1 baai3) = “bye-bye” ↔ 88 (bābā) = “bye-bye”", "zh-CN"),
                turn1SpeakerId = "A2_female_news", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep22_t1_yue", turn2ClipId = "ep22_t2_yue",
                bridgeTurn1ClipId = "ep22_t1_cmn", bridgeTurn2ClipId = "ep22_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("這家奶茶yyds！大家快刷666！", "这家奶茶yyds！大家快刷666！", "zhè jiā nǎichá yyds! dàjiā kuài shuā liù liù liù!", true),
                turn1Tts = "这家奶茶yyds！大家快刷666！", turn1Reading = "zhè jiā nǎichá yyds! dàjiā kuài shuā liù liù liù!",
                turn1English = "This milk tea is GOAT! Spam 666!",
                turn1Options = listOf(
                    ChatReplyOption("lol", "笑死，你們太會玩了！", "笑死，你们太会玩了！", "xiàosǐ, nǐmen tài huì wán le!", "笑死，你们太会玩了！", "Dying laughing — you know all the memes!", true, "Shared meme energy!"),
                    ChatReplyOption("pic", "必須打卡拍照！", "必须打卡拍照！", "bìxū dǎkǎ pāizhào!", "必须打卡拍照！", "Gotta check in & snap a pic!", true, "打卡 = post/check in."),
                    ChatReplyOption("no", "我不喜歡數字。", "我不喜欢数字。", "wǒ bù xǐhuan shùzì.", "我不喜欢数字。", "I don't like numbers.", false, "666 means smooth/awesome!")
                ),
                turn2Groups = simpleLine("今晚約嗎？行就扣一，八八！", "今晚约吗？行就扣一，八八！", "jīnwǎn yuē ma? xíng jiù kòu yī, bābā!", true),
                turn2Tts = "今晚约吗？行就扣一，八八！", turn2Reading = "jīnwǎn yuē ma? xíng jiù kòu yī, bābā!",
                turn2English = "Hanging tonight? Reply 1 if you're in, bye!",
                turn2Options = listOf(
                    ChatReplyOption("in", "1！準時到！", "1！准时到！", "yī! zhǔnshí dào!", "1！准时到！", "1! On my way!", true, "Short & crisp."),
                    ChatReplyOption("bye", "收到！一會兒見，88！", "收到！一会儿见，88！", "shōudào! yíhuìr jiàn, bābā!", "收到！一会儿见，88！", "Got it — see you soon, bye!", true, "886 in Taiwan!")
                ),
                bridgeTurn1 = BridgePreview("呢間奶茶世一！大家快啲加一俾個 Like！", "ni1 gaan1 naai5 caa4 sai3 jat1! daai6 gaa1 faai3 di1 gaa1 jat1 bei2 go3 Like!", "Mandarin yyds (yǒngyuǎn de shén) = “GOAT” ↔ Cantonese 世一 (sai3 jat1) = “GOAT”", "zh-HK"),
                bridgeTurn2 = BridgePreview("今晚約唔約？得就覆加一，拜拜！", "gam1 maan5 joek3 m4 joek3? dak1 zau6 fuk1 gaa1 jat1, baai1 baai3!", "Mandarin 扣一 (kòu yī) = “type 1” ↔ Cantonese 覆加一 (fuk1 gaa1 jat1) = “reply +1”", "zh-HK"),
                turn1SpeakerId = "M1_approved", turn2SpeakerId = "M1_approved",
                turn1ClipId = "ep22_t1_cmn", turn2ClipId = "ep22_t2_cmn",
                bridgeTurn1ClipId = "ep22_t1_yue", bridgeTurn2ClipId = "ep22_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_23", num = "23", title = "Particle Superpowers", zhLabel = "尾音魔法",
            zhLabelReading = "mei5 jam1 mo1 faat3",
            sceneHeader = "Wing · Coffee Break · 4:10 pm", senderName = "Wing", stampLabel = "Particle",
            lineId = "line_slang", speakerId = "A1_male_clear", stampGlyph = "咩",
            didYouKnow = DidYouKnowPill("dyk_ep23", "30+ Cantonese particles = spoken emojis", "Friendly agreement 係呀 hai6 aa3 😊 · wrap up 係啦 hai6 laa1 👌 · relatable 係囉 hai6 lo1 😌 · wait really?! 係咩 hai6 me1? 🤨 · you know! 係㗎 hai6 gaa3 💡. Same verb, 5 totally different moods!", "Linguistics"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("你知唔知，一個係字換個尾音，語氣差好遠？", "你知唔知，一个系字换个尾音，语气差好远？", "nei5 zi1 m4 zi1, jat1 go3 hai6 zi6 wun6 go3 mei5 jam1, jyu5 hei3 caa1 hou2 jyun5?", false),
                turn1Tts = "你知唔知，一個係字換個尾音，語氣差好遠？", turn1Reading = "nei5 zi1 m4 zi1, jat1 go3 hai6 zi6 wun6 go3 mei5 jam1, jyu5 hei3 caa1 hou2 jyun5?",
                turn1English = "Did you know changing the particle on 係 flips the whole mood?",
                turn1Options = listOf(
                    ChatReplyOption("me", "係咩？！原來咁犀利！", "系咩？！原来咁犀利！", "hai6 me1?! jyun4 loi4 gam3 sai1 lei6!", "係咩？！原來咁犀利！", "Really?! That powerful?!", true, "咩 (me1) = surprise!"),
                    ChatReplyOption("lo", "係囉！好似講緊笑咁！", "系啰！好似讲紧笑咁！", "hai6 lo1! hou2 ci5 gong2 gan2 siu3 gam2!", "係囉！好似講緊笑咁！", "Right?! So expressive!", true, "囉 (lo1) = relatable nod!"),
                    ChatReplyOption("no", "我唔用尾音。", "我唔用尾音。", "ngo5 m4 jung6 mei5 jam1.", "我唔用尾音。", "I skip particles.", false, "Without particles, Cantonese sounds robotic — try 係咩!")
                ),
                turn2Groups = simpleLine("你學得好快㗎！再講句係啦收尾就滿分！", "你学得好快㗎！再讲句系啦收尾就满分！", "nei5 hok6 dak1 hou2 faai3 gaa3! zoi3 gong2 geoi3 hai6 laa1 sau1 mei5 zau6 mun5 fan1!", false),
                turn2Tts = "你學得好快㗎！再講句係啦收尾就滿分！", turn2Reading = "nei5 hok6 dak1 hou2 faai3 gaa3! zoi3 gong2 geoi3 hai6 laa1 sau1 mei5 zau6 mun5 fan1!",
                turn2English = "You learn so fast! Close with 係啦 for full marks!",
                turn2Options = listOf(
                    ChatReplyOption("laa", "係啦，我明晒喇！", "系啦，我明晒喇！", "hai6 laa1, ngo5 ming4 saai3 laa3!", "係啦，我明晒喇！", "Yep, totally got it!", true, "Full marks on Cantonese vibes!"),
                    ChatReplyOption("sifu", "多謝師兄！", "多谢师兄！", "do1 ze6 si1 hing1!", "多謝師兄！", "Thanks, master!", true, "Playful buddy nod!")
                ),
                bridgeTurn1 = BridgePreview("你知道吗，一个“是”字换个语气词，感觉差好远！", "nǐ zhīdào ma, yí gè \"shì\" zì huàn gè yǔqìcí, gǎnjué chā hǎo yuǎn!", "Cantonese 係呀 (hai6 aa3) = “yeah” · 係啦 (hai6 laa1) = “right” · 係囉 (hai6 lo1) = “I know” · 係咩 (hai6 me1) = “really?” · 係㗎 (hai6 gaa3) = “you know” ↔ Mandarin 是 (shì) = “is/yes”", "zh-CN"),
                bridgeTurn2 = BridgePreview("你学得好快啊！再来句“是啦”收尾就满分！", "nǐ xué de hǎo kuài a! zài lái jù \"shì la\" shōuwěi jiù mǎnfēn!", "Cantonese 㗎 (gaa3) = “you know!” ↔ Mandarin 啦 (la) = “you know!”", "zh-CN"),
                turn1SpeakerId = "A1_male_clear", turn2SpeakerId = "A1_male_clear",
                turn1ClipId = "ep23_t1_yue", turn2ClipId = "ep23_t2_yue",
                bridgeTurn1ClipId = "ep23_t1_cmn", bridgeTurn2ClipId = "ep23_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("你知道嗎，一個“是”字換個語氣詞，感覺差好遠！", "你知道吗，一个“是”字换个语气词，感觉差好远！", "nǐ zhīdào ma, yí gè \"shì\" zì huàn gè yǔqìcí, gǎnjué chā hǎo yuǎn!", true),
                turn1Tts = "你知道吗，一个“是”字换个语气词，感觉差好远！", turn1Reading = "nǐ zhīdào ma, yí gè \"shì\" zì huàn gè yǔqìcí, gǎnjué chā hǎo yuǎn!",
                turn1English = "Did you know changing one particle on 是 flips the whole mood?",
                turn1Options = listOf(
                    ChatReplyOption("me", "是嗎？原來這麼厲害！", "是吗？原来这么厉害！", "shì ma? yuánlái zhème lìhai!", "是吗？原来这么厉害！", "Really? So powerful!", true, "Cantonese equivalent: 係咩!"),
                    ChatReplyOption("lo", "是啊！特別生動！", "是啊！特别生动！", "shì a! tèbié shēngdòng!", "是啊！特别生动！", "Right? So expressive!", true, "Cantonese equivalent: 係囉!"),
                    ChatReplyOption("no", "我不用語氣詞。", "我不用语气词。", "wǒ bú yòng yǔqìcí.", "我不用语气词。", "No particles for me.", false, "Try adding 吗 or 啊 for natural flow!")
                ),
                turn2Groups = simpleLine("你學得好快啊！再來句“是啦”收尾就滿分！", "你学得好快啊！再来句“是啦”收尾就满分！", "nǐ xué de hǎo kuài a! zài lái jù \"shì la\" shōuwěi jiù mǎnfēn!", true),
                turn2Tts = "你学得好快啊！再来句“是啦”收尾就满分！", turn2Reading = "nǐ xué de hǎo kuài a! zài lái jù \"shì la\" shōuwěi jiù mǎnfēn!",
                turn2English = "Fast learner! Close it out for full marks!",
                turn2Options = listOf(
                    ChatReplyOption("laa", "是啦，我全懂了！", "是啦，我全懂了！", "shì la, wǒ quán dǒng le!", "是啦，我全懂了！", "Got it all!", true, "Smooth wrap-up!"),
                    ChatReplyOption("sifu", "謝謝師父！", "谢谢师父！", "xièxie shīfu!", "谢谢师父！", "Thanks, master!", true, "Fun reply!")
                ),
                bridgeTurn1 = BridgePreview("你知唔知，一個係字換個尾音，語氣差好遠？", "nei5 zi1 m4 zi1, jat1 go3 hai6 zi6 wun6 go3 mei5 jam1, jyu5 hei3 caa1 hou2 jyun5?", "Cantonese 係 (hai6) = “is” (+ particles = spoken emojis) ↔ Mandarin 是 (shì) = “is”", "zh-HK"),
                bridgeTurn2 = BridgePreview("你學得好快㗎！再講句係啦收尾就滿分！", "nei5 hok6 dak1 hou2 faai3 gaa3! zoi3 gong2 geoi3 hai6 laa1 sau1 mei5 zau6 mun5 fan1!", "Mandarin 啦 (la) = “you know!” ↔ Cantonese 㗎 (gaa3) = “you know!”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep23_t1_cmn", turn2ClipId = "ep23_t2_cmn",
                bridgeTurn1ClipId = "ep23_t1_yue", bridgeTurn2ClipId = "ep23_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_24", num = "24", title = "Polite Turn-Downs", zhLabel = "婉拒藝術",
            zhLabelReading = "jyun2 keoi5 ngai6 seot6",
            zhLabelSc = "婉拒艺术",
            sceneHeader = "Promoter · Street Market · 6:00 pm", senderName = "Promoter", stampLabel = "Tact",
            lineId = "line_slang", speakerId = "M2_male_clear", stampGlyph = "禮",
            didYouKnow = DidYouKnowPill("dyk_ep24", "Golden phrase: 辛苦了 (xīnkǔ le) / 辛苦喇 (san1 fu2 laa3)", "Saying \"you worked hard\" — 辛苦了 (xīnkǔ le) in Mandarin or 辛苦喇 (san1 fu2 laa3) in Cantonese — to a clerk, driver, or friend radiates warmth and instant cultural fluency!", "Culture"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("朋友，要唔要開張健身卡？今日有折！", "朋友，要唔要开张健身卡？今日有折！", "pang4 jau5, jiu3 m4 jiu3 hoi1 zoeng1 gin6 san1 kaa1? gam1 jat6 jau5 zit3!", false),
                turn1Tts = "朋友，要唔要開張健身卡？今日有折！", turn1Reading = "pang4 jau5, jiu3 m4 jiu3 hoi1 zoeng1 gin6 san1 kaa1? gam1 jat6 jau5 zit3!",
                turn1English = "Hey friend, want a gym card? On sale today!",
                turn1Options = listOf(
                    ChatReplyOption("think", "我考慮下先，唔該晒！", "我考虑下先，唔该晒！", "ngo5 ho2 leoi6 haa5 sin1, m4 goi1 saai3!", "我考慮下先，唔該晒！", "I'll think about it first, thanks!", true, "Polite exit that saves face!"),
                    ChatReplyOption("busy", "最近好忙，下次先！", "最近好忙，下次先！", "zeoi3 gan6 hou2 mong4, haa6 ci3 sin1!", "最近好忙，下次先！", "Pretty busy lately — next time!", true, "Warm & smooth."),
                    ChatReplyOption("rude", "滾開！", "滚开！", "gwan2 hoi1!", "滾開！", "Get lost!", false, "Way too harsh — try a soft deflection!")
                ),
                turn2Groups = simpleLine("冇問題！隨時歡迎嚟參觀，祝你玩得開心！", "冇问题！随时欢迎嚟参观，祝你玩得开心！", "mou5 man6 tai4! ceoi4 si4 fun1 jing4 lai4 caam1 gun1, zuk1 nei5 waan2 dak1 hoi1 sam1!", false),
                turn2Tts = "冇問題！隨時歡迎嚟參觀，祝你玩得開心！", turn2Reading = "mou5 man6 tai4! ceoi4 si4 fun1 jing4 lai4 caam1 gun1, zuk1 nei5 waan2 dak1 hoi1 sam1!",
                turn2English = "No problem! Drop by anytime, have a great time!",
                turn2Options = listOf(
                    ChatReplyOption("work", "唔該晒，辛苦喇！", "唔该晒，辛苦喇！", "m4 goi1 saai3, san1 fu2 laa3!", "唔該晒，辛苦喇！", "Thanks — keep up the hard work!", true, "Instant cultural gold!"),
                    ChatReplyOption("biz", "好呀，祝生意興隆！", "好呀，祝生意兴隆！", "hou2 aa3, zuk1 saang1 ji3 hing1 lung4!", "好呀，祝生意興隆！", "Wishing you great business!", true, "Warm classic blessing!")
                ),
                bridgeTurn1 = BridgePreview("朋友，要不要办张健身卡？今天打折！", "péngyou, yào bú yào bàn zhāng jiànshēnkǎ? jīntiān dǎzhé!", "Cantonese 考慮下先 (ho2 leoi6 haa5 sin1) = “let me think” ↔ Mandarin 我考虑考虑 (wó kǎolǜ kǎolǜ) = “I'll think about it”", "zh-CN"),
                bridgeTurn2 = BridgePreview("没关系！随时欢迎来参观，有空常来！", "méi guānxi! suíshí huānyíng lái cānguān, yǒukòng cháng lái!", "Cantonese 辛苦喇 (san1 fu2 laa3) = “thanks for your hard work” ↔ Mandarin 辛苦了 (xīnkǔ le) = “thanks for your hard work”", "zh-CN"),
                turn1SpeakerId = "A1_male_clear", turn2SpeakerId = "A1_male_clear",
                turn1ClipId = "ep24_t1_yue", turn2ClipId = "ep24_t2_yue",
                bridgeTurn1ClipId = "ep24_t1_cmn", bridgeTurn2ClipId = "ep24_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("朋友，要不要辦張健身卡？今天打折！", "朋友，要不要办张健身卡？今天打折！", "péngyou, yào bú yào bàn zhāng jiànshēnkǎ? jīntiān dǎzhé!", true),
                turn1Tts = "朋友，要不要办张健身卡？今天打折！", turn1Reading = "péngyou, yào bú yào bàn zhāng jiànshēnkǎ? jīntiān dǎzhé!",
                turn1English = "Hey friend, want a gym card? On sale today!",
                turn1Options = listOf(
                    ChatReplyOption("think", "我考慮一下，謝謝您！", "我考虑一下，谢谢您！", "wó kǎolǜ yíxià, xièxie nín!", "我考虑一下，谢谢您！", "I'll think about it, thanks!", true, "Saves face smoothly!"),
                    ChatReplyOption("busy", "最近比較忙，下次吧！", "最近比较忙，下次吧！", "zuìjìn bǐjiào máng, xiàcì ba!", "最近比较忙，下次吧！", "Pretty busy lately — next time!", true, "Polite & natural."),
                    ChatReplyOption("rude", "滾開！", "滚开！", "gǔnkāi!", "滚开！", "Get lost!", false, "Way too harsh!")
                ),
                turn2Groups = simpleLine("沒關係！隨時歡迎來參觀，有空常來！", "没关系！随时欢迎来参观，有空常来！", "méi guānxi! suíshí huānyíng lái cānguān, yǒukòng cháng lái!", true),
                turn2Tts = "没关系！随时欢迎来参观，有空常来！", turn2Reading = "méi guānxi! suíshí huānyíng lái cānguān, yǒukòng cháng lái!",
                turn2English = "No worries! Drop by anytime!",
                turn2Options = listOf(
                    ChatReplyOption("work", "謝謝，辛苦了！", "谢谢，辛苦了！", "xièxie, xīnkǔ le!", "谢谢，辛苦了！", "Thanks for your hard work!", true, "Golden politeness phrase!"),
                    ChatReplyOption("biz", "好的，祝生意興隆！", "好的，祝生意兴隆！", "hǎo de, zhù shēngyì xīnglóng!", "好的，祝生意兴隆！", "Wishing you great business!", true, "Warm blessing!")
                ),
                bridgeTurn1 = BridgePreview("朋友，要唔要開張健身卡？今日有折！", "pang4 jau5, jiu3 m4 jiu3 hoi1 zoeng1 gin6 san1 kaa1? gam1 jat6 jau5 zit3!", "Mandarin 办 (bàn) = “open (a card)” ↔ Cantonese 開 (hoi1) = “open (a card)”; 打折 (dǎzhé) = “discount” ↔ 有折 (jau5 zit3) = “on sale”", "zh-HK"),
                bridgeTurn2 = BridgePreview("冇問題！隨時歡迎嚟參觀，祝你玩得開心！", "mou5 man6 tai4! ceoi4 si4 fun1 jing4 lai4 caam1 gun1, zuk1 nei5 waan2 dak1 hoi1 sam1!", "Mandarin 辛苦了 (xīnkǔ le) = “thanks for your hard work” ↔ Cantonese 辛苦喇 (san1 fu2 laa3) = “thanks for your hard work”", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M2_male_clear",
                turn1ClipId = "ep24_t1_cmn", turn2ClipId = "ep24_t2_cmn",
                bridgeTurn1ClipId = "ep24_t1_yue", bridgeTurn2ClipId = "ep24_t2_yue"
            )
        ),
        ChatEpisode(
            episodeId = "ep_25", num = "25", title = "Karaoke Finale", zhLabel = "KTV 大合唱",
            zhLabelReading = "KTV daai6 hap6 coeng3",
            sceneHeader = "All-City Reunion · 9:30 pm", senderName = "All-Star Cast", stampLabel = "5-City Master",
            lineId = "line_slang", speakerId = "A1_male_clear", stampGlyph = "通",
            didYouKnow = DidYouKnowPill("dyk_ep25", "Why Cantopop secretly locks in tones (協音 hip6 jam1)", "Cantopop lyrics are crafted with 協音 (hip6 jam1, 'tone-matching') — matching every word's speech tone contour directly to the melody! Singing along trains all 6 Cantonese tones naturally.", "Linguistics"),
            canto = ChatLessonData(
                langTag = "zh-HK",
                turn1Groups = simpleLine("最後一首啦！你唱廣東歌定普通話歌？", "最后一首啦！你唱广东歌定普通话歌？", "zeoi3 hau6 jat1 sau2 laa1! nei5 coeng3 gwong2 dung1 go1 ding6 pou2 tung1 waa2 go1?", false),
                turn1Tts = "最後一首啦！你唱廣東歌定普通話歌？", turn1Reading = "zeoi3 hau6 jat1 sau2 laa1! nei5 coeng3 gwong2 dung1 go1 ding6 pou2 tung1 waa2 go1?",
                turn1English = "Last song! Cantonese or Mandarin?",
                turn1Options = listOf(
                    ChatReplyOption("both", "兩首都要，輪住唱！", "两首都要，轮住唱！", "loeng5 sau2 dou1 jiu3, leon4 zyu6 coeng3!", "兩首都要，輪住唱！", "Both — let's take turns!", true, "True JadePass spirit!"),
                    ChatReplyOption("pick", "你唱得好聽，幫我點一首！", "你唱得好听，帮我点一首！", "nei5 coeng3 dak1 hou2 teng1, bong1 ngo5 dim2 jat1 sau2!", "你唱得好聽，幫我點一首！", "You sound great — queue one for me!", true, "聽 = teng1 (colloq.)!"),
                    ChatReplyOption("no", "我唔識聽歌。", "我唔识听歌。", "ngo5 m4 sik1 teng1 go1.", "我唔識聽歌。", "I don't know music.", false, "Grab the mic for the finale!")
                ),
                turn2Groups = simpleLine("全場大合唱！多謝你陪我哋行完五站！", "全场大合唱！多谢你陪我哋行完五站！", "cyun4 coeng4 daai6 hap6 coeng3! do1 ze6 nei5 pui4 ngo5 dei6 haang4 jyun4 ng5 zaam6!", false),
                turn2Tts = "全場大合唱！多謝你陪我哋行完五站！", turn2Reading = "cyun4 coeng4 daai6 hap6 coeng3! do1 ze6 nei5 pui4 ngo5 dei6 haang4 jyun4 ng5 zaam6!",
                turn2English = "Full-room sing-along! Thanks for traveling all 5 cities with us!",
                turn2Options = listOf(
                    ChatReplyOption("cheers", "乾杯！下個旅程見！", "干杯！下个旅程见！", "gon1 bui1! haa6 go3 leoi5 cing4 gin3!", "乾杯！下個旅程見！", "Cheers! See you on the next journey!", true, "5-City JadePass Complete!"),
                    ChatReplyOption("joy", "超開心，世一！", "超开心，世一！", "ciu1 hoi1 sam1, sai3 jat1!", "超開心，世一！", "So happy — world #1!", true, "Legend status unlocked!")
                ),
                bridgeTurn1 = BridgePreview("最后一首啦！你唱粤语歌还是国语歌？", "zuìhòu yì shǒu la! nǐ chàng Yuèyǔ gē háishi Guóyǔ gē?", "Cantonese 一首歌 (jat1 sau2 go1) = “one song” ↔ Mandarin 一首歌 (yì shǒu gē) = “one song”", "zh-CN"),
                bridgeTurn2 = BridgePreview("全场大合唱！谢谢你陪我们走完五站！", "quánchǎng dà héchàng! xièxie nǐ péi wǒmen zǒuwán wǔ zhàn!", "Grand finale: all 5 cities sing together!", "zh-CN"),
                turn1SpeakerId = "A1_male_clear", turn2SpeakerId = "A2_female_news",
                turn1ClipId = "ep25_t1_yue", turn2ClipId = "ep25_t2_yue",
                bridgeTurn1ClipId = "ep25_t1_cmn", bridgeTurn2ClipId = "ep25_t2_cmn"
            ),
            mando = ChatLessonData(
                langTag = "zh-CN",
                turn1Groups = simpleLine("最後一首啦！你唱粵語歌還是國語歌？", "最后一首啦！你唱粤语歌还是国语歌？", "zuìhòu yì shǒu la! nǐ chàng Yuèyǔ gē háishi Guóyǔ gē?", true),
                turn1Tts = "最后一首啦！你唱粤语歌还是国语歌？", turn1Reading = "zuìhòu yì shǒu la! nǐ chàng Yuèyǔ gē háishi Guóyǔ gē?",
                turn1English = "Last song! Cantonese or Mandarin?",
                turn1Options = listOf(
                    ChatReplyOption("both", "都要，輪著唱！", "都要，轮着唱！", "dōu yào, lúnzhe chàng!", "都要，轮着唱！", "Both — let's take turns!", true, "Dual-language celebration!"),
                    ChatReplyOption("pick", "你唱得好好聽，幫我點一首！", "你唱得好好听，帮我点一首！", "nǐ chàng de hǎo hǎotīng, bāng wǒ diǎn yì shǒu!", "你唱得好好听，帮我点一首！", "You sound great — queue one!", true, "一 → yì before 3rd-tone 首."),
                    ChatReplyOption("no", "我不會聽歌。", "我不会听歌。", "wǒ búhuì tīnggē.", "我不会听歌。", "I don't listen to music.", false, "Grab the mic!")
                ),
                turn2Groups = simpleLine("全場大合唱！謝謝你陪我們走完五站！", "全场大合唱！谢谢你陪我们走完五站！", "quánchǎng dà héchàng! xièxie nǐ péi wǒmen zǒuwán wǔ zhàn!", true),
                turn2Tts = "全场大合唱！谢谢你陪我们走完五站！", turn2Reading = "quánchǎng dà héchàng! xièxie nǐ péi wǒmen zǒuwán wǔ zhàn!",
                turn2English = "Full-room sing-along! Thanks for traveling all 5 cities with us!",
                turn2Options = listOf(
                    ChatReplyOption("cheers", "乾杯！下個旅程見！", "干杯！下个旅程见！", "gānbēi! xià gè lǚchéng jiàn!", "干杯！下个旅程见！", "Cheers! Next journey soon!", true, "5-City JadePass Complete!"),
                    ChatReplyOption("joy", "太牛了，666！", "太牛了，666！", "tài niú le, liù liù liù!", "太牛了，666！", "So awesome — 666!", true, "Legend status unlocked!")
                ),
                bridgeTurn1 = BridgePreview("最後一首啦！你唱廣東歌定普通話歌？", "zeoi3 hau6 jat1 sau2 laa1! nei5 coeng3 gwong2 dung1 go1 ding6 pou2 tung1 waa2 go1?", "Mandarin 还是 (háishi) = “or” ↔ Cantonese 定 (ding6) = “or”", "zh-HK"),
                bridgeTurn2 = BridgePreview("全場大合唱！多謝你陪我哋行完五站！", "cyun4 coeng4 daai6 hap6 coeng3! do1 ze6 nei5 pui4 ngo5 dei6 haang4 jyun4 ng5 zaam6!", "Grand finale: all 5 cities sing together!", "zh-HK"),
                turn1SpeakerId = "M2_male_clear", turn2SpeakerId = "M1_approved",
                turn1ClipId = "ep25_t1_cmn", turn2ClipId = "ep25_t2_cmn",
                bridgeTurn1ClipId = "ep25_t1_yue", bridgeTurn2ClipId = "ep25_t2_yue"
            )
        )
    )

    val stories: List<PocketStory> = listOf(
        PocketStory(
            storyId = "story_border_14_mins", level = StoryLevel.L2, genre = "Travel",
            titleEn = "14 Minutes Between Two Worlds", titleZh = "十四分鐘",
            titleZhSc = "十四分钟",
            titleReading = "sap6 sei3 fan1 zung1",
            setting = "HK ↔ Shenzhen", readTimeMin = 2, lineId = "line_slang", cityTag = "SZ/HK",
            hook = "Watch two short videos on the HSR — and suddenly both languages blend together.",
            paragraphs = listOf(
                StoryParagraph("b14_1", null, simpleLine("喺香港西九龍上車，睇兩條短片就到深圳。", "喺香港西九龙上车，睇两条短片就到深圳。", "hai2 hoeng1 gong2 sai1 gau2 lung4 soeng5 ce1, tai2 loeng5 tiu4 dyun2 pin2 zau6 dou3 sam1 zan3.", false), "喺香港西九龍上車，睇兩條短片就到深圳。", simpleLine("在香港西九龍上車，刷兩條短視頻就到深圳。", "在香港西九龙上车，刷两条短视频就到深圳。", "zài Xiānggǎng Xījiǔlóng shàngchē, shuā liǎng tiáo duǎnshìpín jiù dào Shēnzhèn.", true), "在香港西九龙上车，刷两条短视频就到深圳。", "Board at West Kowloon, watch two short videos — and you're in Shenzhen.", "Cantonese 短片 (dyun2 pin2) = “short video” ↔ Mandarin 短视频 (duǎnshìpín) = “short video”; 睇 (tai2) = “watch” ↔ 刷 (shuā) = “scroll”", "b14_1_yue", "b14_1_cmn"),
                StoryParagraph("b14_2", "Wing", simpleLine("啱啱仲講緊搭地鐵，轉個頭就聽到坐地鐵。", "啱啱仲讲紧搭地铁，转个头就听到坐地铁。", "aam1 aam1 zung6 gong2 gan2 daap3 dei6 tit3, zyun3 go3 tau4 zau6 teng1 dou2 co5 dei6 tit3.", false), "啱啱仲講緊搭地鐵，轉個頭就聽到坐地鐵。", simpleLine("剛剛還說著搭地鐵，一轉眼就聽到坐地鐵。", "刚刚还说着搭地铁，一转眼就听到坐地铁。", "gānggāng hái shuō zhe dā dìtiě, yì zhuǎnyǎn jiù tīngdào zuò dìtiě.", true), "刚刚还说着搭地铁，一转眼就听到坐地铁。", "A minute ago it was 搭地鐵; one stop later, 坐地铁 blends right in.", "Cantonese 啱啱 (aam1 aam1) = “just now” ↔ Mandarin 刚刚 (gānggāng) = “just now”", "b14_2_yue", "b14_2_cmn"),
                StoryParagraph("b14_3", "A-Mei", simpleLine("原來橋一直都喺度，只係我哋而家行過去。", "原来桥一直都喺度，只系我哋而家行过去。", "jyun4 loi4 kiu4 jat1 zik6 dou1 hai2 dou6, zi2 hai6 ngo5 dei6 ji4 gaa1 haang4 gwo3 heoi3.", false), "原來橋一直都喺度，只係我哋而家行過去。", simpleLine("原來橋一直都在，只是我們現在走過去了。", "原来桥一直都在，只是我们现在走过去了。", "yuánlái qiáo yìzhí dōu zài, zhǐshì wǒmen xiànzài zǒu guòqù le.", true), "原来桥一直都在，只是我们现在走过去了。", "The bridge was always there — we're finally walking across it.", "Cantonese 而家 (ji4 gaa1) = “now” ↔ Mandarin 现在 (xiànzài) = “now”", "b14_3_yue", "b14_3_cmn")
            )
        ),
        PocketStory(
            storyId = "story_ktv_finale", level = StoryLevel.L3, genre = "Finale",
            titleEn = "The Five-City Encore", titleZh = "五站大合唱",
            titleReading = "ng5 zaam6 daai6 hap6 coeng3",
            setting = "All-Star Video Call", readTimeMin = 3, lineId = "line_slang", cityTag = "ALL",
            hook = "Uncle Bo, Auntie Zhang, and Xiao Lin join on screen — no translation app needed.",
            paragraphs = listOf(
                StoryParagraph("kf_1", null, simpleLine("螢幕上閃出波叔、張姨、小林嘅視像連線。", "荧幕上闪出波叔、张姨、小林嘅视像连线。", "jing4 mok6 soeng6 sim2 ceot1 bo1 suk1, zoeng1 ji4, siu2 lam4 ge3 si6 zoeng6 lin4 sin3.", false), "螢幕上閃出波叔、張姨、小林嘅視像連線。", simpleLine("屏幕上彈出波叔、張姨、小林的視頻連線。", "屏幕上弹出波叔、张姨、小林的视频连线。", "píngmù shang tánchū Bōshū, Zhāngyí, Xiǎolín de shìpín liánxiàn.", true), "屏幕上弹出波叔、张姨、小林的视频连线。", "Uncle Bo, Auntie Zhang, and Xiao Lin pop up on video call.", "Cantonese (HK) 視像 (si6 zoeng6) = “video call” ↔ Mandarin (CN) 视频 (shìpín) = “video call” ↔ Mandarin (TW) 視訊 (shìxùn) = “video call”", "kf_1_yue", "kf_1_cmn"),
                StoryParagraph("kf_2", "All", simpleLine("乾杯！從凍檸茶到珍珠奶茶，你已經識晒！", "干杯！从冻柠茶到珍珠奶茶，你已经识晒！", "gon1 bui1! cung4 dung3 ling4 caa4 dou3 zan1 zyu1 naai5 caa4, nei5 ji5 ging1 sik1 saai3!", false), "乾杯！從凍檸茶到珍珠奶茶，你已經識晒！", simpleLine("乾杯！從冰檸檬茶到珍珠奶茶，你全都學會啦！", "干杯！从冰柠檬茶到珍珠奶茶，你全都学会啦！", "gānbēi! cóng bīng níngméngchá dào zhēnzhū nǎichá, nǐ quándōu xuéhuì la!", true), "干杯！从冰柠檬茶到珍珠奶茶，你全都学会啦！", "Cheers! From iced lemon tea to bubble tea — you know the whole map!", "Cantonese 識晒 (sik1 saai3) = “know them all” ↔ Mandarin 全都学会 (quándōu xuéhuì) = “learned them all”", "kf_2_yue", "kf_2_cmn"),
                StoryParagraph("kf_3", "A-Mei", simpleLine("下次見面，唔使靠翻譯軟件喇！", "下次见面，唔使靠翻译软件喇！", "haa6 ci3 gin3 min6, m4 sai2 kaau3 faan1 jik6 jyun5 gin6 laa3!", false), "下次見面，唔使靠翻譯軟件喇！", simpleLine("下次見面，不用靠翻譯軟件啦！", "下次见面，不用靠翻译软件啦！", "xiàcì jiànmiàn, búyòng kào fānyì ruǎnjiàn la!", true), "下次见面，不用靠翻译软件啦！", "Next time we meet — no translation app needed!", "Cantonese 唔使靠 (m4 sai2 kaau3) = “no need to rely on” ↔ Mandarin 不用靠 (búyòng kào) = “no need to rely on”", "kf_3_yue", "kf_3_cmn")
            )
        )
    )

    val shareCards: List<BridgeSharePayload> = listOf(
        BridgeSharePayload("GOAT SLANG", "世一", "sai3 jat1", "yyds", "yyds", "yǒngyuǎn de shén", listOf("world #1 (HK)", "eternal god (CN)"), "“Top-tier praise in chat.”", "line_slang", "Slang", "sc_sl_sai_yue", "sc_sl_sai_cmn"),
        BridgeSharePayload("PARTICLE MAGIC", "係咩？/ 係囉", "hai6 me1 / hai6 lo1", "是吗 / 是啊", "是嗎 / 是啊", "shì ma / shì a", listOf("spoken emojis!", "30+ moods"), "“One verb, five vibes.”", "line_slang", "Grammar", "sc_sl_part_yue", "sc_sl_part_cmn", cantoTextSc = "系咩？/ 系啰"),
        BridgeSharePayload("NUMBER CODE", "拜拜", "baai1 baai3", "88 / 666", "88 / 666", "bābā / liù liù liù", listOf("88 = bye (886 TW)", "666 = smooth!"), "“Sound-play texting codes.”", "line_slang", "Slang", "sc_sl_num_yue", "sc_sl_num_cmn"),
        BridgeSharePayload("SOFT \"NO\"", "考慮下先", "ho2 leoi6 haa5 sin1", "我考虑考虑", "我考慮考慮", "wó kǎolǜ kǎolǜ", listOf("saves face", "polite exit"), "“Turning down pitches politely.”", "line_slang", "Culture", "sc_sl_no_yue", "sc_sl_no_cmn", cantoTextSc = "考虑下先"),
        BridgeSharePayload("WARM RESPECT", "辛苦喇", "san1 fu2 laa3", "辛苦了", "辛苦了", "xīnkǔ le", listOf("worked hard", "everyday gold"), "“Thanking staff & friends.”", "line_slang", "Culture", "sc_sl_sf_yue", "sc_sl_sf_cmn"),
        BridgeSharePayload("BORDER HOP", "搭高鐵 14 分鐘", "daap3 gou1 tit3", "坐高铁 14 分钟", "坐高鐵 14 分鐘", "zuò gāotiě", listOf("HK ↔ SZ", "code-switch!"), "“Fastest city bridge.”", "line_slang", "Cross-Border", "sc_sl_hsr_yue", "sc_sl_hsr_cmn", cantoTextSc = "搭高铁 14 分钟")
    )

    val xrayItems: List<XRayLabItem> = listOf(
        XRayLabItem("x_zung", "中", "中", "zung1 / zung3", "zhōng / zhòng", "center / hit-win", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "中", "Sound core (zung1 / zung3)", "禾/金/心/月", "Meaning radical: 禾 wo4 grain, 金 gam1 metal/gold, 心 sam1 heart, 月 jyut6 flesh/moon", listOf("種 seed (zhǒng/zung2)", "鐘 clock/bell (zhōng/zung1)", "忠 loyal (zhōng/zung1)", "腫 swollen (zhǒng/zung2)"), "4 strokes", "Shared across HK/TW/SC", "Center (zhōng) vs win lottery (zhòng)!", "Real etymology: 中 (zung1 / zung3) anchors the phonetic series for 種 (zung2, 'seed'), 鐘 (zung1, 'bell'), 忠 (zung1, 'loyal'), and 腫 (zung2, 'swollen')."),
        XRayLabItem("x_zyu", "主", "主", "zyu2", "zhǔ", "master / host", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "主", "Sound core (zyu2 / zhǔ)", "亻/氵/木/言", "Meaning radical: 亻 jan4 person, 氵 seoi2 water, 木 muk6 wood, 言 jin4 speech", listOf("住 live (zhù/zyu6)", "注 pour/note (zhù/zyu3)", "柱 pillar (zhù/cyu5)", "註 annotate (zhù/zyu3)"), "5 strokes", "Shared across HK/TW/SC", "Person lives, water pours, wood holds, words annotate.", "Real etymology: 主 (zyu2 / zhǔ) drives the shared -u / -yu phonetic core!"),
        XRayLabItem("x_baa", "巴", "巴", "baa1", "bā", "cling / hope", "Phono-semantic family · 形聲字 (jing4 sing1 zi6)", true, "巴", "Sound core (baa1 / bā)", "扌/口/父/疒", "Meaning radical: 扌 sau2 hand, 口 hau2 mouth, 父 fu6 father, 疒 nik6 sickness", listOf("把 hold (bǎ/baa2)", "吧 bar (ba/baa1; particle=baa6)", "爸 dad (bà/baa4)", "疤 scar (bā/baa1)"), "4 strokes", "Shared across HK/TW/SC", "Hand holds, mouth softens, dad laughs, skin heals.", "Real etymology: 巴 (baa1 / bā) lends its clean bā/baa sound across everyday words."),
        XRayLabItem("x_nin", "您", "您", "nei5", "nín", "you (polite)", "Compound ideograph · 會意字 (wui6 ji3 zi6)", false, "你", "You (nei5 / nǐ)", "心", "Heart (sam1 / xīn), below", listOf("你 you (nǐ/nei5)", "心 heart (xīn/sam1)"), "11 strokes", "Shared across HK/TW/SC", "Memory Hook: put 你 (nei5, you) right ON TOP of your 心 (sam1, heart)!", "Memory Hook: literal visual cue for Beijing's respectful 您 (nei5 / nín, polite 'you') — keep people in your heart!")
    )

    val reviewCards: List<ReviewCardItem> = listOf(
        ReviewCardItem("rev_gaotie", "yue_gou1tit3", "Transit", ReviewCardSide("zh-HK", "gou1 tit3", "高鐵", simpleLine("高鐵", "高铁", "gou1 tit3", false), "rev_gt_yue"), ReviewCardSide("zh-CN", "gāotiě", "高铁", simpleLine("高鐵", "高铁", "gāotiě", true), "rev_gt_cmn"), "High-speed rail", "14 mins West Kowloon → Shenzhen!", "Nationwide HSR network.", "Mandarin: 高铁.", "Cantonese: 高鐵.", "line_slang", "ep_21", null),
        ReviewCardItem("rev_saijat", "yue_sai3jat1", "Slang", ReviewCardSide("zh-HK", "sai3 jat1", "世一", simpleLine("世一", "世一", "sai3 jat1", false), "rev_sj_yue"), ReviewCardSide("zh-CN", "yyds", "yyds", simpleLine("yyds", "yyds", "yyds", true), "rev_sj_cmn"), "World #1 / GOAT", "HK's go-to superlative!", "Mainland classic meme (永远的神).", "CN: yyds / 封神.", "HK: 世一.", "line_slang", "ep_22", "HK vs CN"),
        ReviewCardItem("rev_siusei", "yue_siu3sei2", "Slang", ReviewCardSide("zh-HK", "siu3 sei2", "笑死", simpleLine("笑死", "笑死", "siu3 sei2", false), "rev_ss_yue"), ReviewCardSide("zh-CN", "xiàosǐ", "笑死", simpleLine("笑死", "笑死", "xiàosǐ", true), "rev_ss_cmn"), "Laughing to death / LOL", "Same chars across HK/CN/TW!", "Universal chat laugh.", "Mandarin: 笑死.", "Cantonese: 笑死.", "line_slang", "ep_22", null),
        ReviewCardItem("rev_haime", "yue_hai6me1", "Particle", ReviewCardSide("zh-HK", "hai6 me1?", "係咩？", simpleLine("係咩？", "系咩？", "hai6 me1?", false), "rev_hm_yue"), ReviewCardSide("zh-CN", "shì ma?", "是吗？", simpleLine("是嗎？", "是吗？", "shì ma?", true), "rev_hm_cmn"), "Wait — really?! (surprise)", "咩 (me1) adds disbelief/surprise.", "Neutral surprise question.", "Mandarin: 是吗？", "Cantonese: 係咩？", "line_slang", "ep_23", "Particles"),
        ReviewCardItem("rev_hailo", "yue_hai6lo1", "Particle", ReviewCardSide("zh-HK", "hai6 lo1!", "係囉！", simpleLine("係囉！", "系啰！", "hai6 lo1!", false), "rev_hl_yue"), ReviewCardSide("zh-CN", "shì a!", "是啊！", simpleLine("是啊！", "是啊！", "shì a!", true), "rev_hl_cmn"), "I know, right! (relatable)", "囉 (lo1) = warm nod.", "Agreement particle.", "Mandarin: 是啊！", "Cantonese: 係囉！", "line_slang", "ep_23", "Particles"),
        ReviewCardItem("rev_haigaa", "yue_hai6gaa3", "Particle", ReviewCardSide("zh-HK", "hai6 gaa3", "係㗎", simpleLine("係㗎", "系㗎", "hai6 gaa3", false), "rev_hg_yue"), ReviewCardSide("zh-CN", "shì a, duì ya", "是啊，对呀", simpleLine("是啊，對呀", "是啊，对呀", "shì a, duì ya", true), "rev_hg_cmn"), "Yes, you know! (reassuring)", "Completes the 係咩 / 係囉 / 係㗎 trio!", "Friendly explanation.", "Mandarin: 是啊，对呀.", "Cantonese: 係㗎.", "line_slang", "ep_23", "Particles"),
        ReviewCardItem("rev_sanfu", "yue_san1fu2", "Respect", ReviewCardSide("zh-HK", "san1 fu2 laa3", "辛苦喇", simpleLine("辛苦喇", "辛苦喇", "san1 fu2 laa3", false), "rev_sf_yue"), ReviewCardSide("zh-CN", "xīnkǔ le", "辛苦了", simpleLine("辛苦了", "辛苦了", "xīnkǔ le", true), "rev_sf_cmn"), "Thanks for your hard work!", "Instant warmth to staff & friends.", "Everyday politeness gold.", "Mandarin: 辛苦了.", "Cantonese: 辛苦喇.", "line_slang", "ep_24", null),
        ReviewCardItem("rev_gonbui", "yue_gon1bui1", "Cheers", ReviewCardSide("zh-HK", "gon1 bui1!", "乾杯！", simpleLine("乾杯！", "干杯！", "gon1 bui1!", false), "rev_gb_yue"), ReviewCardSide("zh-CN", "gānbēi!", "干杯！", simpleLine("乾杯！", "干杯！", "gānbēi!", true), "rev_gb_cmn"), "Cheers! (bottoms up)", "乾 = gon1 (dry), NOT kin4 (乾隆/乾坤)!", "Shared toast across all 5 cities.", "Mandarin: 干杯！", "Cantonese: 乾杯！", "line_slang", "ep_25", null)
    )
}
