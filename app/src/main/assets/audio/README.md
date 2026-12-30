# Native Opus Audio Pack Drop-In Directory

Drop recorded human-speaker `.ogg` / `.opus` clips directly into this folder using the exact filenames listed in `tools/build_audio/audio_manifest.json`.

- **Codec:** Opus inside Ogg (`.ogg`), mono, `24–32 kbps`, `48 kHz` (or `24 kHz`), normalized to `-16 LUFS`
- **Playback:** Automatically detected by `AudioPlayer.kt` (`assets/audio/<file>.ogg`) and played through singleton Media3 `ExoPlayer` with pitch-preserving `0.75× / 1.0× / 1.25×` speeds. Zero Kotlin edits required!
- **Fallback:** Missing clips fall back cleanly to strictly locale-verified `zh-HK` / `zh-CN` `TextToSpeech` (never cross-reads Cantonese ↔ Mandarin).
- **License safety:** Never bundle GPLv3 `espeak-ng` output. Only commit original voice-actor recordings or CC BY 4.0 cleared clips.
