# Security & Privacy Policy

## Privacy & Security Architecture

**NoraAI TextCam** is built as a privacy-first, zero-tracker, open-source Android client for **Nuance Labs (`https://app.nuancelabs.ai/`)**:

- **100% On-Device Processing:** Text card rendering, offline Android `TextToSpeech` WAV synthesis, and local photo/video staging occur entirely on your device. No user text, voice audio, photos, videos, or usage telemetry are ever sent to any developer-controlled server.
- **Origin-Scoped WebView Injection:** Both `DOCUMENT_START_SCRIPT` (`virtual_cam_hook.js`) and `WebMessageListener` (`NuanceTextCamBridge`) are strictly restricted to `https://app.nuancelabs.ai` and are never injected into OAuth providers or external websites.
- **Hardware Track Isolation:** Physical camera tracks are immediately `.stop()`ped in `Text` and `Media` modes, and physical microphone tracks are immediately `.stop()`ped in `Silent TTS` mode.
- **Minimal Permissions & HTTPS Only:** Requires only `INTERNET`, `CAMERA`, `RECORD_AUDIO`, and `MODIFY_AUDIO_SETTINGS`, enforces `usesCleartextTraffic="false"`, and uses Android's system Photo Picker (`PickVisualMedia`) instead of broad storage permissions.
- **Clean FOSS Binaries:** `dependenciesInfo` is disabled (`includeInApk = false`, `includeInBundle = false`) so release APKs contain zero Google Play encrypted `DEPENDENCY_INFO_BLOCK` metadata.
- **Automatic Local Cache Cleanup:** Temporary TTS WAV files are deleted immediately after synthesis, and staged gallery media files are stored in private app cache (`context.cacheDir`) and removed on switch or exit.
- **Third-Party Service Boundary:** Live calls connect directly from Android WebView to `https://app.nuancelabs.ai/` and Nuance Labs' LiveKit servers under your own Nuance Labs session.

## Release APK Signing & Cryptographic Verification

Starting with **v1.1.0**, official release APKs published on GitHub Releases are signed with a dedicated **4,096-bit RSA (`SHA256withRSA`)** production release keystore (v1/v2/v3 APK Signature Schemes) with published `SHA256SUMS.txt` checksums:

- **Package ID:** `com.nuancetextcam.app`
- **Signing Certificate SHA-256:**
  ```text
  6B:B2:08:E7:7C:F9:E5:8E:4F:AE:6D:17:5B:FC:0F:A1:BA:4F:7A:5E:6E:6D:2B:16:17:DD:F1:7A:D3:1F:51:BB
  ```
- **Signing Certificate SHA-256 (hex):**
  ```text
  6bb208e77cf9e58e4fae6d175bfc0fa1ba4f7a5e6e6d2b1617ddf17ad31f51bb
  ```

### How to Verify a Downloaded APK
```bash
# 1. Verify file checksum against published SHA256SUMS.txt
sha256sum -c SHA256SUMS.txt

# 2. Verify APK signing certificate matches the SHA-256 fingerprint above
apksigner verify --print-certs NoraAI-TextCam-v1.1.0-release.apk
```

## Supported Versions

| Version | Signing Key | Supported |
| --- | --- | --- |
| `1.1.0+` (Latest) | Production 4,096-bit RSA release key | Yes |
| `1.0.0` | Initial debug key (uninstall once before upgrading to `1.1.0+`) | Legacy |

## Reporting a Vulnerability

If you discover a security or privacy vulnerability in NoraAI TextCam, please **do not open a public issue with exploit details**.

Instead, open a private security advisory via **[GitHub Security Advisories](https://github.com/Shroud15/NoraAI-TextCam/security/advisories/new)** with:
- Steps to reproduce
- Affected component or source file
- Device model, Android version, and Android System WebView version

Verified reports will be acknowledged and addressed promptly.
