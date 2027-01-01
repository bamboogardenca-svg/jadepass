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
            classification = "Phono-semantic · 形聲字 (jing4 sing1 zi6) · modern 覀 (west-top radical) + 示 (si6, 'show')",
            isRealEtymology = true,
            leftComponent = "覀 (top)", leftRole = "Sound: historical phonetic (*p-); 覀 = west-top radical",
            rightComponent = "示 (bottom)", rightRole = "示 (si6, 'show') is a later shape of original 火 (fo2, 'fire')",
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
            strokeStandardNote = "Same 11-stroke form in HK/TW/SC; top is 覀 (west-top radical, 6 strokes), bottom is 示 (si6, 'show', 5 strokes).",
            strokeOrderCue = "覀 (west-top, 6) → 示 (si6, 5)",
            deepNote = "Real etymology: 票 (piu3 / piào) originally meant 'flames flying up' — Shuowen writes it with 火 (fo2, fire) and 覀 (west-top) as phonetic; the bottom 示 (si6, 'show') is a later shape change, not an altar. As a phonetic 票 (piu3) drives a big p-/b- family: 漂 (piu1, float), 飄 (piu1, flutter), 瓢 (piu4, ladle), 瞟 (piu2, glance), 標 (biu1, mark), 鏢 (biu1, dart). Its modern meaning 'ticket' grew from paper slips/notes."
        ),
        XRayLabItem(
            charId = "x_baak",
            glyphHk = "白", glyphSc = "白",
            jyutping = "baak6", pinyin = "bái",
            meaning = "white",
            classification = "Pictograph · 象形字 (zoeng6 jing4 zi6)",
            isRealEtymology = true,
            leftComponent = "白", leftRole = "Whole glyph (baak6 / bái): single-component pictograph",
            rightComponent = "日 + 丿", rightRole = "Visual cue: sun 日 (jat6) with a spark/ray (丿)",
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
            deepNote = "Real etymology: 白 (baak6 / bái) is a simple pictograph; ancient forms are often explained as an acorn or a thumb, later borrowed to mean 'white' — the original object is still debated. Cantonese reads 白 as baak6 across the board (白話 baak6 waa6 'vernacular', 明白 ming4 baak6 'understand'); there is no literary/colloquial doublet 文白 (man4 baak6) like 請 (ceng2/cing2). Don't confuse the linguistics label 白讀 (baak6 duk6, 'colloquial reading', literally 'white reading') with the character 白 (baak6) itself. 百 (baak3), 伯 (baak3), 柏 (baak3), 拍 (paak3) keep the b-/p- family."
        ),
        XRayLabItem(
            charId = "x_hau",
            glyphHk = "口", glyphSc = "口",
            jyutping = "hau2", pinyin = "kǒu",
            meaning = "mouth / opening",
            classification = "Pictograph · 象形字 (zoeng6 jing4 zi6)",
            isRealEtymology = true,
            leftComponent = "口", leftRole = "Picture: open mouth (hau2 / kǒu, radical 30)",
            rightComponent = "口", rightRole = "Meaning radical in 吃 (hek3, eat), 喝 (hot3, drink), 叫 (giu3, shout), 問 (man6, ask)",
            soundFamily = listOf(
                "口 mouth (kǒu/hau2)",
                "扣 fasten/deduct (kòu/kau3)",
                "叩 knock (kòu/kau3)"
            ),
            strokeCountLabel = "3 strokes",
            strokeStandardNote = "Same 3-stroke form in HK/TW/SC.",
            strokeOrderCue = "丨 → 𠃍 → 一",
            deepNote = "Real etymology: 口 (hau2 / kǒu) draws an open mouth and is the 30th radical — the go-to meaning component for mouth actions (吃 hek3 'eat', 喝 hot3 'drink', 叫 giu3 'shout', 問 man6 'ask', 唱 coeng3 'sing'). As a phonetic it is rare: 扣 (kau3, fasten/deduct) and 叩 (kau3, knock). 口 also means 'opening': 入口 (jap6 hau2, entrance), 出口 (ceot1 hau2, exit), 門口 (mun4 hau2, doorway)."
        ),
        XRayLabItem(
            charId = "x_pei",
            glyphHk = "皮", glyphSc = "皮",
            jyutping = "pei4", pinyin = "pí",
            meaning = "skin / hide",
            classification = "Compound ideograph · 會意字 (wui6 ji3 zi6) · own radical",
            isRealEtymology = true,
            leftComponent = "皮", leftRole = "Whole glyph (pei4 / pí): hand stripping a hide",
            rightComponent = "又 (historical)", rightRole = "Hand (又 jau6) — fused into modern 皮 (pei4)",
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
            strokeStandardNote = "Same 5-stroke form in HK/TW/SC; 皮 (pei4) is its own radical (107).",
            strokeOrderCue = "乛 → 丿 → 丨 → ㇇ → ㇏",
            deepNote = "Real etymology: oracle-bone 皮 (pei4 / pí) showed a hand (又 jau6) stripping hide from an animal, giving 'skin/hide'; Shuowen also mentions a phonetic element, so it sits between 會意 (wui6 ji3, compound ideograph) and 形聲 (jing4 sing1, phono-semantic). It is radical 107 itself. Its phonetic family swings between Cantonese b- and p-: 波 (bo1, wave), 坡 (bo1, slope) vs 破 (po3, break), 披 (pei1, drape), 疲 (pei4, tired), and 被 (pei5, quilt / bei6, passive 'by')."
        ),
        XRayLabItem(
            charId = "x_toi",
            glyphHk = "台", glyphSc = "台",
            jyutping = "toi4", pinyin = "tái",
            meaning = "platform / station / table",
            classification = "Homograph & simplified substitute (臺 toi4 → 台 toi4, both 'platform')",
            isRealEtymology = false,
            leftComponent = "厶 (top)", leftRole = "Historical phonetic 㠯 (yǐ, 'self') → now 厶",
            rightComponent = "口 (bottom)", rightRole = "Meaning: mouth (口 hau2) — original 台 (toi4 / tái) meant 'to speak'",
            soundFamily = listOf(
                "台 platform (tái/toi4)",
                "臺 platform (tái/toi4; traditional full form)",
                "檯 table (tái/toi4; 搭檯 daap3 toi2 'share a table')",
                "颱 typhoon (tái/toi4; 颱風 toi4 fung1 'typhoon')",
                "抬 carry/lift (tái/toi4)",
                "胎 fetus (tāi/toi1)",
                "苔 moss (tái/toi4)"
            ),
            strokeCountLabel = "5 strokes (台)",
            strokeStandardNote = "HK/TW/SC share 台 (toi4); full 臺 (toi4, 14 strokes) for 臺灣 (toi4 waan1, Taiwan) / 舞臺 (mou5 toi4, stage) in TW, 檯/枱 (toi4, tables), 颱 (toi4) in 颱風 (toi4 fung1, typhoon).",
            strokeOrderCue = "厶 (2: slash-turn, dot) → 口 (hau2, 3)",
            deepNote = "Memory Hook / honest caveat: 台 (toi4 / tái) originally meant 'to speak' (口 hau2 'mouth' + 㠯 yǐ phonetic). The modern 'platform/station' meaning is a merger with 臺 (toi4, traditional full form). HK everyday writes 台 for 平台 (ping4 toi4, platform) / 舞台 (mou5 toi4, stage) / 月台 (jyut6 toi4, platform); Taiwan keeps 臺 for official 臺灣 (toi4 waan1, Taiwan) / 舞臺 (mou5 toi4, stage); tables are 檯 or 枱 (both toi4) — 搭檯 (daap3 toi2, 'share a table') changes tone to toi2."
        ),
        XRayLabItem(
            charId = "x_fan",
            glyphHk = "分", glyphSc = "分",
            jyutping = "fan1 / fan6", pinyin = "fēn / fèn",
            meaning = "divide / minute (fan1) · share/part (fan6)",
            classification = "Compound ideograph · 會意字 (wui6 ji3 zi6)",
            isRealEtymology = true,
            leftComponent = "八 (top)", leftRole = "Meaning: split / divide (八 baat3 = to part)",
            rightComponent = "刀 (bottom)", rightRole = "Meaning: knife (刀 dou1)",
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
            strokeOrderCue = "八 (baat3, 2: 丿, ㇏) → 刀 (dou1, 2: 𠃌, 丿)",
            deepNote = "Real etymology: 刀 (dou1, knife) cuts something and 八 (baat3, eight/'to part') shows the pieces separating — 'to divide'. That gives both readings: Cantonese fan1 = to divide / a minute (一分鐘 jat1 fan1 zung1 'one minute'); fan6 = a share, portion or duty (過分 gwo3 fan6 'excessive', 分量 fan6 loeng6 'weight/portion'), mirrored by Mandarin fēn vs fèn. The noun 份 (fan6, share/copy) keeps the fan6 tone."
        ),
        XRayLabItem(
            charId = "x_ding",
            glyphHk = "丁", glyphSc = "丁",
            jyutping = "ding1", pinyin = "dīng",
            meaning = "4th Heavenly Stem · small piece",
            classification = "Pictograph · 象形字 (zoeng6 jing4 zi6)",
            isRealEtymology = true,
            leftComponent = "丁", leftRole = "Whole glyph (ding1 / dīng): nail head seen from above",
            rightComponent = "一 + 亅", rightRole = "Visual: 一 (jat1, cap) + 亅 (hook, shaft)",
            soundFamily = listOf(
                "丁 stem/piece (dīng/ding1)",
                "釘 nail (dīng/deng1; literary reading ding1)",
                "叮 sting/buzz (dīng/ding1)",
                "訂 order/book (dìng/deng6)",
                "頂 top (dǐng/ding2)",
                "打 hit/dozen (dǎ/daa2)"
            ),
            strokeCountLabel = "2 strokes",
            strokeStandardNote = "Same 2-stroke form in HK/TW/SC.",
            strokeOrderCue = "一 (jat1) → 亅 (hook)",
            deepNote = "Real etymology: 丁 (ding1 / dīng) pictured a nail head from above — it is the original character behind 釘 (deng1 / ding1, nail). It was then borrowed for the 4th Heavenly Stem (甲乙丙丁 gaap3 jyut6 bing2 ding1), for 'adult man' (人丁 jan4 ding1), and for 'small piece' (肉丁 juk6 ding1, diced meat; 一丁點 jat1 ding1 dim2, a tiny bit). 釘 still carries the nail meaning with a literary/colloquial split ding1 / deng1; 打 (daa2, hit/dozen) is an irregular member of the family."
        ),
        XRayLabItem(
            charId = "x_tung",
            glyphHk = "同", glyphSc = "同",
            jyutping = "tung4", pinyin = "tóng",
            meaning = "same · with/and (Cantonese 同埋 tung4 maai4)",
            classification = "Compound ideograph · 會意字 (wui6 ji3 zi6)",
            isRealEtymology = true,
            leftComponent = "冂 (outer)", leftRole = "Meaning: cover / enclosure (冂 = cover radical; all together)",
            rightComponent = "一 + 口", rightRole = "Meaning: 一 (jat1, one) + 口 (hau2, mouth) — one mouth / one voice",
            soundFamily = listOf(
                "同 same (tóng/tung4)",
                "銅 copper (tóng/tung4)",
                "桐 paulownia tree (tóng/tung4)",
                "筒 tube (tǒng/tung4)",
                "洞 hole/cave (dòng/dung6)"
            ),
            strokeCountLabel = "6 strokes",
            strokeStandardNote = "Same 6-stroke form in HK/TW/SC.",
            strokeOrderCue = "冂 (cover radical, 2: 丨, 𠃌) → 一 (jat1) → 口 (hau2, 3)",
            deepNote = "Real etymology: 冂 (cover) over 一 (jat1, one) + 口 (hau2, mouth) — 'all mouths under one roof agree' → same. In Cantonese 同 (tung4) is the everyday word for 'and / with': 我同你去 (ngo5 tung4 nei5 heoi3) 'I'll go with you'; 同埋 (tung4 maai4) 'and / together with'. Mandarin uses 和 (hé, 'and') / 跟 (gēn, 'with') in speech and keeps 同 (tóng) for formal compounds (同學 tung4 hok6, classmate; 同事 tung4 si6, colleague)."
        ),
        XRayLabItem(
            charId = "x_si",
            glyphHk = "司", glyphSc = "司",
            jyutping = "si1", pinyin = "sī",
            meaning = "manage / office",
            classification = "Compound ideograph · 會意字 (wui6 ji3 zi6) · mirror of 后 (hau6, 'queen/after')",
            isRealEtymology = true,
            leftComponent = "㇆ (outer)", leftRole = "Hand/authority (early mirror of 后 hau6)",
            rightComponent = "一 + 口", rightRole = "一 (jat1, one) + 口 (hau2, mouth): issuing orders / keeping records",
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
            strokeOrderCue = "㇆ → 一 (jat1) → 口 (hau2, 3)",
            deepNote = "Real etymology: early 司 (si1 / sī) is the mirror image of 后 (hau6) and was analyzed as a hand/mouth administering affairs → manage, office. It powers 公司 (gung1 si1, company), 司機 (si1 gei1, driver), 上司 (soeng6 si1, boss), 司儀 (si1 ji4, MC). The sound family looks split in Cantonese (si-/ci-/zi-) but merges in Mandarin (sī/cí/sì): 詞 (ci4, word/lyric), 祠 (ci4, shrine), 伺 (si6, serve/wait), 飼 (zi6, feed), 嗣 (zi6, heir)."
        ),
        XRayLabItem(
            charId = "x_zau",
            glyphHk = "走", glyphSc = "走",
            jyutping = "zau2", pinyin = "zǒu",
            meaning = "leave / hold it (Cantonese) · walk/go (Mandarin)",
            classification = "Compound ideograph · 會意字 (wui6 ji3 zi6)",
            isRealEtymology = true,
            leftComponent = "夭 → 土 (top)", leftRole = "Meaning: running person — 夭 (jiu1, running figure) later shaped as 土 (tou2, earth)",
            rightComponent = "止 (bottom)", rightRole = "Meaning: foot (止 zi2, stop/foot)",
            soundFamily = listOf(
                "走 leave/hold (zǒu/zau2)",
                "起 rise (qǐ/hei2)",
                "超 exceed (chāo/ciu1)",
                "越 cross/exceed (yuè/jyut6)",
                "趣 interest (qù/ceoi3)",
                "趕 rush (gǎn/gon2)"
            ),
            strokeCountLabel = "7 strokes",
            strokeStandardNote = "Same 7-stroke form in HK/TW/SC; 走 (zau2, 'run/walk') is the 'run' meaning radical 走字旁 (zau2 zi6 pong4) in 起 (hei2, rise) / 超 (ciu1, exceed) / 越 (jyut6, cross).",
            strokeOrderCue = "土 (tou2, 3: 一, 丨, 一) → 止-like (zi2, 4: 丨, 一, 丿, ㇏)",
            deepNote = "False-friend spotlight: Mandarin 走 (zǒu) means 'walk / go', but Cantonese 走 (zau2) usually means 'to leave / run off' (佢走咗 keoi5 zau2 zo2, 'he left') and, in café orders, 'hold it / leave it out': 走冰 (zau2 bing1) = no ice, 走甜 (zau2 tim4) = no sugar, 走青 (zau2 ceng1) = no scallions. The original meaning was 'run' (still in 奔走 ban1 zau2 'run about', 走馬看花 zau2 maa5 hon3 faa1 'a quick look'). For 'walk' Cantonese says 行 (haang4); for 'go' 去 (heoi3). Note this soundFamily is a meaning-radical family, not a phonetic one."
        )
    )
}
