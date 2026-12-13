# Security & Privacy Policy

## Privacy & Security Architecture

**NoraAI TextCam** is built as a privacy-first, zero-tracker, open-source Android client for **Nuance Labs (`https://app.nuancelabs.ai/`)**:

- **100% On-Device Processing:** Text card rendering, offline Android `TextToSpeech` WAV synthesis, and local photo/video staging occur entirely on your device. No user text, voice audio, photos, videos, or usage telemetry are ever sent to any developer-controlled server.
- **Origin-Scoped WebView Injection:** Both `DOCUMENT_START_SCRIPT` (`virtual_cam_hook.js`) and `WebMessageListener` (`NuanceTextCamBridge`) are strictly restricted to `https://app.nuancelabs.ai` and are never injected into OAuth providers or external websites.
- **Hardware Track Isolation:** Physical camera tracks are immediately `.stop()`ped in `Text` and `Media` modes, and physical microphone tracks are immediately `.stop()`ped in `Silent TTS` mode.
- **Minimal Permissions & HTTPS Only:** Requires only `INTERNET`, `CAMERA`, `RECORD_AUDIO`, and `MODIFY_AUDIO_SETTINGS`, enforces `usesCleartextTraffic="false"`, and uses Android's system Photo Picker (`PickVisualMedia`) instead of broad storage permissions.
- **Automatic Local Cache Cleanup:** Temporary TTS WAV files are deleted immediately after synthesis, and staged gallery media files are stored in private app cache (`context.cacheDir`) and removed on switch or exit.
- **Third-Party Service Boundary:** Live calls connect directly from Android WebView to `https://app.nuancelabs.ai/` and Nuance Labs' LiveKit servers under your own Nuance Labs session.

## Supported Versions

| Version | Supported |
| --- | --- |
| Latest release (`1.x`) | Yes |
| Older releases | Please upgrade to the latest release |

## Reporting a Vulnerability

If you discover a security or privacy vulnerability in NoraAI TextCam, please **do not open a public issue with exploit details**.

Instead, open a private security advisory via **[GitHub Security Advisories](https://github.com/Shroud15/NoraAI-TextCam/security/advisories/new)** with:
- Steps to reproduce
- Affected component or source file
- Device model, Android version, and Android System WebView version

Verified reports will be acknowledged and addressed promptly.
