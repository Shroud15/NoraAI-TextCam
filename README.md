# NoraAI TextCam

[![Android CI](https://github.com/Shroud15/NoraAI-TextCam/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Shroud15/NoraAI-TextCam/actions/workflows/android-ci.yml)
[![GitHub Release](https://img.shields.io/github/v/release/Shroud15/NoraAI-TextCam?color=22C55E&label=Download%20APK)](https://github.com/Shroud15/NoraAI-TextCam/releases/latest)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-38BDF8.svg)](LICENSE)

An open-source Android client for **`https://app.nuancelabs.ai/`** with a built-in **Virtual Text & Media Camera** and **Offline Silent TTS / Synced Video Audio Mixer**. Switch live during video calls between **Virtual Text**, **Photos & Videos**, or your **Front / Back Camera** — and communicate through typed messages with **Male / Female Silent TTS** without showing your face or making sound in your room.

> **Disclaimer:** This is an independent, unofficial open-source accessibility and privacy client. It is not affiliated with, endorsed by, or sponsored by Nuance Labs.

---

## Download & Install

Download the latest APK directly from **[GitHub Releases](https://github.com/Shroud15/NoraAI-TextCam/releases/latest)** (Android 8.0 / API 26+ required):

1. Download **`NoraAI-TextCam-v1.0.0-release.apk`** (recommended) — or **`NoraAI-TextCam-v1.0.0-debug.apk`** for debugging — from the latest release.
2. Allow **Install unknown apps** for your browser/file manager if prompted, then install.
3. Open **NoraAI TextCam**, complete the quick 4-step onboarding (choose Dark/Light mode, Male/Female Silent TTS voice, and grant Camera & Microphone permissions), and sign in.

---

## Features

- **4-Way Live Video Source Switcher (`Text` | `Media` | `Front` | `Back`)**
  - **Virtual Text Camera:** Renders crisp, high-contrast auto-wrapped text onto a persistent `960×720` 30 FPS canvas stream while keeping your physical camera hardware completely **OFF**.
  - **Auto `"Writing... Please wait"` Gap-Filler (`Wait: ON/OFF`):** Automatically displays a typing indicator on the video feed (and speaks a brief once-per-draft silent TTS cue) while you type a message.
  - **Local Photo & Video Streaming:** Pick photos or videos from your gallery (`ActivityResultContracts.PickVisualMedia`) and stream them directly through the camera feed with `Crop: Fit / Fill`, `Play / Pause`, `Replay`, and `Loop: OFF / ON` (defaults to play-once for clean turn boundaries).
  - **Front & Back Real Camera:** Switch back to your physical Front or Back camera anytime mid-call without dropping the WebRTC connection.
- **3-Way Virtual Audio Mixer (`Silent TTS` | `Mic + TTS` | `Real Mic`)**
  - **Offline Silent TTS with Male / Female Voices:** Synthesizes typed text locally via Android `TextToSpeech.synthesizeToFile()` (selecting installed offline English Male/Female voices with automatic fallback) and injects WAV audio directly into WebRTC over a 48 kHz Web Audio `MediaStreamAudioDestinationNode` — **zero sound from your phone speaker**.
  - **Synced Video Audio (`Vid Audio: ON/OFF`):** Decodes picked video audio into an anti-phase-safe, RMS-loudness-normalized mono PCM buffer routed into the exact same WebRTC audio channel as TTS (with automatic ducking while TTS speaks).
- **Call-First Native Compose UI**
  - **Movable Header Capsule:** Docked cleanly in the top header bar beside the profile avatar by default (`⋮⋮ ● TEXT · TTS ▾`) and freely draggable anywhere across the screen (`Reset Capsule Position` available in `⋮`).
  - **App Dark Mode & Light Mode:** Instant zero-restart theme toggle across onboarding, floating capsule, bottom control drawer, system status/navigation bars, and WebView algorithmic darkening.
  - **4-Page Interactive Onboarding:** First-launch walkthrough with Dark/Light mode picker, Male/Female Silent TTS voice picker, capsule dock preview, and Camera/Mic permission check (re-openable anytime from `⋮ → App Guide (Onboarding)`).

---

## Quick Controls Reference

| Control | Location | Behavior |
| --- | --- | --- |
| **Floating Capsule** | Top header bar (draggable anywhere) | Tap to expand/collapse the bottom control drawer; drag to move anywhere on screen. |
| **`Text` / `Media` / `Front` / `Back`** | Drawer Row 1 | Instant mid-call camera source switcher. Stops physical camera in `Text` and `Media` modes. |
| **`Silent TTS` / `Mic + TTS` / `Real Mic`** | Drawer Row 2 (left) | Switches call audio routing. Stops physical microphone in `Silent TTS` mode. |
| **`Male` / `Female`** | Drawer Row 2 (right) | Selects offline Male or Female voice for Silent TTS immediately. |
| **`Pick Photo` / `Pick Video`** | Media Bar / Utility Row | Opens Android Photo Picker to stream an image or video through the virtual camera. |
| **`Pause` / `Replay` / `Loop` / `Vid Audio`** | Media Bar (video selected) | Controls playback, replay from `0:00`, optional looping, and synced silent video audio. |
| **`Wait: ON / OFF`** | Utility Row | Shows `"Writing... Please wait"` on video (plus once-per-draft silent TTS cue) while typing. |
| **`App: Dark / Light`** | Utility Row & `⋮` Menu | Switches native app UI, onboarding, system bars, and WebView darkening live. |
| **`Card: Dark / Light / Hi-Con`** | Utility Row | Cycles the visual color theme of the virtual text camera card. |
| **`Mode: Send` / `Live: ON`** | Utility Row | Choose between composing first then tapping **Speak/Send**, or live keystroke streaming. |

---

## Permissions & Privacy

| Permission | Purpose | Hardware Privacy Guarantee |
| --- | --- | --- |
| `INTERNET` | Loads `https://app.nuancelabs.ai/` and WebRTC call sessions. | No analytics, telemetry, or developer-owned servers. |
| `CAMERA` | Required for WebView WebRTC camera grants and optional Front/Back camera switching. | Physical camera tracks are immediately `.stop()`ped in **Text** and **Media** modes. |
| `RECORD_AUDIO` | Required for WebView WebRTC microphone grants and optional `Mic + TTS` / `Real Mic` modes. | Physical microphone tracks are immediately `.stop()`ped in **Silent TTS** mode. |
| `MODIFY_AUDIO_SETTINGS` | Enables clean WebRTC audio routing during calls. | All TTS and video audio stay strictly inside WebRTC (zero local speaker playback). |

- **100% On-Device Processing:** Text rendering, offline TTS synthesis, and media staging occur strictly inside the app's private cache directory.
- **Origin-Scoped Injection:** Both `WebViewCompat.addDocumentStartJavaScript` and `WebViewCompat.addWebMessageListener` are strictly scoped to `https://app.nuancelabs.ai`, leaving OAuth and third-party origins untouched.

---

## Architecture & Project Structure

```text
.
├── .github/
│   ├── ISSUE_TEMPLATE/           # Bug report & feature request templates
│   └── workflows/android-ci.yml  # GitHub Actions CI debug build workflow
├── app/
│   ├── README.md                 # Module-level architecture & bridge documentation
│   ├── build.gradle.kts          # App module Gradle config (compileSdk 36, minSdk 26)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/
│       │   └── virtual_cam_hook.js       # Document-start getUserMedia compositor & 48kHz Web Audio mixer
│       ├── java/com/nuancetextcam/app/
│       │   ├── MainActivity.kt           # Activity lifecycle, permissions, state & Compose host
│       │   ├── NuanceWebViewManager.kt   # Origin-scoped WebView, local media 206 server & bridge
│       │   ├── TtsSynthesizer.kt         # Offline Android TTS WAV synthesizer (Male / Female voices)
│       │   ├── TextCamOverlay.kt         # Movable header capsule & compact bottom control drawer
│       │   ├── OnboardingScreen.kt       # 4-page swipeable onboarding guide
│       │   ├── AppTheme.kt               # Dark & Light Compose color palettes
│       │   ├── TextCamModels.kt          # Immutable UI state and enums
│       │   └── PrefsManager.kt           # SharedPreferences persistence
│       └── res/
│           ├── drawable/                 # Adaptive launcher icon vectors
│           ├── mipmap-anydpi-v26/        # Adaptive icon definitions
│           └── values/                   # App name & Material3 DayNight theme
├── CHANGELOG.md
├── CONTRIBUTING.md
├── LICENSE                       # MIT License
├── SECURITY.md
├── THIRD_PARTY_NOTICES.md        # Open-source dependency licenses
├── build.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── settings.gradle.kts
```

---

## Building from Source

### Prerequisites
- **JDK 17**
- **Android SDK** (`compileSdk = 36`, `minSdk = 26`)

### Build via Command Line

**Linux / macOS:**
```bash
git clone https://github.com/Shroud15/NoraAI-TextCam.git
cd NoraAI-TextCam
./gradlew assembleDebug
```

**Windows (PowerShell / CMD):**
```powershell
git clone https://github.com/Shroud15/NoraAI-TextCam.git
cd NoraAI-TextCam
.\gradlew.bat assembleDebug
```

Generated APK: `app/build/outputs/apk/debug/app-debug.apk`

### Build in Android Studio
1. Open the cloned repository folder in **Android Studio** (Ladybug or newer).
2. Allow Gradle sync to finish.
3. Click **Run** (`Shift+F10`) targeting an Android 8.0+ (API 26+) device or emulator.

---

## Documentation & Policies

- **Module Architecture:** [app/README.md](app/README.md)
- **Changelog:** [CHANGELOG.md](CHANGELOG.md)
- **Contributing Guidelines:** [CONTRIBUTING.md](CONTRIBUTING.md)
- **Security & Privacy Policy:** [SECURITY.md](SECURITY.md)
- **Third-Party Licenses:** [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for the full text. Third-party library licenses are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
