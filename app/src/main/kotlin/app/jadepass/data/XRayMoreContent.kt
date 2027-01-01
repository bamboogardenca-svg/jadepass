package app.jadepass.data

/**
 * Wave 10+ X-Ray Character Lab additions (10 next families, text-only).
 * Kept in a dedicated file so existing line content stays untouched.
 * Honesty rule: [XRayLabItem.isRealEtymology] is true ONLY when the
 * decomposition reflects real historical/etymological structure.
 */
object XRayMoreContent {
    val items: List<XRayLabItem> = listOf(
        XRayLabItem(
            charId = "x_piu",
            glyphHk = "票", glyphSc = "票",
            jyutping = "piu3", pinyin = "piào",
            meaning = "ticket",
            classification = "Phono-semantic (形聲字) · modern 覀 + 示",
            isRealEtymology = true,
            leftComponent = "覀 (top)", leftRole = "Sound: historical phonetic (*p-)",
            rightComponent = "示 (bottom)", rightRole = "Later shape of original 火 (fire)",
            soundFamily = listOf(
                "票 ticket (piào/piu3)",
                "漂 float/rinse (piāo/piu1 · piǎo/piu3)",
                "飄 flutter (piāo/piu1)",
                "瓢 ladle (piáo/piu4)",
                "瞟 glance (piǎo/piu2)",
                "標 mark/sign (biāo/biu1)",
                "鏢 dart (biāo/biu1)"
            ),
            strokeCountLabel = "11 strokes",
            strokeStandardNote = "Same 11-stroke form in HK/TW/SC; top is 覀 (6 strokes), bottom is 示 (5 strokes).",
            strokeOrderCue = "覀 (6) → 示 (5)",
            deepNote = "Real etymology: 票 originally meant 'flames flying up' — Shuowen writes it with 火 (fire) and 覀 as phonetic; the bottom 示 is a later shape change, not an altar. As a phonetic 票 drives a big p-/b- family: 漂 float, 飄 flutter, 瓢 ladle, 瞟 glance, 標 mark, 鏢 dart. Its modern meaning 'ticket' grew from paper slips/notes."
        ),
        XRayLabItem(
            charId = "x_baak",
            glyphHk = "白", glyphSc = "白",
            jyutping = "baak6", pinyin = "bái",
            meaning = "white",
            classification = "Pictograph (象形字)",
            isRealEtymology = true,
            leftComponent = "白", leftRole = "Whole glyph: single-component pictograph",
            rightComponent = "日 + 丿", rightRole = "Visual cue: sun with a spark/ray",
            soundFamily = listOf(
                "白 white (bái/baak6)",
                "百 hundred (bǎi/baak3)",
                "伯 uncle (bó/baak3)",
                "柏 cypress (bǎi/baak3)",
                "陌 path (mò/mak6)",
                "拍 clap (pāi/paak3)"
            ),
            strokeCountLabel = "5 strokes",
            strokeStandardNote = "Same 5-stroke form in HK/TW/SC.",
            strokeOrderCue = "丿 → 丨 → 𠃍 → 一 → 一",
            deepNote = "Real etymology: 白 is a simple pictograph; ancient forms are often explained as an acorn or a thumb, later borrowed to mean 'white' — the original object is still debated. Cantonese reads 白 as baak6 across the board (白話, 明白); there is no 文白 doublet like 請 ceng2/cing2. Don't confuse the linguistics label 白讀 ('colloquial reading', literally 'white reading') with the character 白 itself. 百/伯/柏/拍 keep the b-/p- family."
        ),
        XRayLabItem(
            charId = "x_hau",
            glyphHk = "口", glyphSc = "口",
            jyutping = "hau2", pinyin = "kǒu",
            meaning = "mouth / opening",
            classification = "Pictograph (象形字)",
            isRealEtymology = true,
            leftComponent = "口", leftRole = "Picture: open mouth (radical 30)",
            rightComponent = "口", rightRole = "Meaning radical: 吃/喝/叫/問",
            soundFamily = listOf(
                "口 mouth (kǒu/hau2)",
                "扣 fasten/deduct (kòu/kau3)",
                "叩 knock (kòu/kau3)"
            ),
            strokeCountLabel = "3 strokes",
            strokeStandardNote = "Same 3-stroke form in HK/TW/SC.",
            strokeOrderCue = "丨 → 𠃍 → 一",
            deepNote = "Real etymology: 口 draws an open mouth and is the 30th radical — the go-to meaning component for mouth actions (吃 eat, 喝 drink, 叫 shout, 問 ask, 唱 sing). As a phonetic it is rare: 扣 fasten/deduct and 叩 knock (both kau3). 口 also means 'opening': 入口 entrance, 出口 exit, 門口 doorway."
        ),
        XRayLabItem(
            charId = "x_pei",
            glyphHk = "皮", glyphSc = "皮",
            jyutping = "pei4", pinyin = "pí",
            meaning = "skin / hide",
            classification = "Compound ideograph (會意字) · own radical",
            isRealEtymology = true,
            leftComponent = "皮", leftRole = "Whole glyph: hand stripping a hide",
            rightComponent = "又 (historical)", rightRole = "Hand — fused into modern 皮",
            soundFamily = listOf(
                "皮 skin (pí/pei4)",
                "波 wave (bō/bo1)",
                "坡 slope (pō/bo1)",
                "破 break (pò/po3)",
                "披 drape (pī/pei1)",
                "疲 tired (pí/pei4)",
                "被 quilt (bèi/pei5; passive bèi/bei6)"
            ),
            strokeCountLabel = "5 strokes",
            strokeStandardNote = "Same 5-stroke form in HK/TW/SC; 皮 is its own radical (107).",
            strokeOrderCue = "乛 → 丿 → 丨 → ㇇ → ㇏",
            deepNote = "Real etymology: oracle-bone 皮 showed a hand (又) stripping hide from an animal, giving 'skin/hide'; Shuowen also mentions a phonetic element, so it sits between 會意 and 形聲. It is radical 107 itself. Its phonetic family swings between Canto b- and p-: 波 bo1, 坡 bo1 vs 破 po3, 披 pei1, 疲 pei4, and 被 pei5 (quilt) / bei6 (passive 'by')."
        ),
        XRayLabItem(
            charId = "x_toi",
            glyphHk = "台", glyphSc = "台",
            jyutping = "toi4", pinyin = "tái",
            meaning = "platform / station / table",
            classification = "Homograph & simplified substitute (臺 → 台)",
            isRealEtymology = false,
            leftComponent = "厶 (top)", leftRole = "Historical phonetic 㠯 yǐ (now 厶)",
            rightComponent = "口 (bottom)", rightRole = "Meaning: mouth — original 台 meant 'to speak'",
            soundFamily = listOf(
                "台 platform (tái/toi4)",
                "臺 platform (tái/toi4; traditional full form)",
                "檯 table (tái/toi4; 搭檯 share a table toi2)",
                "颱 typhoon (tái/toi4; 颱風)",
                "抬 carry/lift (tái/toi4)",
                "胎 fetus (tāi/toi1)",
                "苔 moss (tái/toi4)"
            ),
            strokeCountLabel = "5 strokes (台)",
            strokeStandardNote = "HK/TW/SC share 台; full 臺 (14 strokes) for 臺灣/舞臺 in TW, 檯/枱 for tables, 颱 for 颱風.",
            strokeOrderCue = "厶 (2: 撇折, 點) → 口 (3)",
            deepNote = "Memory Hook / honest caveat: 台 originally meant 'to speak' (口 mouth + 㠯 phonetic). The modern 'platform/station' meaning is a merger with 臺 (traditional full form). HK everyday writes 台 for 平台/舞台/月台; Taiwan keeps 臺 for official 臺灣/舞臺; tables are 檯 or 枱 — 搭檯 'share a table' changes tone to toi2 (daap3 toi2)."
        ),
        XRayLabItem(
            charId = "x_fan",
            glyphHk = "分", glyphSc = "分",
            jyutping = "fan1 / fan6", pinyin = "fēn / fèn",
            meaning = "divide / minute (fan1) · share/part (fan6)",
            classification = "Compound ideograph (會意字)",
            isRealEtymology = true,
            leftComponent = "八 (top)", leftRole = "Meaning: split / divide (八 = to part)",
            rightComponent = "刀 (bottom)", rightRole = "Meaning: knife",
            soundFamily = listOf(
                "分 divide/minute (fēn/fan1; share fèn/fan6)",
                "份 share/copy (fèn/fan6)",
                "粉 powder (fěn/fan2)",
                "芬 fragrant (fēn/fan1)",
                "紛 tangled (fēn/fan1)",
                "盆 basin (pén/pun4)",
                "貧 poor (pín/pan4)"
            ),
            strokeCountLabel = "4 strokes",
            strokeStandardNote = "Same 4-stroke form in HK/TW/SC.",
            strokeOrderCue = "八 (2: 丿, ㇏) → 刀 (2: 𠃌, 丿)",
            deepNote = "Real etymology: 刀 (knife) cuts something and 八 shows the pieces separating — 'to divide'. That gives both readings: Cantonese fan1 = to divide / a minute (一分鐘 jat1 fan1 zung1); fan6 = a share, portion or duty (過分 gwo3 fan6, 分量 fan6 loeng6), mirrored by Mandarin fēn vs fèn. The noun 份 fan6 (share/copy) keeps the fan6 tone."
        ),
        XRayLabItem(
            charId = "x_ding",
            glyphHk = "丁", glyphSc = "丁",
            jyutping = "ding1", pinyin = "dīng",
            meaning = "4th Heavenly Stem · small piece",
            classification = "Pictograph (象形字)",
            isRealEtymology = true,
            leftComponent = "丁", leftRole = "Whole glyph: nail head seen from above",
            rightComponent = "一 + 亅", rightRole = "Visual: nail cap + shaft",
            soundFamily = listOf(
                "丁 stem/piece (dīng/ding1)",
                "釘 nail (dīng/deng1; literary ding1)",
                "叮 sting/buzz (dīng/ding1)",
                "訂 order/book (dìng/deng6)",
                "頂 top (dǐng/ding2)",
                "打 hit/dozen (dǎ/daa2)"
            ),
            strokeCountLabel = "2 strokes",
            strokeStandardNote = "Same 2-stroke form in HK/TW/SC.",
            strokeOrderCue = "一 → 亅",
            deepNote = "Real etymology: 丁 pictured a nail head from above — it is the original character behind 釘 nail. It was then borrowed for the 4th Heavenly Stem (甲乙丙丁), for 'adult man' (人丁), and for 'small piece' (肉丁 diced meat, 一丁點 a tiny bit). 釘 still carries the nail meaning with a literary/colloquial split ding1 / deng1; 打 (hit/dozen) is an irregular member of the family."
        ),
        XRayLabItem(
            charId = "x_tung",
            glyphHk = "同", glyphSc = "同",
            jyutping = "tung4", pinyin = "tóng",
            meaning = "same · with/and (Cantonese 同埋)",
            classification = "Compound ideograph (會意字)",
            isRealEtymology = true,
            leftComponent = "冂 (outer)", leftRole = "Meaning: cover / enclosure (all together)",
            rightComponent = "一 + 口", rightRole = "Meaning: one mouth / one voice",
            soundFamily = listOf(
                "同 same (tóng/tung4)",
                "銅 copper (tóng/tung4)",
                "桐 paulownia tree (tóng/tung4)",
                "筒 tube (tǒng/tung4)",
                "洞 hole/cave (dòng/dung6)"
            ),
            strokeCountLabel = "6 strokes",
            strokeStandardNote = "Same 6-stroke form in HK/TW/SC.",
            strokeOrderCue = "冂 (2: 丨, 𠃌) → 一 → 口 (3)",
            deepNote = "Real etymology: 冂 (a cover) over 一 + 口 — 'all mouths under one roof agree' → same. In Cantonese 同 tung4 is the everyday word for 'and / with': 我同你去 (ngo5 tung4 nei5 heoi3) 'I'll go with you'; 同埋 tung4 maai4 'and / together with'. Mandarin uses 和 hé / 跟 gēn in speech and keeps 同 for formal compounds (同學 classmate, 同事 colleague)."
        ),
        XRayLabItem(
            charId = "x_si",
            glyphHk = "司", glyphSc = "司",
            jyutping = "si1", pinyin = "sī",
            meaning = "manage / office",
            classification = "Compound ideograph (會意字) · mirror of 后",
            isRealEtymology = true,
            leftComponent = "㇆ (outer)", leftRole = "Hand/authority (early mirror of 后)",
            rightComponent = "一 + 口", rightRole = "Mouth: issuing orders / keeping records",
            soundFamily = listOf(
                "司 manage/office (sī/si1)",
                "詞 word/lyric (cí/ci4)",
                "祠 shrine (cí/ci4)",
                "伺 serve/wait (sì/si6)",
                "飼 feed (sì/zi6)",
                "嗣 heir (sì/zi6)"
            ),
            strokeCountLabel = "5 strokes",
            strokeStandardNote = "Same 5-stroke form in HK/TW/SC.",
            strokeOrderCue = "㇆ → 一 → 口 (3)",
            deepNote = "Real etymology: early 司 is the mirror image of 后 and was analyzed as a hand/mouth administering affairs → manage, office. It powers 公司 company, 司機 driver, 上司 boss, 司儀 MC. The sound family looks split in Cantonese (si-/ci-/zi-) but merges in Mandarin (sī/cí/sì): 詞, 祠, 伺, 飼, 嗣."
        ),
        XRayLabItem(
            charId = "x_zau",
            glyphHk = "走", glyphSc = "走",
            jyutping = "zau2", pinyin = "zǒu",
            meaning = "leave / hold it (Cantonese) · walk/go (Mandarin)",
            classification = "Compound ideograph (會意字)",
            isRealEtymology = true,
            leftComponent = "夭 → 土 (top)", leftRole = "Meaning: running person (夭 later shaped as 土)",
            rightComponent = "止 (bottom)", rightRole = "Meaning: foot",
            soundFamily = listOf(
                "走 leave/hold (zǒu/zau2)",
                "起 rise (qǐ/hei2)",
                "超 exceed (chāo/ciu1)",
                "越 cross/exceed (yuè/jyut6)",
                "趣 interest (qù/ceoi3)",
                "趕 rush (gǎn/gon2)"
            ),
            strokeCountLabel = "7 strokes",
            strokeStandardNote = "Same 7-stroke form in HK/TW/SC; 走 is the 'run' meaning radical (走字旁) in 起/超/越.",
            strokeOrderCue = "土 (3: 一, 丨, 一) → 止-like (4: 丨, 一, 丿, ㇏)",
            deepNote = "False-friend spotlight: Mandarin 走 zǒu means 'walk / go', but Cantonese 走 zau2 usually means 'to leave / run off' (佢走咗 he left) and, in café orders, 'hold it / leave it out': 走冰 zau2 bing1 = no ice, 走甜 = no sugar, 走青 = no scallions. The original meaning was 'run' (still in 奔走, 走馬看花). For 'walk' Cantonese says 行 haang4; for 'go' 去 heoi3. Note this soundFamily is a meaning-radical family, not a phonetic one."
        )
    )
}
