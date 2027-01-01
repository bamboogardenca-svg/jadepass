#!/usr/bin/env bash
set -euo pipefail

# Standard POSIX tools (dirname, etc.) live next to bash in Git Bash/MSYS (/usr/bin); make sure
# they are reachable even when launched with a stripped/windows-only PATH.
_bash_dir="${BASH%/*}"
[[ "$_bash_dir" == "$BASH" ]] && _bash_dir="."
case ":$PATH:" in *":$_bash_dir:"*) ;; *) PATH="$_bash_dir:$PATH" ;; esac
export PATH
unset _bash_dir

cd "$(dirname "${BASH_SOURCE[0]}")/.."

usage() {
    cat <<'EOF'
Usage: tools/preflight_check.sh [--release]

  (no args)   Run dictionary / audio / content gates + unit tests, then report signing status.
              Release tasks are blocked by app/build.gradle.kts unless release signing is valid.
  --release   Validate release signing FIRST (all 4 values non-blank via JADEPASS_* env vars or
              keystore.properties storeFile/storePassword/keyAlias/keyPassword, and storeFile
              exists + is readable); exit non-zero with a clear message if anything is missing.
              Then run the normal preflight checks. Use before `:app:bundleRelease`.
              Prints only non-secret facts (never prints values or passwords).
  --signing-only
              Run ONLY the release signing gate from step 0 and exit (no Python gates, no
              Gradle, no tests). Fast/offline; used by tools/test_preflight_check.sh and useful
              as a standalone "are my signing inputs valid?" check. Exit 0 only if all 4 values
              are present and non-blank and storeFile exists + is readable; non-zero otherwise.
  -h, --help  Show this help.

Precedence matches app/build.gradle.kts: an env var that is SET (even if empty) wins over
keystore.properties; env: JADEPASS_KEYSTORE_PATH, JADEPASS_STORE_PASSWORD, JADEPASS_KEY_ALIAS,
JADEPASS_KEY_PASSWORD.

Test/CI hook: JADEPASS_PREFLIGHT_TEST_ROOT may point the signing validator at an alternate root
directory (in place of the repo root) so tools/test_preflight_check.sh can exercise fake
keystore.properties files without touching the real git-ignored one. It only changes where
keystore.properties / relative storeFile paths are looked up, never the validation rules.
EOF
}

validate_release_signing() {
    echo "=== 0. Release Signing Gate (--release) ==="
    if "$PYTHON" - <<'PY'
import os
import sys
from pathlib import Path

# JADEPASS_PREFLIGHT_TEST_ROOT is a test/CI hook so tools/test_preflight_check.sh can run against
# fake keystore.properties files in a temp dir; normal runs use the repo root (cwd).
ROOT = Path(os.environ.get("JADEPASS_PREFLIGHT_TEST_ROOT") or Path.cwd())
FIELDS = [
    ("storeFile", "JADEPASS_KEYSTORE_PATH"),
    ("storePassword", "JADEPASS_STORE_PASSWORD"),
    ("keyAlias", "JADEPASS_KEY_ALIAS"),
    ("keyPassword", "JADEPASS_KEY_PASSWORD"),
]


def unescape(s: str) -> str:
    """Minimal java.util.Properties escape decoding (no side effects)."""
    out = []
    i = 0
    while i < len(s):
        c = s[i]
        if c == "\\" and i + 1 < len(s):
            n = s[i + 1]
            if n == "u" and i + 6 <= len(s):
                try:
                    out.append(chr(int(s[i + 2:i + 6], 16)))
                    i += 6
                    continue
                except ValueError:
                    pass
            out.append({"t": "\t", "n": "\n", "r": "\r", "f": "\f"}.get(n, n))
            i += 2
            continue
        out.append(c)
        i += 1
    return "".join(out)


def split_kv(line: str):
    i = 0
    while i < len(line):
        c = line[i]
        if c == "\\":
            i += 2
            continue
        if c in "=:":
            return line[:i], line[i + 1:]
        i += 1
    parts = line.split(None, 1)
    if len(parts) == 2:
        return parts[0], parts[1]
    return line, ""


def load_properties(path: Path) -> dict:
    """Parse a .properties file without ever printing its contents."""
    props = {}
    try:
        text = path.read_text(encoding="utf-8", errors="replace")
    except OSError:
        return props
    logical = []
    buf = ""
    for raw in text.splitlines():
        line = (buf + raw.lstrip()) if buf else raw
        buf = ""
        trailing = 0
        j = len(line) - 1
        while j >= 0 and line[j] == "\\":
            trailing += 1
            j -= 1
        if trailing % 2 == 1:
            buf = line[:-1]
            continue
        logical.append(line)
    if buf:
        logical.append(buf)
    for line in logical:
        s = line.strip()
        if not s or s[0] in "#!":
            continue
        key, val = split_kv(s)
        key = unescape(key.strip())
        val = unescape(val.strip())
        if key:
            props[key] = val
    return props


props_path = ROOT / "keystore.properties"
props = load_properties(props_path) if props_path.is_file() else {}

errors = []
facts = []
values = {}
for prop_key, env_key in FIELDS:
    if env_key in os.environ:
        val = os.environ[env_key]
        src = "env:" + env_key
    elif prop_key in props:
        val = props[prop_key]
        src = "keystore.properties:" + prop_key
    else:
        val = ""
        src = "missing"
    values[prop_key] = val
    if not val.strip():
        errors.append(
            f"{prop_key} is missing or blank (env {env_key} or keystore.properties:{prop_key})"
        )
    else:
        facts.append(f"{prop_key}: SET via {src}")

store_file = values["storeFile"].strip()
if store_file:
    p = Path(store_file)
    # app/build.gradle.kts resolves storeFile with file() relative to the app/ project dir;
    # accept an absolute path, an app/-relative path, or a repo-root-relative path.
    candidates = [p] if p.is_absolute() else [ROOT / "app" / p, ROOT / p]
    match = next((c for c in candidates if c.is_file()), None)
    if match is None:
        errors.append("storeFile does not exist at the configured path (value not printed)")
    elif not os.access(match, os.R_OK):
        errors.append("storeFile exists but is not readable")
    else:
        facts.append("storeFile: key file exists and is readable")

if errors:
    print("RELEASE SIGNING: FAIL")
    print("  keystore.properties present:", "yes" if props_path.is_file() else "no")
    for f in facts:
        print("  -", f)
    for e in errors:
        print("  ERROR:", e)
    sys.exit(1)

print("RELEASE SIGNING: OK (all 4 values present, non-blank; storeFile exists and is readable)")
for f in facts:
    print("  -", f)
sys.exit(0)
PY
    then
        echo "OK: release signing gate passed"
    else
        echo "ERROR: Release signing gate failed. Configure all 4 signing values (keystore.properties or JADEPASS_* env vars) and a readable storeFile." >&2
        echo "ERROR: Refusing to run --release preflight. See tools/SIGNING_SETUP.md." >&2
        exit 1
    fi
}

