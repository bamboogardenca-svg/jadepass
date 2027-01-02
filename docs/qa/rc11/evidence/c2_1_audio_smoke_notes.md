# C2.1 Audio Smoke Notes (derived summary)

## Final-build evidence (APK 5229cb19…e01c, 2027-01-01)

- `c2_1_cold_start_final_build.txt`: final rc11 build cold start `Status: ok`, `LaunchState: COLD`, `TotalTime: 3631`, `WaitTime: 3673`; no app FATAL/ANR lines in crash buffer/logcat.
- `c2_1_about_counts_360dp_fs15_final.png/.xml`: final build About/Pass sheet shows `Version 1.0.0-rc11 (11)` and `Audio Pack · 286 audio files · 312 clip IDs` after background catalog load.
- `c2_1_review_audio_logcat_final_build.txt`: final build Review Audio tap produced `requestAudioFocus ... callingPack=app.jadepass`, `audio/opus` decoder (`C2SoftOpusDec Configuring decoder: 48000 Hz, 1 channels`), no TTS lines.
- `c2_1_share_audio_logcat_final_build.txt`: final build Share phrase tap produced `requestAudioFocus ... callingPack=app.jadepass`, `audio/opus` decoder (`C2SoftOpusDec Configuring decoder: 48000 Hz, 1 channels`), no TTS lines.
- `c2_1_logcat_crash.txt` (earlier build): crash buffer empty; final cold-start check likewise had no app FATAL/ANR lines.

## Earlier-build evidence (history)

- `c2_1_cold_start.txt`: first build cold start 1412/989 ms.
- `c2_1_cold_start_rebuild.txt`: rebuild 1549/1405 ms.
- `c2_1_cold_start_final_rebuild.txt`: rebuild 3 cold start 2998/1761 ms.
- `c2_1_about_counts_411dp.*`, `c2_1_pass_sheet_411dp.*`, `c2_1_review_audio_logcat.txt`, `c2_1_share_audio_logcat.txt`: first-build About + audio evidence (superseded by final-build checks above).

## Code audit

`AudioPlayer.kt` no longer uses `by lazy { loadClipCatalog() }`; catalog loads in an owned `SupervisorJob() + Dispatchers.IO` deferred; `play()` resolves catalog/asset existence on IO and starts ExoPlayer/TTS on `Dispatchers.Main.immediate` with token/release guards; `JadePassViewModel` collects `clipCounts` into UI state. No direct StrictMode `detectDiskReads` emulator capture was recorded; code audit + independent engineering verifier confirm no main-thread asset I/O.
