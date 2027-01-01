# JadePass (`玉通`) Production Signing & Google Play Setup

`app/build.gradle.kts` automatically loads the upload keystore from **either**:

1. Environment variables (recommended for CI and for `B5.1`):
   - `JADEPASS_KEYSTORE_PATH` — path to the `.jks` upload keystore
   - `JADEPASS_STORE_PASSWORD`
   - `JADEPASS_KEY_ALIAS`
   - `JADEPASS_KEY_PASSWORD`
2. A git-ignored `keystore.properties` file at the project root (copy from `keystore.properties.example`).

**Precedence (matches `app/build.gradle.kts` and `tools/preflight_check.sh`):** an env var that is
**SET — even if empty — wins over `keystore.properties`.** To fall back to `keystore.properties`,
**unset** the env var (`unset JADEPASS_KEYSTORE_PATH`, …) rather than exporting it empty.

**Never print secrets.** Do not `echo`/`cat`/`set -x` the keystore passwords or the keystore file;
`tools/preflight_check.sh` and `tools/verify_release_aab.py` print only non-secret facts
(`SET via env:…`, `key file exists and is readable`, signer alias, hashes).

## Generate a Production Upload Keystore (on your local machine)

```bash
keytool -genkeypair -v \
  -keystore jadepass-upload.jks \
  -keyalg RSA -keysize 4096 -validity 9125 \
  -alias jadepass-upload
```

Store `jadepass-upload.jks` and its password in a password manager (1Password / Bitwarden) and
enable **Play App Signing** in Google Play Console. **Never commit `.jks`, `.keystore`, or
`keystore.properties`.**

## Local `keystore.properties`

```bash
cp keystore.properties.example keystore.properties   # then fill in locally; NEVER commit
git check-ignore -v keystore.properties              # must print: .gitignore:14:keystore.properties
```

`keystore.properties` is git-ignored (`.gitignore:14`). A relative `storeFile` is resolved by
Gradle relative to `app/`; `tools/preflight_check.sh` accepts an absolute path, an app/-relative
path, or a repo-root-relative path. Prefer an absolute path.

## Build Signed Release Bundle (`.aab`) for Google Play

```bash
bash tools/preflight_check.sh --signing-only     # fast: signing inputs valid? (no Gradle)
bash tools/preflight_check.sh --release          # full preflight: signing gate FIRST, then gates + unit tests
./gradlew :app:bundleRelease --no-daemon
python tools/verify_release_aab.py               # version, merged-manifest permissions, audio pack, signer
```

Output: `app/build/outputs/bundle/release/app-release.aab`

Without release signing the Gradle guard fails `bundleRelease`/`assembleRelease`/other
release-packaging tasks (no silent debug fallback). `-PallowDebugRelease=true` is for local smoke
builds only and must never be used for a Play upload.

## B5.1 — CI / environment secret setup (no keystore file in the repo)

CI runners (and any local shell that should not keep a `keystore.properties`) inject the four
values as environment variables. `app/build.gradle.kts` reads them directly; no CLI flags are
needed and nothing secret is written to Gradle build args.

### GitHub Actions (repository secrets)

Create these **repository secrets** (Settings → Secrets and variables → Actions → New repository
secret); never commit them, never echo them in a workflow:

| Secret name | Meaning |
| :--- | :--- |
| `JADEPASS_KEYSTORE_BASE64` | `base64` of `jadepass-upload.jks` (single line: `base64 -w0 jadepass-upload.jks`) |
| `JADEPASS_STORE_PASSWORD` | keystore (store) password |
| `JADEPASS_KEY_ALIAS` | key alias (e.g. `jadepass-upload`) |
| `JADEPASS_KEY_PASSWORD` | key password |

Release job step (sketch — only on a protected manual/release workflow, not on pull requests):

```yaml
- name: Decode upload keystore (runner-temp only)
  env:
    JADEPASS_KEYSTORE_BASE64: ${{ secrets.JADEPASS_KEYSTORE_BASE64 }}
  run: |
    set -euo pipefail
    KEYSTORE="$RUNNER_TEMP/jadepass-upload.jks"
    printf '%s' "$JADEPASS_KEYSTORE_BASE64" | base64 -d > "$KEYSTORE"
    chmod 600 "$KEYSTORE"
    echo "JADEPASS_KEYSTORE_PATH=$KEYSTORE" >> "$GITHUB_ENV"

- name: Validate signing gate + gates + unit tests
  env:
    JADEPASS_STORE_PASSWORD: ${{ secrets.JADEPASS_STORE_PASSWORD }}
    JADEPASS_KEY_ALIAS: ${{ secrets.JADEPASS_KEY_ALIAS }}
    JADEPASS_KEY_PASSWORD: ${{ secrets.JADEPASS_KEY_PASSWORD }}
  run: bash tools/preflight_check.sh --release

- name: Build signed release bundle + verify
  env:
    JADEPASS_STORE_PASSWORD: ${{ secrets.JADEPASS_STORE_PASSWORD }}
    JADEPASS_KEY_ALIAS: ${{ secrets.JADEPASS_KEY_ALIAS }}
    JADEPASS_KEY_PASSWORD: ${{ secrets.JADEPASS_KEY_PASSWORD }}
  run: |
    set -euo pipefail
    ./gradlew --no-daemon :app:bundleRelease
    python3 tools/verify_release_aab.py
```

