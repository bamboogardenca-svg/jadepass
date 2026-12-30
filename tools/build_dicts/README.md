# JadePass (`玉通`) Offline Dictionary Pipeline

Reproducible builder for the isolated, read-only `dictionary.db` (SQLite FTS5) bundled with JadePass.

## Licensing & Database Isolation Rules
- `dictionary.db` is strictly separate from `user_data.db` (Room read-write) and `curriculum.db`. **Never use SQLite `ATTACH`.**
- Allowed upstream sources:
  - **CC-CEDICT** (CC BY-SA 4.0) — Mandarin dictionary
  - **CC-Canto** (CC BY-SA 3.0) — Cantonese dictionary & Jyutping readings overlay
  - **Editorial Overrides** (`overrides.json`, CC BY 4.0) — Reading splits, changed tones (`變調`), false friends
- **Strictly excluded:** `words.hk` (Non-Commercial Open Data License). The CI gate fails immediately if any `words.hk` reference appears.

## Quick Build (Starter Sample — Zero Network)
```bash
python3 tools/build_dicts/build_dict.py --sample \
  --out app/src/main/assets/databases/dictionary.db \
  --manifest app/src/main/assets/databases/dictionary_manifest.json
```

## Full 120k+ Upstream Build
Place downloaded upstream files under `tools/build_dicts/raw/` (verify SHA-256 checksums before CI builds):
- `cedict_ts.u8` (MDBG CC-CEDICT)
- `cccanto-webdist.txt` (Pleco / CC-Canto)
- `cccedict-canto-readings-150923.txt` (optional Jyutping overlay)

```bash
python3 tools/build_dicts/build_dict.py \
  --cedict tools/build_dicts/raw/cedict_ts.u8 \
  --cccanto tools/build_dicts/raw/cccanto-webdist.txt \
  --cedict-canto tools/build_dicts/raw/cccedict-canto-readings-150923.txt \
  --out app/src/main/assets/databases/dictionary.db \
  --manifest app/src/main/assets/databases/dictionary_manifest.json
```

## Run Tests
```bash
python3 -m unittest discover -s tools/build_dicts -v
```
