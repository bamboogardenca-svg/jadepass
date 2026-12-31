#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

if command -v python3 >/dev/null 2>&1; then
    PYTHON="python3"
elif command -v python >/dev/null 2>&1; then
    PYTHON="python"
else
    echo "ERROR: Neither python3 nor python found on PATH" >&2
    exit 1
fi

if [[ -x "./gradlew" ]]; then
    GRADLE="./gradlew"
elif command -v gradle >/dev/null 2>&1; then
    GRADLE="gradle"
else
    echo "ERROR: Neither ./gradlew nor gradle found" >&2
    exit 1
fi

echo "Using PYTHON=$PYTHON | GRADLE=$GRADLE"

echo "=== 1. Python Dictionary Pipeline Tests ==="
"$PYTHON" -m unittest discover -s tools/build_dicts -v

echo "=== 2. dictionary.db Integrity & words.hk Gate ==="
if [[ ! -f "app/src/main/assets/databases/dictionary.db" ]]; then
    echo "ERROR: app/src/main/assets/databases/dictionary.db not found." >&2
    echo "Run: $PYTHON tools/build_dicts/fetch_and_build.py" >&2
    exit 1
fi
"$PYTHON" - <<'PY'
import sqlite3
conn = sqlite3.connect("app/src/main/assets/databases/dictionary.db")
count = conn.execute("SELECT COUNT(*) FROM entries").fetchone()[0]
fts = conn.execute("SELECT COUNT(*) FROM entries_fts").fetchone()[0]
leak = conn.execute(
    "SELECT COUNT(*) FROM entries WHERE lower(source || ' ' || license || ' ' || editorial_note || ' ' || english) LIKE '%words.hk%'"
).fetchone()[0]
conn.close()
assert count > 0 and count == fts, f"Row mismatch: entries={count}, fts={fts}"
assert leak == 0, f"words.hk leakage detected: {leak}"
print(f"OK: dictionary.db has {count} entries ({fts} FTS rows, 0 words.hk leaks)")
PY

echo "=== 3. Audio Pack & Content Factory Checks ==="
"$PYTHON" tools/build_audio/check_audio_pack.py --strict
"$PYTHON" tools/content_factory/lint_content_factory.py
"$PYTHON" tools/content_factory/verify_kotlin_sync.py --strict-assets

echo "=== 4. Unit Tests (JVM + Android App) & Release Signing Check ==="
"$GRADLE" --no-daemon :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest

if [[ -f "keystore.properties" || -n "${JADEPASS_KEYSTORE_PATH:-}" ]]; then
    echo "Release signing configured: READY for Play Store bundleRelease"
else
    echo "Release signing NOT configured: using local debug fallback (see tools/SIGNING_SETUP.md)"
fi

echo "=== 5. Built Artifact Sizes ==="
ls -lh app/build/outputs/apk/release/app-release.apk app/build/outputs/apk/debug/app-debug.apk 2>/dev/null || true
if [[ -f "app/build/outputs/bundle/release/app-release.aab" ]]; then
    ls -lh app/build/outputs/bundle/release/app-release.aab
fi