Rules for CI:

- Decode the keystore only into `$RUNNER_TEMP` and never upload it as an artifact; the normal
  `.github/workflows/ci.yml` verify job does **not** need signing secrets (it runs only unit tests
  and the offline signing-gate self-test `bash tools/test_preflight_check.sh`, which uses fake
  values in a temp directory).
- Never `cat`/`echo`/`env`/`set -x` around the secrets; do not pass passwords as Gradle/Git CLI
  arguments (visible in process lists/logs). GitHub masks secret values but treat logs as public.
- The keystore file is a secret too (decode with `chmod 600`; delete on self-hosted runners).
- `JADEPASS_KEY_ALIAS` is configuration rather than a password, but keep it in secrets/env for
  consistency.
- Rotated values must be updated in **both** GitHub Actions secrets and the local password
  manager; a stale value fails fast at `tools/preflight_check.sh --release` (exit non-zero).

### Local env-var build (without `keystore.properties`)

```bash
export JADEPASS_KEYSTORE_PATH="/abs/path/to/jadepass-upload.jks"
# export each password from your password manager's shell helper instead of typing it inline
# (avoids shell history). Example: read -rs JADEPASS_STORE_PASSWORD && export JADEPASS_STORE_PASSWORD
bash tools/preflight_check.sh --release
./gradlew :app:bundleRelease --no-daemon
python tools/verify_release_aab.py
unset JADEPASS_STORE_PASSWORD JADEPASS_KEY_PASSWORD
```

## Signing-gate tests (offline, no secrets)

```bash
bash tools/test_preflight_check.sh
```

Uses only fake values in a temp directory (via the test-only `JADEPASS_PREFLIGHT_TEST_ROOT`
hook) and asserts that `--release` fails non-zero when signing config is missing/blank or
`storeFile` does not exist, and that `--signing-only` passes when all 4 fake values plus a temp
`storeFile` are present. The real `keystore.properties` and keystore are never read or modified.

## B5.1 — Owner rotation checklist (OWNER ACTION — **PENDING**)

Status: **pending** — the owner has not yet rotated the keystore password / moved signing secrets
to `JADEPASS_*` env or CI secrets. Code and tooling are ready (`JADEPASS_*` env support in
`app/build.gradle.kts`, `tools/preflight_check.sh --release/--signing-only`,
`tools/test_preflight_check.sh`, `tools/verify_release_aab.py`); the steps below are owner-only
because they involve the real keystore and Play Console.

1. [ ] **Confirm current secrets are not in git**: `git ls-files | grep -Ei 'keystore|\.jks|\.keystore'`
       is empty; `git check-ignore -v keystore.properties` points at `.gitignore:14`;
       `git log --all -- '*.jks' '*.keystore' keystore.properties` shows nothing tracked.
       (If a keystore/password was ever committed, treat it as compromised → rotate the upload key
       in Play Console, see step 6.)
2. [ ] **Rotate the keystore password** (upload keystore, alias `jadepass-upload`):
       `keytool -storepasswd -keystore jadepass-upload.jks` and
       `keytool -keypasswd -alias jadepass-upload -keystore jadepass-upload.jks`
       (or, if rotating the key itself: `keytool -genkeypair` a new `jadepass-upload.jks` with a
       new strong password, RSA 4096, validity 9125).
3. [ ] **Store the new keystore + passwords in the password manager** (single source of truth;
       never in chat, docs, issues, or commit messages). Delete any plaintext notes/old copies.
4. [ ] **Update local inputs**: rewrite the git-ignored `keystore.properties` (or switch to
       `JADEPASS_*` env vars only) with the new values; make sure no stale `JADEPASS_*` env var
       is exported in the shell (a set-but-empty env var overrides `keystore.properties`).
5. [ ] **Update CI secrets**: set `JADEPASS_KEYSTORE_BASE64`, `JADEPASS_STORE_PASSWORD`,
       `JADEPASS_KEY_ALIAS`, `JADEPASS_KEY_PASSWORD` in GitHub Actions repository secrets; remove
       old values. If the key itself changed, also update the decoded keystore secret.
6. [ ] **Play Console** (only if the upload key itself changed / was compromised): request an
       **upload key reset** in Play Console (App integrity → Play App Signing) and follow Google's
       steps; Play App Signing keeps the app signing key unchanged.
7. [ ] **Verify locally (no secrets printed)**:
       `bash tools/preflight_check.sh --signing-only` → exit 0 and
       `RELEASE SIGNING: OK (all 4 values present, non-blank; storeFile exists and is readable)`;
       then `bash tools/preflight_check.sh --release` → exit 0;
       then build `./gradlew :app:bundleRelease --no-daemon` and run
       `python tools/verify_release_aab.py` → `RESULT: PASS` with signer `JADEPASS` (not debug).
8. [ ] **Confirm `keystore.properties` remains untracked** after the steps:
       `git status --short` does not list it; `git check-ignore -v keystore.properties` still hits
       `.gitignore:14`.
9. [ ] **Record completion** in the release/ops notes (owner-confirmed date only — no secret
       material). Until all boxes are checked, this section stays marked **PENDING**.
