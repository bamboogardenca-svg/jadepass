#!/usr/bin/env bash
# Offline, fast self-test for the release signing gate in tools/preflight_check.sh (B2.1).
#
# Asserts:
#   * tools/preflight_check.sh --release FAILS non-zero when signing env vars / keystore.properties
#     are missing or blank, or when storeFile does not exist (fails fast in step 0, before any
#     Gradle/Python gate runs).
#   * tools/preflight_check.sh --signing-only PASSES the signing gate when all 4 values are
#     provided (JADEPASS_* env vars or a temp keystore.properties) plus a temp storeFile; it
#     never runs the full pipeline.
#   * env vars that are SET (even empty) win over keystore.properties, matching app/build.gradle.kts.
#
# Uses ONLY throwaway fake values in a temp directory and points the validator at that temp root
# via JADEPASS_PREFLIGHT_TEST_ROOT, so the real keystore.properties / real keystore are never
# read, written or printed. No network, no Gradle, no emulator, no secrets.
set -euo pipefail

# Standard POSIX tools (dirname, mktemp, mkdir, cat, sed, rm, env) live next to bash in Git
# Bash/MSYS (/usr/bin), which is not always present when launched with a stripped/windows-only
# PATH. Prepend bash's own directory and the usual /usr/bin, /bin if they are missing.
_bash_dir="${BASH%/*}"
[[ "$_bash_dir" == "$BASH" ]] && _bash_dir="."
for _tool_dir in "$_bash_dir" /usr/bin /bin; do
    [[ -d "$_tool_dir" ]] || continue
    case ":$PATH:" in
        *":$_tool_dir:"*) ;;
        *) PATH="$_tool_dir:$PATH" ;;
    esac
done
export PATH
unset _bash_dir _tool_dir

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
PREFLIGHT="$REPO_ROOT/tools/preflight_check.sh"

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

FAKE_STORE="$TMP/fake-upload.jks"
printf 'not-a-real-keystore-test-fixture\n' > "$FAKE_STORE"
# Mixed (C:/...) path so the same fixture resolves from Git Bash, native Windows Python and Linux.
if command -v cygpath >/dev/null 2>&1; then
    FAKE_STORE_MIXED="$(cygpath -m "$FAKE_STORE")"
else
    FAKE_STORE_MIXED="$FAKE_STORE"
fi

EMPTY_ROOT="$TMP/empty-root"
PROPS_ROOT="$TMP/props-root"
BLANK_PROPS_ROOT="$TMP/blank-props-root"
mkdir -p "$EMPTY_ROOT" "$PROPS_ROOT" "$BLANK_PROPS_ROOT"

cat > "$PROPS_ROOT/keystore.properties" <<EOF
storeFile=$FAKE_STORE_MIXED
storePassword=fake-store-pass
keyAlias=fake-alias
keyPassword=fake-key-pass
EOF

cat > "$BLANK_PROPS_ROOT/keystore.properties" <<EOF
storeFile=$FAKE_STORE_MIXED
storePassword=
keyAlias=fake-alias
keyPassword=fake-key-pass
EOF

PASS=0
FAIL=0

# Env-unset wrapper: JADEPASS_* from the caller's shell must never leak into test cases.
unset_signing_env() {
    env -u JADEPASS_KEYSTORE_PATH \
        -u JADEPASS_STORE_PASSWORD \
        -u JADEPASS_KEY_ALIAS \
        -u JADEPASS_KEY_PASSWORD \
        "$@"
}

