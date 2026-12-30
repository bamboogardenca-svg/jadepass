import json
import sqlite3
import tempfile
import unittest
from pathlib import Path

from build_dict import (
    DictEntry,
    apply_overrides,
    build_sqlite_db,
    built_in_sample_entries,
    normalize_plain_romanization,
    parse_cedict_file,
    pinyin_num_to_mark,
    tokenize_hanzi_for_fts,
    validate_entries,
)


class BuildDictTests(unittest.TestCase):
    def test_pinyin_num_to_mark_handles_umlaut_and_rules(self):
        self.assertEqual(pinyin_num_to_mark("ni3 hao3"), "nǐ hǎo")
        self.assertEqual(pinyin_num_to_mark("lv4"), "lǜ")
        self.assertEqual(pinyin_num_to_mark("nu:3"), "nǚ")
        self.assertEqual(pinyin_num_to_mark("dou1"), "dōu")
        self.assertEqual(pinyin_num_to_mark("ma5"), "ma")

    def test_normalize_plain_romanization_strips_tones_and_v(self):
        self.assertEqual(normalize_plain_romanization("siu1 maai6*2"), "siu maai")
        self.assertEqual(normalize_plain_romanization("lǜ"), "lu")
        self.assertEqual(normalize_plain_romanization("nv3"), "nu")

    def test_tokenize_hanzi_unigrams_and_bigrams(self):
        tokens = tokenize_hanzi_for_fts("凍檸茶").split()
        self.assertIn("凍", tokens)
        self.assertIn("檸", tokens)
        self.assertIn("茶", tokens)
        self.assertIn("凍檸", tokens)
        self.assertIn("檸茶", tokens)

    def test_validate_entries_blocks_wordshk_and_bad_jyutping(self):
        bad_license = DictEntry(
            entry_uid="bad_1", trad_hk="茶", trad_tw="茶", simp_cn="茶",
            jyutping="caa4", pinyin_num="cha2", pinyin_mark="chá", english="tea",
            source="words.hk",
        )
        with self.assertRaisesRegex(ValueError, "words.hk"):
            validate_entries([bad_license])

        bad_tone = DictEntry(
            entry_uid="bad_2", trad_hk="茶", trad_tw="茶", simp_cn="茶",
            jyutping="caa9", pinyin_num="cha2", pinyin_mark="chá", english="tea",
        )
        with self.assertRaisesRegex(ValueError, "invalid Jyutping"):
            validate_entries([bad_tone])

    def test_parse_cedict_and_cccanto_lines(self):
        with tempfile.TemporaryDirectory() as tmp:
            p = Path(tmp) / "sample.txt"
            p.write_text(
                "# comment\n"
                "凍檸茶 冻柠茶 [dong4 ning2 cha2] {dung3 ning4 caa4} /iced lemon tea/HK cafe classic/\n"
                "便宜 便宜 [pian2 yi5] /cheap/inexpensive/\n",
                encoding="utf-8",
            )
            parsed = parse_cedict_file(p, "cc-canto", "CC BY-SA 3.0")
            self.assertEqual(len(parsed), 2)
            self.assertEqual(parsed[0].jyutping, "dung3 ning4 caa4")
            self.assertEqual(parsed[0].pinyin_mark, "dòng níng chá")
            self.assertEqual(parsed[1].pinyin_mark, "pián yi")

    def test_build_sqlite_db_supports_fts5_hanzi_romanization_and_english(self):
        overrides_path = Path(__file__).resolve().parent / "overrides.json"
        entries = apply_overrides(built_in_sample_entries(), overrides_path)
        validate_entries(entries)

        with tempfile.TemporaryDirectory() as tmp:
            db_path = Path(tmp) / "dictionary.db"
            sha = build_sqlite_db(entries, db_path, "2026-12-30T00:00:00Z", "test")
            self.assertEqual(len(sha), 64)

            conn = sqlite3.connect(str(db_path))
            try:
                # Single-char Hanzi lookup
                r1 = conn.execute(
                    "SELECT e.trad_hk FROM entries_fts f JOIN entries e USING(entry_uid) "
                    "WHERE entries_fts MATCH ?",
                    ("檸*",),
                ).fetchall()
                self.assertTrue(any("凍檸茶" in row[0] for row in r1))

                # Toneless Jyutping lookup
                r2 = conn.execute(
                    "SELECT e.entry_uid FROM entries_fts f JOIN entries e USING(entry_uid) "
                    "WHERE entries_fts MATCH ?",
                    ("zau bing",),
                ).fetchall()
                self.assertIn(("yue_zau2bing1",), r2)

                # Editorial override check (changed tone 6*2 preserved)
                row = conn.execute(
                    "SELECT jyutping FROM entries WHERE entry_uid = 'yue_siu1maai2'"
                ).fetchone()
                self.assertEqual(row[0], "siu1 maai6*2")

                # English lookup
                r3 = conn.execute(
                    "SELECT e.entry_uid FROM entries_fts f JOIN entries e USING(entry_uid) "
                    "WHERE entries_fts MATCH ?",
                    ("dumplings*",),
                ).fetchall()
                self.assertIn(("yue_siu1maai2",), r3)
            finally:
                conn.close()


if __name__ == "__main__":
    unittest.main()
