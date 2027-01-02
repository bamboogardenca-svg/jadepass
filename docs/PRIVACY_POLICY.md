# Privacy Policy — JadePass (`玉通`)

**Effective Date:** December 30, 2026  
**App Package:** `app.jadepass`  
**Version:** `1.0.0-rc12` (local candidate — not yet pushed/deployed; the live hosted page and Play Closed Testing release remain `1.0.0-rc11`, published 2027-01-02, rc10 superseded)

JadePass (`玉通`) is designed to be **100% offline** with **zero data collection**.

## 1. Data We Collect
**None.** JadePass does not require an account, does not collect personal information, does not include analytics or crash-reporting SDKs, does not display advertisements, and does not transmit data to any server.

## 2. Permissions
JadePass `1.0.0-rc12` (local candidate; live release remains `1.0.0-rc11`) requests **no runtime or network permissions** in `AndroidManifest.xml` (no `INTERNET`, no `ACCESS_NETWORK_STATE`, no `RECORD_AUDIO`, no contacts, and no location permissions). The merged release manifest removes the media library's transitive `ACCESS_NETWORK_STATE` permission and declares only the app's own signature-level AndroidX self-permission `app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (not a runtime or network permission).
- The app discovers installed system Text-to-Speech engines strictly via Android's `<queries>` declaration for `android.intent.action.TTS_SERVICE`.
- Share Card image export uses Android's zero-permission `FileProvider` and system share sheet only when you tap **Share Card (PNG)**.
- Tone Duel in `1.0.0-rc12` / `1.0.0-rc11` uses interactive on-screen touch tracing (no microphone recording or audio upload).

## 3. Local Storage & Backups
- **App Data (`user_data.db` & DataStore preferences):** Your study progress, FSRS-6 review schedules, saved words, Passport Stamps, and display preferences are stored **exclusively on your device**.
- **Android Auto Backup:** If enabled in your device's Android settings, Android's encrypted Auto Backup and device-to-device transfer include only `user_data.db` and `datastore/` (see `backup_rules.xml` and `data_extraction_rules.xml`). The bundled read-only `dictionary.db` is excluded.
- **Manual JSON Backup:** When you choose **Export JSON** or **Import JSON**, files are read or written through Android's Storage Access Framework (SAF) solely to the location you pick.

## 4. Bundled Third-Party Data & Open-Source Components
- **`dictionary.db`:** Built offline from **CC-CEDICT** (MDBG, CC BY-SA 4.0), **CC-Canto** and **CC-CEDICT Canto Readings** (CC BY-SA 3.0), and JadePass editorial overrides (CC BY 4.0). `words.hk` (Non-Commercial) and `espeak-ng` are strictly excluded.
- **No external network calls** are made by the dictionary or learning modules.

## 5. Children's Privacy
Because JadePass collects no personal information whatsoever, it does not knowingly collect data from children or adults.

## 6. Changes & Contact
If a future optional feature (such as opt-in social sync) introduces any data transmission, this policy and the Google Play Data Safety declaration will be updated before release.

**Developer Contact:** `bamboogarden.ca@gmail.com` · Source & attribution: `https://github.com/bamboogardenca-svg/jadepass`
