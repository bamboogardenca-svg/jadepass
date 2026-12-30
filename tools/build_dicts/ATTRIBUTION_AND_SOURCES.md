# JadePass (`玉通`) Dictionary Attribution, Sources & CC BY-SA 4.0 Compliance

This file documents the exact upstream datasets, SHA-256 checksums, modifications, and licenses used to build the read-only offline dictionary bundled at `app/src/main/assets/databases/dictionary.db`.

## Built Output
- **File:** `app/src/main/assets/databases/dictionary.db` (strictly isolated from `user_data.db`; zero SQLite `ATTACH`)
- **Schema Version:** `1`
- **Entries / FTS5 Rows:** `151,023` (`126,322` with Jyutping — `83.6%`, `151,023` with Pinyin — `100.0%`)
- **Size:** `86,982,656` bytes (`82.95 MiB` uncompressed)
- **SHA-256:** `ab04aa9236c6d8ad592e2efe76047b8d08d4b2105fbf77ab7dc8d7477f1913b9`
- **Built UTC:** `2026-12-30T14:26:18Z`

## Upstream Sources (Excluded from Git under `tools/build_dicts/raw/`)

| Dataset | Filename | Size | SHA-256 | License |
| :--- | :--- | :--- | :--- | :--- |
| **CC-CEDICT** (MDBG) | `cedict_1_0_ts_utf-8_mdbg.txt` | `9.5M` | `a52cf08dbbb244bd89d227ce03d7d9750dc8a6b26b1e580e9bedfe6eb56640b9` | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) |
| **CC-Canto** | `cccanto-webdist.txt` | `3.3M` | `95392fbfe3c1690dc5b1460ad29ee451d17cad75935c00d5af2d18913f9bd940` | [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/) |
| **CC-CEDICT Canto Readings** | `cccedict-canto-readings-150923.txt` | `5.1M` | `93ecbd7b7d58741bb8205107c736632438bf42dc07042b4090a66ce765432b0b` | [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/) |
| **JadePass Editorial Overrides** | inline in `tools/build_dicts/build_dict.py` | — | — | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) |

Original downloaded archives (also stored locally in git-ignored `tools/build_dicts/raw/`):
- `cedict_1_0_ts_utf-8_mdbg.txt.gz` (`3.9M`, SHA-256 `904fe352d10764ee583ea28d1b08bf142c95fba5c6c227e4cc70cf761ea547c2`)
- `cccanto-170202.zip` (`1.3M`, SHA-256 `0cc9e600a19c02405064d6d227d96563c09da1a0af1c7717508c0f231028af27`)
- `cccedict-canto-readings-150923.zip` (`1.8M`, SHA-256 `f6d99991791f49aaf96d97b2838a3ba9e057e060a5a9e24311cf851f8f71a950`)

## Excluded Datasets (Strict Licensing Gate)
- **`words.hk` (`粵典`)** — Non-Commercial Open Data License. **Strictly excluded.** `tools/preflight_check.sh` fails if any row mentions `words.hk` (`0` leaks verified).
- **`espeak-ng`** — GPLv3. **Strictly excluded.**

## Summary of Modifications (ShareAlike Notice)
Because the combined output adapts CC BY-SA 4.0 / 3.0 data, the resulting `dictionary.db` adaptation is distributed under **CC BY-SA 4.0**. Modifications made by `tools/build_dicts/build_dict.py` include:
1. Merging CC-CEDICT, CC-Canto, and CC-CEDICT Cantonese readings (`CANTO_READINGS_RE`) into a unified SQLite schema (`entries` + `entries_fts`).
2. Generating tone-stripped search columns (`jyutping_plain`, `pinyin_plain`) and unigram/bigram `hanzi_tokens` for FTS5 offline search.
3. Adding `pinyin_mark` diacritics, `region_tag` (`HK` vs `Pan-Chinese`), `register_tag`, and curated JadePass editorial overrides (bridge shifts & learner notes).
4. Validating Jyutping syllables to reject impossible tone digits (`0`, `7`, `8`, `9`).

## Exact Reproduction Command
```bash
python3 tools/build_dicts/build_dict.py \
  --cedict tools/build_dicts/raw/cedict_1_0_ts_utf-8_mdbg.txt \
  --cccanto tools/build_dicts/raw/cccanto-webdist.txt \
  --cedict-canto tools/build_dicts/raw/cccedict-canto-readings-150923.txt \
  --out app/src/main/assets/databases/dictionary.db \
  --manifest app/src/main/assets/databases/dictionary_manifest.json
```

## Before Public Google Play Release
- Publish the build script (`tools/build_dicts/build_dict.py`) and/or a downloadable copy of the adapted `dictionary.db` (or note how users can obtain it) in your public repository or release notes to satisfy CC BY-SA 4.0 ShareAlike transparency.
- Update `SettingsAttributionSheet.kt` with your live public repo / source-download URL once created.