main() {
    local mode="normal"
    local signing_only="false"
    local arg
    for arg in "$@"; do
        case "$arg" in
            --release)
                mode="release"
                ;;
            --signing-only)
                signing_only="true"
                ;;
            -h|--help)
                usage
                exit 0
                ;;
            *)
                echo "ERROR: Unknown argument: $arg" >&2
                usage >&2
                exit 2
                ;;
        esac
    done

    if command -v python3 >/dev/null 2>&1; then
        PYTHON="python3"
    elif command -v python >/dev/null 2>&1; then
        PYTHON="python"
    else
        echo "ERROR: Neither python3 nor python found on PATH" >&2
        exit 1
    fi

    # --signing-only: stop right after the signing gate (fast, offline, no Gradle).
    if [[ "$signing_only" == "true" ]]; then
        echo "Using PYTHON=$PYTHON | MODE=signing-only"
        validate_release_signing
        exit 0
    fi

    if [[ -x "./gradlew" ]]; then
        GRADLE="./gradlew"
    elif command -v gradle >/dev/null 2>&1; then
        GRADLE="gradle"
    else
        echo "ERROR: Neither ./gradlew nor gradle found" >&2
        exit 1
    fi

    echo "Using PYTHON=$PYTHON | GRADLE=$GRADLE | MODE=$mode"

    # Release signing is validated first so a missing/blank keystore fails fast before
    # spending time on tests or gates.
    if [[ "$mode" == "release" ]]; then
        validate_release_signing
    fi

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
        echo "Release signing source present: release tasks are allowed if all 4 values are valid (validate with --release)"
        echo "READY for Play Store bundleRelease (run tools/preflight_check.sh --release to verify the gate)"
    else
        echo "Release signing NOT configured: release tasks will FAIL unless -PallowDebugRelease=true (local smoke build only; see tools/SIGNING_SETUP.md)"
    fi
    if [[ "$mode" == "release" ]]; then
        echo "Release gate (--release): signing validated in step 0."
    fi

    echo "=== 5. Built Artifact Sizes ==="
    ls -lh app/build/outputs/apk/release/app-release.apk app/build/outputs/apk/debug/app-debug.apk 2>/dev/null || true
    if [[ -f "app/build/outputs/bundle/release/app-release.aab" ]]; then
        ls -lh app/build/outputs/bundle/release/app-release.aab
    fi
}

if [[ "${BASH_SOURCE[0]}" == "$0" ]]; then
    main "$@"
fi
