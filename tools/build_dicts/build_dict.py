#!/usr/bin/env python3
"""
Reproducible offline dictionary pipeline for JadePass (玉通).

Builds a strictly isolated, deterministic, read-only SQLite FTS5 `dictionary.db`
from CC-CEDICT (CC BY-SA 4.0) + CC-Canto (CC BY-SA 3.0), merged with curated
editorial overrides. Never mixes user data and never bundles words.hk.

Usage:
  # Built-in curated starter dictionary (zero network required, ideal for CI / Wave 2 dev):
  python3 tools/build_dicts/build_dict.py --sample \
      --out app/src/main/assets/databases/dictionary.db \
      --manifest app/src/main/assets/databases/dictionary_manifest.json

  # Full 120k+ upstream CC-CEDICT + CC-Canto build:
  python3 tools/build_dicts/build_dict.py \
      --cedict data/cedict_ts.u8 \
      --cccanto data/cccanto-webdist.txt \
      --cedict-canto data/cccedict-canto-readings-150923.txt \
      --out app/src/main/assets/databases/dictionary.db \
      --manifest app/src/main/assets/databases/dictionary_manifest.json
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sqlite3
import sys
from dataclasses import asdict, dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Dict, Iterable, List, Optional, Tuple

SCHEMA_VERSION = 1

# Regex for CC-CEDICT / CC-Canto lines:
# 傳統 简体 [pin1 yin1] /gloss 1/gloss 2/
# 傳統 简体 [pin1 yin1] {jyut6 ping3} /gloss 1/gloss 2/
CEDICT_RE = re.compile(
    r"^(?P<trad>\S+)\s+(?P<simp>\S+)\s+\[(?P<pinyin>[^\]]+)\]\s+"
    r"(?:\{(?P<jyutping>[^\}]+)\}\s+)?/(?P<gloss>.+)/\s*$"
)
CANTO_READINGS_RE = re.compile(
    r"^(?P<trad>\S+)\s+(?P<simp>\S+)\s+\[(?P<pinyin>[^\]]+)\]\s+\{(?P<jyutping>[^\}]+)\}\s*$"
)

# Valid Jyutping syllable: letters + tone 1..6 (optional *2 changed tone or *alt reading like zing3*zeng3)
JYUTPING_SYLLABLE_RE = re.compile(r"^[a-zA-Z]+[1-6](?:\*(?:[1-6]|[a-zA-Z]+[1-6]))?$")
# Strictly reject impossible Cantonese tone digits 0, 7, 8, 9 anywhere attached to a latin syllable
INVALID_JYUTPING_TONE_RE = re.compile(r"[a-zA-Z]+[0789]")
JYUTPING_PUNCT_STRIP = ",，。．、:：;；!?！？/·-()（）[]「」\"'’‘…—"

TONE_MARKS = {
    "a": ["ā", "á", "ǎ", "à", "a"],
    "e": ["ē", "é", "ě", "è", "e"],
    "i": ["ī", "í", "ǐ", "ì", "i"],
    "o": ["ō", "ó", "ǒ", "ò", "o"],
    "u": ["ū", "ú", "ǔ", "ù", "u"],
    "ü": ["ǖ", "ǘ", "ǚ", "ǜ", "ü"],
}


@dataclass(frozen=True)
class DictEntry:
    entry_uid: str
    trad_hk: str
    trad_tw: str
    simp_cn: str
    jyutping: str
    pinyin_num: str
    pinyin_mark: str
    english: str
    pos: str = ""
    region_tag: str = "Pan-Chinese"
    register_tag: str = "Neutral"
    mandarin_equiv_hk: str = ""
    mandarin_equiv_sc: str = ""
    bridge_shift: str = ""
    editorial_note: str = ""
    source: str = "jadepass-sample"
    license: str = "CC BY-SA 4.0 / CC BY-SA 3.0"
    is_common: int = 0


def normalize_plain_romanization(text: str) -> str:
    """Normalize romanization for toneless search (ü/u:/v -> u, strip tone digits & diacritics)."""
    lowered = text.lower().replace("u:", "u").replace("ü", "u").replace("v", "u")
    # Replace tone-marked vowels with plain ASCII
    replacements = {
        "ā": "a", "á": "a", "ǎ": "a", "à": "a",
        "ē": "e", "é": "e", "ě": "e", "è": "e",
        "ī": "i", "í": "i", "ǐ": "i", "ì": "i",
        "ō": "o", "ó": "o", "ǒ": "o", "ò": "o",
        "ū": "u", "ú": "u", "ǔ": "u", "ù": "u",
        "ǖ": "u", "ǘ": "u", "ǚ": "u", "ǜ": "u",
    }
    for src, dst in replacements.items():
        lowered = lowered.replace(src, dst)
    # Strip changed-tone annotations (*2) and tone digits
    lowered = re.sub(r"\*[1-6]", "", lowered)
    lowered = re.sub(r"[1-6]", "", lowered)
    lowered = re.sub(r"\s+", " ", lowered).strip()
    return lowered


def pinyin_syllable_to_mark(syllable: str) -> str:
    """Convert a numbered pinyin syllable like 'ni3' or 'lv4' to tone-marked 'nǐ' / 'lǜ'."""
    raw = syllable.replace("u:", "ü").replace("U:", "Ü").replace("v", "ü").replace("V", "Ü")
    m = re.match(r"^([a-zA-ZüÜ]+)([1-5])$", raw)
    if not m:
        return raw
    base, tone_str = m.group(1), m.group(2)
    tone = int(tone_str)
    if tone == 5:
        return base
    lower = base.lower()
    # Standard tone placement rule: a/e, then ou (mark o), else last vowel
    idx = -1
    if "a" in lower:
        idx = lower.index("a")
    elif "e" in lower:
        idx = lower.index("e")
    elif "ou" in lower:
        idx = lower.index("o")
    else:
        for i in range(len(lower) - 1, -1, -1):
            if lower[i] in TONE_MARKS:
                idx = i
                break
    if idx == -1:
        return base
    ch = lower[idx]
    marked = TONE_MARKS[ch][tone - 1]
    if base[idx].isupper():
        marked = marked.upper()
    return base[:idx] + marked + base[idx + 1 :]


def pinyin_num_to_mark(pinyin_num: str) -> str:
    return " ".join(pinyin_syllable_to_mark(tok) for tok in pinyin_num.split())


def tokenize_hanzi_for_fts(text: str) -> str:
    """
    Pre-tokenize Hanzi into space-separated unigrams + bigrams so SQLite FTS5
    unicode61 tokenizer matches single chars & 2-char words instantly.
    """
    chars = [ch for ch in text if not ch.isspace()]
    if not chars:
        return ""
    tokens: List[str] = list(chars)
    for i in range(len(chars) - 1):
        tokens.append(chars[i] + chars[i + 1])
    # Deduplicate while preserving order for compact index
    seen = set()
    ordered = []
    for t in tokens:
        if t not in seen:
            seen.add(t)
            ordered.append(t)
    return " ".join(ordered)


def make_stable_uid(prefix: str, trad: str, reading: str) -> str:
    digest = hashlib.sha1(f"{prefix}|{trad}|{reading}".encode("utf-8")).hexdigest()[:10]
    return f"{prefix}_{digest}"


def parse_cedict_file(path: Path, source_name: str, license_name: str) -> List[DictEntry]:
    entries: List[DictEntry] = []
    with path.open("r", encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            m = CEDICT_RE.match(line)
            if not m:
                continue
            trad = m.group("trad")
            simp = m.group("simp")
            pinyin_num = m.group("pinyin").strip()
            jyutping = (m.group("jyutping") or "").strip()
            gloss = "; ".join(part.strip() for part in m.group("gloss").split("/") if part.strip())
            prefix = "yue" if source_name == "cc-canto" else "cmn"
            uid = make_stable_uid(prefix, trad, jyutping or pinyin_num)
            entries.append(
                DictEntry(
                    entry_uid=uid,
                    trad_hk=trad,
                    trad_tw=trad,
                    simp_cn=simp,
                    jyutping=jyutping,
                    pinyin_num=pinyin_num,
                    pinyin_mark=pinyin_num_to_mark(pinyin_num),
                    english=gloss,
                    region_tag="HK" if source_name == "cc-canto" else "Pan-Chinese",
                    source=source_name,
                    license=license_name,
                )
            )
    return entries


def load_canto_readings_map(path: Path) -> Dict[Tuple[str, str], str]:
    """Optional CC-Canto readings overlay for CC-CEDICT entries: (trad, simp) -> jyutping."""
    mapping: Dict[Tuple[str, str], str] = {}
    with path.open("r", encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            m = CANTO_READINGS_RE.match(line) or CEDICT_RE.match(line)
            if m and m.group("jyutping"):
                mapping[(m.group("trad"), m.group("simp"))] = m.group("jyutping").strip()
    return mapping


def built_in_sample_entries() -> List[DictEntry]:
    """
    Rich curated sample dataset (Zero network required) covering Line 1,
    everyday Hong Kong Cantonese & Putonghua vocabulary, false friends,
    particles, checked tones, and changed tones (變調).
    """
    rows = [
        ("yue_dong3ling4caa4", "凍檸茶", "凍檸茶", "冻柠茶", "dung3 ning4 caa4", "dong4 ning2 cha2", "dòng níngchá", "iced lemon tea", "Drink", "HK", "Colloquial", "冰檸檬茶", "冰柠檬茶", "Canto 凍檸茶 ↔ Putonghua 冰柠檬茶", "HK speakers commonly pronounce 檸 as ling4 (n→l). 凍 means cold/iced in general.", 1),
        ("cmn_bing1ning2meng2cha2", "冰檸檬茶", "冰檸檬茶", "冰柠檬茶", "bing1 ning4 mung4*1 caa4", "bing1 ning2 meng2 cha2", "bīng níngméngchá", "iced lemon tea", "Drink", "Pan-Chinese", "Neutral", "冰檸檬茶", "冰柠檬茶", "Putonghua 冰柠檬茶 ↔ HK Canto 凍檸茶", "Standard Mainland & Taiwan café phrasing. 檬 commonly shifts to mung1 in HK.", 1),
        ("yue_siu2bing1", "少冰", "少冰", "少冰", "siu2 bing1", "shao3 bing1", "shǎobīng", "less ice", "Café phrase", "Pan-Chinese", "Neutral", "少冰", "少冰", "Shared across HK, CN & TW", "Order modifier used in tea houses & bubble tea shops.", 1),
        ("yue_zau2tim4", "走甜", "無糖", "无糖", "zau2 tim4", "wu2 tang2", "wútáng", "no sugar; unsweetened", "Café phrase", "HK", "Colloquial", "無糖", "无糖", "Canto 走甜 ↔ Putonghua 无糖 / 去糖", "走 = hold/leave out in HK food orders.", 1),
        ("yue_jit6ling4caa4", "熱檸茶", "熱檸茶", "热柠茶", "jit6 ning4 caa4", "re4 ning2 cha2", "rè níngchá", "hot lemon tea", "Drink", "HK", "Colloquial", "熱檸檬茶", "热柠檬茶", "Canto 熱 (jit6 checked -t) ↔ Putonghua 热 (rè)", "熱 ends in a crisp unreleased -t stop.", 1),
        ("yue_naai5caa4", "奶茶", "奶茶", "奶茶", "naai5 caa4", "nai3 cha2", "nǎichá", "milk tea", "Drink", "Pan-Chinese", "Neutral", "奶茶", "奶茶", "Cognate in HK, TW & CN", "HK-style silk-stocking milk tea is 絲襪奶茶.", 1),
        ("yue_cyun1caa4", "茶餐廳", "茶餐廳", "茶餐厅", "caa4 caan1 teng1", "cha2 can1 ting1", "chácāntīng", "cha chaan teng (Hong Kong diner / tea house)", "Place", "HK", "Neutral", "茶餐廳", "茶餐厅", "Shared term; iconic HK café culture", "廳 has colloquial tone teng1 in HK.", 1),
        ("yue_keoi5", "佢", "他", "他", "keoi5", "ta1", "tā", "he; she; it (third-person singular)", "Pronoun", "HK", "Colloquial", "他 / 她 / 它", "他 / 她 / 它", "Canto 佢 (gender-neutral) ↔ Putonghua 他/她/它", "Kept Traditional in HK Cantonese — never simplify 佢 to *他 in Canto track!", 1),
        ("yue_sik6gan2je5", "佢食緊嘢", "他在吃東西", "他在吃东西", "keoi5 sik6 gan2 je5", "ta1 zai4 chi1 dong1 xi5", "tā zài chī dōngxi", "he / she is eating", "Sentence", "HK", "Colloquial", "他在吃東西", "他在吃东西", "他→佢 · 在 V → V 緊 · 东西→嘢", "Classic 3-way grammar + vocab bridge sentence.", 1),
        ("yue_sik6", "食", "吃", "吃", "sik6", "chi1", "chī", "to eat", "Verb", "HK", "Colloquial", "吃", "吃", "Canto 食 (checked -k) ↔ Putonghua 吃", "Low checked tone (-k); cuts off crisply.", 1),
        ("yue_je5", "嘢", "東西", "东西", "je5", "dong1 xi5", "dōngxi", "thing; stuff", "Noun", "HK", "Colloquial", "東西", "东西", "Canto 嘢 ↔ Putonghua 东西", "Literally ubiquitous in HK speech (食嘢 eat, 好嘢 nice!).", 1),
        ("yue_bei2bun2syu1nei5", "畀本書你", "給你一本書", "给你一本书", "bei2 bun2 syu1 nei5", "gei3 ni3 yi1 ben3 shu1", "géi nǐ yì běn shū", "give you a book", "Sentence", "HK", "Colloquial", "給你一本書", "给你一本书", "Double-object flip: object first in HK Canto", "Sandhi in Putonghua: gěi→géi, yī→yì.", 1),
        ("yue_hai6m4hai6", "係唔係", "是不是", "是不是", "hai6 m4 hai6", "shi4 bu2 shi4", "shì bú shì", "is it / isn't it; right?", "Verb phrase", "HK", "Colloquial", "是不是", "是不是", "Canto 係唔係 ↔ Putonghua 是不是", "A-not-A question pattern. 係 = literary 是.", 1),
        ("yue_m4hou2ji3si1", "唔好意思", "不好意思", "不好意思", "m4 hou2 ji3 si1", "bu4 hao3 yi4 si5", "bù hǎoyìsi", "excuse me; sorry about that", "Social phrase", "HK", "Colloquial", "不好意思", "不好意思", "Canto 唔好意思 ↔ Putonghua 不好意思", "Natural apology for small mistakes or getting attention.", 1),
        ("yue_zeng3", "正", "讚", "赞", "zeng3", "tai4 hao3 le5", "tài hǎo le", "awesome; great; delicious (HK colloquial)", "Adjective", "HK", "Colloquial", "太好了 / 讚", "太好了 / 真棒", "Canto 正 (zeng3) = awesome! (zing3 = correct)", "Reading split! 白讀 zeng3 = awesome; 文讀 zing3 = correct/right.", 1),
        ("yue_jat1zan6gin3", "一陣見", "待會兒見", "一会儿见", "jat1 zan6 gin3", "yi1 hui4 er2 jian4", "yíhuìr jiàn", "see you in a bit", "Phrase", "HK", "Colloquial", "一會兒見", "一会儿见", "Canto 一陣見 ↔ Putonghua 一会儿见 (TW: 待會見)", "Everyday HK sign-off among friends.", 1),
        ("yue_aa_zai3", "AA制", "AA制", "AA制", "ei1 ei1 zai3", "AA zhi4", "AA zhì", "splitting the bill evenly (going Dutch)", "Phrase", "Pan-Chinese", "Colloquial", "AA制", "AA制", "Shared across HK, CN & TW", "Very common in casual dining.", 1),
        ("yue_faan1uk1kei2", "返屋企", "回家", "回家", "faan1 uk1 kei5*2", "hui2 jia1", "huí jiā", "go home", "Verb phrase", "HK", "Colloquial", "回家", "回家", "Canto 返屋企 ↔ Putonghua 回家", "屋 (uk1) is a short high checked tone (-k). 企 shifts kei5→kei2.", 1),
        ("cmn_lu4shang4xiao3xin1", "路上小心", "路上小心", "路上小心", "lou6 soeng6 siu2 sam1", "lu4 shang5 xiao3 xin1", "lùshang xiǎoxīn", "take care on the way home", "Phrase", "Pan-Chinese", "Neutral", "路上小心", "路上小心", "Shared across CN, TW & HK", "Warm parting phrase after a night out.", 1),
        ("yue_haang4gaai1", "行街", "逛街", "逛街", "haang4 gaai1", "guang4 jie1", "guàngjiē", "hang out / stroll around shops", "Verb phrase", "HK", "Colloquial", "逛街", "逛街", "Canto 行 = walk/stroll (false friend vs 走 = leave!)", "False friend! 行 (haang4) means 'walk'; 走 (zau2) means 'leave / hold'.", 1),
        ("yue_hai2", "喺", "在", "在", "hai2", "zai4", "zài", "at; in; located at", "Preposition", "HK", "Colloquial", "在", "在", "Canto 喺 (hai2) ↔ Putonghua 在 (zài)", "One of the highest-frequency HK Cantonese words.", 1),
        ("yue_mou5", "冇", "沒有", "没有", "mou5", "mei2 you3", "méiyǒu", "don't have; there isn't", "Verb", "HK", "Colloquial", "沒有", "没有", "Canto 冇 (mou5) ↔ Putonghua 没有 (méiyǒu)", "Notice the glyph 冇 is 有 with the inner strokes removed!", 1),
        ("yue_ge3", "嘅", "的", "的", "ge3", "de5", "de", "possessive / modifier particle ('s)", "Particle", "HK", "Colloquial", "的", "的", "Canto 嘅 (ge3) ↔ Putonghua 的 (de)", "Replaces 的 in colloquial HK Cantonese.", 1),
        ("yue_zo2", "咗", "了", "了", "zo2", "le5", "le", "completed action aspect marker", "Particle", "HK", "Colloquial", "了", "了", "Canto 咗 (zo2) ↔ Putonghua 了 (le)", "食咗飯 = ate dinner / eaten.", 1),
        ("yue_gam3", "咁", "這麼", "这么", "gam3", "zhe4 me5", "zhème", "so; this (degree adverb)", "Adverb", "HK", "Colloquial", "這麼 / 那麼", "这么 / 那么", "Canto 咁 ↔ Putonghua 这么 / 那么", "咁好食 = so delicious!", 1),
        ("yue_tai2", "睇", "看", "看", "tai2", "kan4", "kàn", "to look; watch; read", "Verb", "HK", "Colloquial", "看", "看", "Canto 睇 (tai2) ↔ Putonghua 看 (kàn)", "睇戲 = watch a movie.", 1),
        ("yue_wan2", "搵", "找", "找", "wan2", "zhao3", "zhǎo", "to look for; find", "Verb", "HK", "Colloquial", "找", "找", "Canto 搵 (wan2) ↔ Putonghua 找 (zhǎo)", "搵你 = looking for you.", 1),
        ("yue_lai4", "嚟", "來", "来", "lai4", "lai2", "lái", "to come", "Verb", "HK", "Colloquial", "來", "来", "Canto 嚟 (lai4) ↔ Putonghua 来 (lái)", "過嚟 = come over here.", 1),
        ("yue_aam1", "啱", "對 / 剛好", "对 / 刚好", "aam1", "dui4", "duì", "right; correct; just fit", "Adjective", "HK", "Colloquial", "對 / 剛好", "对 / 刚好", "Canto 啱 (aam1) ↔ Putonghua 对 / 刚好", "Notice the bilabial -m coda!", 1),
        ("yue_fan3", "瞓", "睡", "睡", "fan3", "shui4", "shuì", "to sleep", "Verb", "HK", "Colloquial", "睡", "睡", "Canto 瞓覺 ↔ Putonghua 睡觉", "瞓醒 = wake up.", 1),
        ("yue_di1", "啲", "點 / 些", "点 / 些", "di1", "dian3", "diǎn", "a bit; some; pluralizer", "Quantifier", "HK", "Colloquial", "點 / 些", "点 / 些", "Canto 啲 (di1) ↔ Putonghua 点 / 些", "Mandarin character reading is dī. 平啲 = a bit cheaper.", 1),
        ("yue_baat3", "八", "八", "八", "baat3", "ba1", "bā", "eight", "Number", "Pan-Chinese", "Neutral", "", "", "Canto checked -t (baat3) vs open 霸 (baa3)", "Lucky number in HK & China — sounds like 發 (faat3, prosper).", 1),
        ("yue_si6", "事", "事", "事", "si6", "shi4", "shì", "matter; affair; thing", "Noun", "Pan-Chinese", "Neutral", "", "", "Open vowel si6 vs checked 食 (sik6)", "Minimal pair with 食 (sik6) in L0 Sound Lab.", 1),
        ("yue_hou2", "好", "好", "好", "hou2", "hao3", "hǎo", "good; well; okay", "Adjective", "Pan-Chinese", "Neutral", "", "", "Cognate", "T3+T3 sandhi in 你好: nǐ hǎo → ní hǎo.", 1),
        ("yue_nei5hou2", "你好", "你好", "你好", "nei5 hou2", "ni3 hao3", "nǐ hǎo", "hello; hi", "Greeting", "Pan-Chinese", "Neutral", "", "", "Shared greeting; HK speakers often say lei5 hou2", "Putonghua surface sandhi: ní hǎo (2+3).", 1),
        ("yue_zou2san4", "早晨", "早安", "早上好", "zou2 san4", "zao3 shang5 hao3", "zǎoshang hǎo", "good morning", "Greeting", "HK", "Neutral", "早安", "早上好", "Canto 早晨 ↔ CN 早上好 / TW 早安", "Classic HK morning greeting to neighbors & staff.", 1),
        ("cmn_bu4shi4", "不是", "不是", "不是", "m4 hai6", "bu4 shi4", "bú shì", "is not; no", "Verb phrase", "Pan-Chinese", "Neutral", "唔係", "不是", "Canto 唔係 ↔ Putonghua 不是", "不 sandhi: bù flips to rising bú before 4th-tone 是.", 1),
        ("cmn_bu4jian4bu4san4", "不見不散", "不見不散", "不见不散", "bat1 gin3 bat1 saan3", "bu4 jian4 bu4 san4", "bú jiàn bú sàn", "be there or be square (lit. won't leave until we meet)", "Idiom", "Pan-Chinese", "Neutral", "", "", "Shared idiom; double 不 sandhi in Putonghua", "Both 不 shift to bú before 4th-tone 见 & 散.", 1),
        ("cmn_mei2wen4ti2", "沒問題", "沒問題", "没问题", "mou5 man6 tai4", "mei2 wen4 ti2", "méi wèntí", "no problem", "Phrase", "Pan-Chinese", "Neutral", "冇問題", "没问题", "Canto 冇問題 ↔ Putonghua 没问题", "Universal reassuring reply.", 1),
        ("cmn_ma5", "嗎", "嗎", "吗", "maa3", "ma5", "ma", "yes/no question particle", "Particle", "Pan-Chinese", "Neutral", "嗎", "吗", "Putonghua 吗 ↔ HK Canto A-not-A / 呀", "Do not confuse with Cantonese 呀 (aa3) / Mandarin 啊 (a).", 1),
        ("cmn_xie4xie5", "謝謝", "謝謝", "谢谢", "do1 ze6", "xie4 xie5", "xièxie", "thank you", "Social phrase", "Pan-Chinese", "Neutral", "謝謝", "谢谢", "Putonghua 谢谢 covers both Canto 唔該 (service) & 多謝 (gifts)", "In HK Cantonese, split everyday service (唔該) vs gifts/treats (多謝).", 1),
        ("yue_wu4", "湖", "湖", "湖", "wu4", "hu2", "hú", "lake", "Noun", "Pan-Chinese", "Neutral", "", "", "Phono-semantic family: 湖/糊/蝴/葫 (hú ↔ wu4)", "Water radical 氵 + phonetic 胡. Note 糊 paste: hú/hù · wu4/wu2 (芝麻糊 wu4*2).", 1),
        ("yue_wo3", "喎", "喔 / 呢", "哇 / 呢", "wo3", "ne5", "ne", "sentence particle marking gentle surprise or reminder", "Particle", "HK", "Colloquial", "呢 / 哇", "呢 / 哇", "Unique HK Cantonese attitude particle", "真係平啲喎 = Really is cheaper, huh!", 1),
        ("yue_laa1", "啦", "啦", "啦", "laa1", "la5", "la", "breezy suggestion or softening particle", "Particle", "HK", "Colloquial", "吧 / 啦", "吧 / 啦", "High tone laa1 feels warm & relaxed", "得啦 = Sure, no problem!", 1),
        ("yue_laa3", "喇", "了", "了", "laa3", "le5", "le", "particle marking change of state or 'enough/done'", "Particle", "HK", "Colloquial", "了", "了", "Canto 喇 (laa3) ↔ Putonghua 了 (le)", "夠喇 = That's enough / good now!", 1),
        ("yue_me1", "咩", "嗎", "吗", "me1", "ma5", "ma", "surprised rhetorical question particle ('really?!')", "Particle", "HK", "Colloquial", "真的嗎", "真的吗", "Canto 咩 (me1) adds disbelief / surprise", "係咩 = Really?!", 1),
        ("yue_dai6fan6", "大份", "大份", "大份", "daai6 fan6", "da4 fen4", "dàfèn", "large portion", "Noun phrase", "Pan-Chinese", "Neutral", "", "", "Pair with HK 細份 (sai3 fan6) ↔ CN 小份 (xiǎofèn)", "Common at food stalls & restaurants.", 1),
        ("yue_sai3fan6", "細份", "小份", "小份", "sai3 fan6", "xiao3 fen4", "xiǎofèn", "small portion", "Noun phrase", "HK", "Colloquial", "小份", "小份", "Canto 細份 ↔ Putonghua 小份", "False friend: 細 = small in HK Cantonese.", 1),
        ("yue_gei2do1cin2", "幾多錢", "多少錢", "多少钱", "gei2 do1 cin4*2", "duo1 shao3 qian2", "duōshao qián", "how much money? (asking price)", "Question", "HK", "Colloquial", "多少錢", "多少钱", "Canto 幾多 ↔ Putonghua 多少", "錢 shifts citation cin4 → spoken rising cin2.", 1),
        ("yue_ceng2", "請", "請", "请", "ceng2", "qing3", "qǐng", "to treat (pay for someone); please; invite", "Verb", "Pan-Chinese", "Neutral", "", "", "白讀 ceng2 (treat / everyday please) vs 文讀 cing2 (formal compounds)", "Use cing2 in formal compounds like 請問 (cing2 man6), 請假 (cing2 gaa3), 申請 (san1 cing2).", 1),
        ("yue_nggoi4_bing1", "唔該要杯凍檸茶", "麻煩要一杯冰檸檬茶", "麻烦要一杯冰柠檬茶", "m4 goi1 jiu3 bui1 dung3 ning4 caa4", "ma2 fan5 yao4 yi1 bei1 bing1 ning2 meng2 cha2", "máfan yào yì bēi bīng níngméngchá", "excuse me, I'd like an iced lemon tea", "Sentence", "HK", "Colloquial", "麻煩要一杯冰檸檬茶", "麻烦要一杯冰柠檬茶", "Full Line 1 starter order sentence", "Combines 唔該 + 杯 + 凍檸茶.", 1),
        ("cmn_xiao3fei4", "小費", "小費", "小费", "siu2 fai3", "xiao3 fei4", "xiǎofèi", "tip; gratuity", "Noun", "Pan-Chinese", "Neutral", "", "", "Shared term across HK, TW & CN", "Most casual HK/CN diners include 10% service charge (加一) or no tip.", 0),
        ("yue_gaa1jat1", "加一", "一成服務費", "一成服务费", "gaa1 jat1", "yi1 cheng2 fu2 wu4 fei4", "yì chéng fúwùfèi", "10% service charge", "Café phrase", "HK", "Colloquial", "一成服務費", "一成服务费", "HK menu note: 另加一 = plus 10% service charge", "Common on Hong Kong restaurant menus.", 0),
        ("yue_jat1dip2", "一碟", "一盤", "一盘", "jat1 dip6*2", "yi1 pan2", "yì pán", "one plate / dish", "Phrase", "HK", "Colloquial", "一盤", "一盘", "Canto 一碟 (dip2 changed tone) ↔ Putonghua 一盘", "一 (jat1) is high checked (-t).", 1),
    ]
    return [
        DictEntry(
            entry_uid=r[0],
            trad_hk=r[1],
            trad_tw=r[2],
            simp_cn=r[3],
            jyutping=r[4],
            pinyin_num=r[5],
            pinyin_mark=r[6],
            english=r[7],
            pos=r[8],
            region_tag=r[9],
            register_tag=r[10],
            mandarin_equiv_hk=r[11],
            mandarin_equiv_sc=r[12],
            bridge_shift=r[13],
            editorial_note=r[14],
            source="jadepass-sample",
            license="CC BY-SA 4.0 / CC BY-SA 3.0",
            is_common=r[15],
        )
        for r in rows
    ]


def apply_overrides(entries: List[DictEntry], overrides_path: Optional[Path]) -> List[DictEntry]:
    if not overrides_path or not overrides_path.exists():
        return entries
    data = json.loads(overrides_path.read_text(encoding="utf-8"))
    by_uid: Dict[str, DictEntry] = {e.entry_uid: e for e in entries}
    for raw in data.get("overrides", []):
        uid = raw["entry_uid"]
        existing = by_uid.get(uid)
        pinyin_num = raw.get("pinyin_num", existing.pinyin_num if existing else "")
        pinyin_mark = raw.get("pinyin_mark") or pinyin_num_to_mark(pinyin_num)
        by_uid[uid] = DictEntry(
            entry_uid=uid,
            trad_hk=raw.get("trad_hk", existing.trad_hk if existing else ""),
            trad_tw=raw.get("trad_tw", raw.get("trad_hk", existing.trad_tw if existing else "")),
            simp_cn=raw.get("simp_cn", existing.simp_cn if existing else ""),
            jyutping=raw.get("jyutping", existing.jyutping if existing else ""),
            pinyin_num=pinyin_num,
            pinyin_mark=pinyin_mark,
            english=raw.get("english", existing.english if existing else ""),
            pos=raw.get("pos", existing.pos if existing else ""),
            region_tag=raw.get("region_tag", existing.region_tag if existing else "Pan-Chinese"),
            register_tag=raw.get("register_tag", existing.register_tag if existing else "Neutral"),
            mandarin_equiv_hk=raw.get("mandarin_equiv_hk", existing.mandarin_equiv_hk if existing else ""),
            mandarin_equiv_sc=raw.get("mandarin_equiv_sc", existing.mandarin_equiv_sc if existing else ""),
            bridge_shift=raw.get("bridge_shift", existing.bridge_shift if existing else ""),
            editorial_note=raw.get("editorial_note", existing.editorial_note if existing else ""),
            source="editorial-override",
            license="CC BY 4.0",
            is_common=int(raw.get("is_common", existing.is_common if existing else 1)),
        )
    return sorted(by_uid.values(), key=lambda e: (-e.is_common, e.entry_uid))


def validate_entries(entries: Iterable[DictEntry]) -> None:
    seen_uids = set()
    for e in entries:
        if not e.entry_uid:
            raise ValueError("CI gate failed: empty entry_uid found")
        if e.entry_uid in seen_uids:
            raise ValueError(f"CI gate failed: duplicate entry_uid '{e.entry_uid}'")
        seen_uids.add(e.entry_uid)
        if not e.trad_hk or not e.simp_cn:
            raise ValueError(f"CI gate failed: missing Hanzi on '{e.entry_uid}'")
        if not e.english:
            raise ValueError(f"CI gate failed: missing English gloss on '{e.entry_uid}'")
        blob = f"{e.source} {e.license} {e.editorial_note} {e.english} {e.bridge_shift} {e.mandarin_equiv_hk} {e.mandarin_equiv_sc}".lower()
        if "words.hk" in blob or "wordshk" in blob:
            raise ValueError(
                f"CI gate failed: words.hk reference detected in '{e.entry_uid}' (Non-Commercial license excluded!)"
            )
        if e.jyutping:
            for raw_syl in e.jyutping.split():
                syl = raw_syl.strip(JYUTPING_PUNCT_STRIP)
                if not syl:
                    continue
                if INVALID_JYUTPING_TONE_RE.search(syl):
                    raise ValueError(
                        f"CI gate failed: invalid Jyutping syllable '{raw_syl}' in '{e.entry_uid}'"
                    )


def build_sqlite_db(entries: List[DictEntry], out_path: Path, built_utc: str, source_summary: str) -> str:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    if out_path.exists():
        out_path.unlink()

    conn = sqlite3.connect(str(out_path))
    try:
        conn.execute("PRAGMA page_size = 4096;")
        conn.execute("PRAGMA journal_mode = DELETE;")
        conn.execute(
            """
            CREATE TABLE meta (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            );
            """
        )
        conn.execute(
            """
            CREATE TABLE entries (
                entry_uid TEXT PRIMARY KEY,
                trad_hk TEXT NOT NULL,
                trad_tw TEXT NOT NULL,
                simp_cn TEXT NOT NULL,
                jyutping TEXT NOT NULL,
                jyutping_plain TEXT NOT NULL,
                pinyin_num TEXT NOT NULL,
                pinyin_mark TEXT NOT NULL,
                pinyin_plain TEXT NOT NULL,
                english TEXT NOT NULL,
                pos TEXT NOT NULL,
                region_tag TEXT NOT NULL,
                register_tag TEXT NOT NULL,
                mandarin_equiv_hk TEXT NOT NULL,
                mandarin_equiv_sc TEXT NOT NULL,
                bridge_shift TEXT NOT NULL,
                editorial_note TEXT NOT NULL,
                source TEXT NOT NULL,
                license TEXT NOT NULL,
                is_common INTEGER NOT NULL DEFAULT 0
            );
            """
        )
        conn.execute("CREATE INDEX idx_entries_trad_hk ON entries(trad_hk);")
        conn.execute("CREATE INDEX idx_entries_simp_cn ON entries(simp_cn);")
        conn.execute("CREATE INDEX idx_entries_jyut_plain ON entries(jyutping_plain);")
        conn.execute("CREATE INDEX idx_entries_pin_plain ON entries(pinyin_plain);")

        # Pre-tokenized Hanzi unigram + bigram FTS5 index (instant 1-char & 2-char lookup!)
        conn.execute(
            """
            CREATE VIRTUAL TABLE entries_fts USING fts5(
                entry_uid UNINDEXED,
                hanzi_tokens,
                jyutping_plain,
                pinyin_plain,
                english,
                tokenize='unicode61 remove_diacritics 2'
            );
            """
        )

        entry_rows = []
        fts_rows = []
        for e in entries:
            j_plain = normalize_plain_romanization(e.jyutping)
            p_plain = normalize_plain_romanization(e.pinyin_num or e.pinyin_mark)
            hanzi_tokens = tokenize_hanzi_for_fts(
                f"{e.trad_hk} {e.trad_tw} {e.simp_cn} {e.mandarin_equiv_hk} {e.mandarin_equiv_sc}"
            )
            entry_rows.append(
                (
                    e.entry_uid, e.trad_hk, e.trad_tw, e.simp_cn,
                    e.jyutping, j_plain, e.pinyin_num, e.pinyin_mark, p_plain,
                    e.english, e.pos, e.region_tag, e.register_tag,
                    e.mandarin_equiv_hk, e.mandarin_equiv_sc, e.bridge_shift,
                    e.editorial_note, e.source, e.license, e.is_common,
                )
            )
            fts_rows.append((e.entry_uid, hanzi_tokens, j_plain, p_plain, e.english))

        conn.executemany(
            """
            INSERT INTO entries (
                entry_uid, trad_hk, trad_tw, simp_cn,
                jyutping, jyutping_plain, pinyin_num, pinyin_mark, pinyin_plain,
                english, pos, region_tag, register_tag,
                mandarin_equiv_hk, mandarin_equiv_sc, bridge_shift,
                editorial_note, source, license, is_common
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
            """,
            entry_rows,
        )
        conn.executemany(
            """
            INSERT INTO entries_fts (entry_uid, hanzi_tokens, jyutping_plain, pinyin_plain, english)
            VALUES (?, ?, ?, ?, ?);
            """,
            fts_rows,
        )
        meta_rows = [
            ("schema_version", str(SCHEMA_VERSION)),
            ("built_utc", built_utc),
            ("row_count", str(len(entries))),
            ("sources", source_summary),
            ("licenses", "CC-CEDICT (CC BY-SA 4.0); CC-Canto (CC BY-SA 3.0); Editorial overrides (CC BY 4.0); NO words.hk"),
        ]
        conn.executemany("INSERT INTO meta (key, value) VALUES (?, ?);", meta_rows)
        conn.commit()
        conn.execute("VACUUM;")
    finally:
        conn.close()

    return sha256_file(out_path)


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Build isolated FTS5 dictionary.db for JadePass.")
    parser.add_argument("--sample", action="store_true", help="Use built-in curated starter dictionary.")
    parser.add_argument("--cedict", type=Path, help="Path to CC-CEDICT cedict_ts.u8")
    parser.add_argument("--cccanto", type=Path, help="Path to CC-Canto cccanto-webdist.txt")
    parser.add_argument("--cedict-canto", type=Path, help="Optional CC-Canto readings overlay for CC-CEDICT")
    parser.add_argument(
        "--overrides",
        type=Path,
        default=Path(__file__).resolve().parent / "overrides.json",
        help="Path to editorial overrides JSON",
    )
    parser.add_argument("--out", type=Path, required=True, help="Output SQLite dictionary.db path")
    parser.add_argument("--manifest", type=Path, required=True, help="Output manifest.json path")
    args = parser.parse_args(argv)

    entries: List[DictEntry] = []
    sources: List[str] = []

    if args.sample:
        entries.extend(built_in_sample_entries())
        sources.append("jadepass-sample")

    if args.cedict:
        cedict_entries = parse_cedict_file(args.cedict, "cc-cedict", "CC BY-SA 4.0")
        if args.cedict_canto and args.cedict_canto.exists():
            canto_map = load_canto_readings_map(args.cedict_canto)
            cedict_entries = [
                DictEntry(**{**asdict(e), "jyutping": canto_map.get((e.trad_hk, e.simp_cn), e.jyutping)})
                for e in cedict_entries
            ]
        entries.extend(cedict_entries)
        sources.append(f"cc-cedict:{args.cedict.name}")

    if args.cccanto:
        entries.extend(parse_cedict_file(args.cccanto, "cc-canto", "CC BY-SA 3.0"))
        sources.append(f"cc-canto:{args.cccanto.name}")

    if not entries:
        print("Error: pass --sample or at least one of --cedict / --cccanto", file=sys.stderr)
        return 2

    entries = apply_overrides(entries, args.overrides)
    validate_entries(entries)

    built_utc = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    source_summary = ", ".join(sources) + (" + overrides.json" if args.overrides and args.overrides.exists() else "")
    db_sha = build_sqlite_db(entries, args.out, built_utc, source_summary)

    manifest = {
        "schema_version": SCHEMA_VERSION,
        "built_utc": built_utc,
        "db_file": args.out.name,
        "db_sha256": db_sha,
        "db_bytes": args.out.stat().st_size,
        "row_count": len(entries),
        "sources": sources,
        "licenses": {
            "cc-cedict": "CC BY-SA 4.0",
            "cc-canto": "CC BY-SA 3.0",
            "overrides": "CC BY 4.0",
            "excluded": "words.hk (Non-Commercial Open Data License — strictly forbidden)",
        },
    }
    args.manifest.parent.mkdir(parents=True, exist_ok=True)
    args.manifest.write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Built {args.out} ({len(entries)} entries, {args.out.stat().st_size} bytes, sha256={db_sha[:12]}...)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
