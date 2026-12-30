# JadePass (`玉通`) Production Signing & Google Play Setup

`app/build.gradle.kts` automatically loads your upload keystore from **either**:
1. Environment variables (recommended for CI):
   - `JADEPASS_KEYSTORE_PATH`
   - `JADEPASS_STORE_PASSWORD`
   - `JADEPASS_KEY_ALIAS`
   - `JADEPASS_KEY_PASSWORD`
2. A git-ignored `keystore.properties` file at the project root (copy from `keystore.properties.example`).

## Generate a Production Upload Keystore (on your local machine)
```bash
keytool -genkeypair -v \
  -keystore jadepass-upload.jks \
  -keyalg RSA -keysize 4096 -validity 9125 \
  -alias jadepass-upload
```
Store `jadepass-upload.jks` and its password in a password manager (1Password / Bitwarden) and enable **Play App Signing** in Google Play Console. **Never commit `.jks`, `.keystore`, or `keystore.properties`.**

## Build Signed Release Bundle (`.aab`) for Google Play
```bash
gradle --no-daemon :app:bundleRelease
```
Output: `app/build/outputs/bundle/release/app-release.aab`