# expect_fail <name> <expected-substring> <root> [VAR=val ...] -- <preflight args...>
expect_fail() {
    local name="$1" needle="$2" root="$3"
    shift 3
    local envs=()
    while [[ $# -gt 0 && "$1" != "--" ]]; do envs+=("$1"); shift; done
    [[ "${1:-}" == "--" ]] && shift
    local out rc=0
    out="$(unset_signing_env JADEPASS_PREFLIGHT_TEST_ROOT="$root" "${envs[@]}" bash "$PREFLIGHT" "$@" 2>&1)" || rc=$?
    if [[ $rc -eq 0 ]]; then
        echo "FAIL: $name -- expected non-zero exit, got 0"
        echo "$out" | sed 's/^/    /'
        FAIL=$((FAIL + 1))
        return 0
    fi
    if [[ "$out" != *"$needle"* ]]; then
        echo "FAIL: $name -- exit $rc but output missing '$needle'"
        echo "$out" | sed 's/^/    /'
        FAIL=$((FAIL + 1))
        return 0
    fi
    if [[ "$out" == *"fake-store-pass"* || "$out" == *"fake-key-pass"* ]]; then
        echo "FAIL: $name -- output leaked a fake password value"
        FAIL=$((FAIL + 1))
        return 0
    fi
    echo "PASS: $name (exit $rc, matched '$needle')"
    PASS=$((PASS + 1))
}

# expect_pass <name> <root> [VAR=val ...] -- <preflight args...>
expect_pass() {
    local name="$1" root="$2"
    shift 2
    local envs=()
    while [[ $# -gt 0 && "$1" != "--" ]]; do envs+=("$1"); shift; done
    [[ "${1:-}" == "--" ]] && shift
    local out rc=0
    out="$(unset_signing_env JADEPASS_PREFLIGHT_TEST_ROOT="$root" "${envs[@]}" bash "$PREFLIGHT" "$@" 2>&1)" || rc=$?
    if [[ $rc -ne 0 ]]; then
        echo "FAIL: $name -- expected exit 0, got $rc"
        echo "$out" | sed 's/^/    /'
        FAIL=$((FAIL + 1))
        return 0
    fi
    if [[ "$out" != *"OK: release signing gate passed"* || "$out" != *"RELEASE SIGNING: OK"* ]]; then
        echo "FAIL: $name -- exit 0 but success markers missing"
        echo "$out" | sed 's/^/    /'
        FAIL=$((FAIL + 1))
        return 0
    fi
    if [[ "$out" == *"fake-store-pass"* || "$out" == *"fake-key-pass"* ]]; then
        echo "FAIL: $name -- output leaked a fake password value"
        FAIL=$((FAIL + 1))
        return 0
    fi
    echo "PASS: $name (exit 0, signing gate OK)"
    PASS=$((PASS + 1))
}

echo "=== test_preflight_check.sh (offline signing-gate tests) ==="
[[ -f "$PREFLIGHT" ]] || { echo "ERROR: $PREFLIGHT not found" >&2; exit 1; }

# 0. --help documents --signing-only and exits 0.
help_rc=0
help_out="$(bash "$PREFLIGHT" --help 2>&1)" || help_rc=$?
if [[ $help_rc -eq 0 && "$help_out" == *"--signing-only"* ]]; then
    echo "PASS: --help lists --signing-only"
    PASS=$((PASS + 1))
else
    echo "FAIL: --help (exit $help_rc) missing --signing-only"
    FAIL=$((FAIL + 1))
fi

# 1. --release FAILS non-zero when no env vars and no keystore.properties exist.
expect_fail "--release fails with missing signing config (no env, no keystore.properties)" \
    "storeFile is missing or blank" "$EMPTY_ROOT" -- --release

# 2. --release FAILS non-zero when a required keystore.properties value is blank.
expect_fail "--release fails with blank storePassword in keystore.properties" \
    "storePassword is missing or blank" "$BLANK_PROPS_ROOT" -- --release

# 3. --release FAILS non-zero when one env var is missing (only 3 of 4 set).
expect_fail "--release fails when JADEPASS_KEY_PASSWORD is missing" \
    "keyPassword is missing or blank" "$EMPTY_ROOT" \
    JADEPASS_KEYSTORE_PATH="$FAKE_STORE" \
    JADEPASS_STORE_PASSWORD="fake-store-pass" \
    JADEPASS_KEY_ALIAS="fake-alias" -- --release

# 4. --release FAILS non-zero when all 4 values are set but storeFile does not exist.
expect_fail "--release fails when storeFile does not exist" \
    "storeFile does not exist" "$EMPTY_ROOT" \
    JADEPASS_KEYSTORE_PATH="$TMP/does-not-exist.jks" \
    JADEPASS_STORE_PASSWORD="fake-store-pass" \
    JADEPASS_KEY_ALIAS="fake-alias" \
    JADEPASS_KEY_PASSWORD="fake-key-pass" -- --release

# 5. Precedence: an env var that is SET but empty overrides a valid keystore.properties.
expect_fail "blank JADEPASS_KEYSTORE_PATH env overrides valid keystore.properties (fail)" \
    "storeFile is missing or blank" "$PROPS_ROOT" \
    JADEPASS_KEYSTORE_PATH="" -- --release

# 6. --signing-only PASSES with all 4 fake env values + temp storeFile (no Gradle, no gates).
expect_pass "--signing-only passes with 4 fake env values + temp storeFile" "$EMPTY_ROOT" \
    JADEPASS_KEYSTORE_PATH="$FAKE_STORE_MIXED" \
    JADEPASS_STORE_PASSWORD="fake-store-pass" \
    JADEPASS_KEY_ALIAS="fake-alias" \
    JADEPASS_KEY_PASSWORD="fake-key-pass" -- --signing-only

# 7. --signing-only PASSES with temp keystore.properties + temp storeFile (env unset).
expect_pass "--signing-only passes with temp keystore.properties + temp storeFile" "$PROPS_ROOT" -- --signing-only

# 8. --signing-only FAILS with missing config (symmetry check).
expect_fail "--signing-only fails with missing signing config" \
    "RELEASE SIGNING: FAIL" "$EMPTY_ROOT" -- --signing-only

echo "=== summary ==="
echo "passed=$PASS failed=$FAIL"
if [[ $FAIL -ne 0 ]]; then
    echo "RESULT: FAIL"
    exit 1
fi
echo "RESULT: PASS"
