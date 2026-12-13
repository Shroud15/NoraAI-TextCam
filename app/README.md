# `app` Module (`com.nuancetextcam.app`)

Android application module for **NoraAI TextCam** — an unofficial, open-source, no-root Android WebRTC client for **Nuance Labs (`app.nuancelabs.ai` — Emma & Nora AI / Nuplex)** built with Kotlin, Jetpack Compose (Material 3), and AndroidX WebKit (`1.12.1`).

## Key Components

| File | Responsibility |
| --- | --- |
| `MainActivity.kt` | Activity host, runtime `CAMERA` / `RECORD_AUDIO` permission handling, Android Photo Picker launchers, system bar theming, and Compose UI state wiring. |
| `NuanceWebViewManager.kt` | Configures Android WebView (`DOCUMENT_START_SCRIPT`, `WEB_MESSAGE_LISTENER`, Chrome Mobile UA & `Sec-CH-UA` brand normalization, third-party cookies, OAuth popup `Dialog`, algorithmic darkening), stages picked gallery photos/videos locally, and serves same-origin HTTP `200`/`206` streams. |
| `assets/virtual_cam_hook.js` | Injected at document start exclusively on `https://app.nuancelabs.ai` before `webrtc-adapter` and LiveKit load. Wraps `navigator.mediaDevices.getUserMedia` / `enumerateDevices`, drives the `960×720` 30 FPS `canvas.captureStream()` virtual camera compositor (`text`, `media`, `front`, `back`), and manages the 48 kHz Web Audio API `MediaStreamAudioDestinationNode` virtual microphone (`ttsGain`, `videoAudioGain`, `realMicGain`, mono RMS loudness normalization). |
| `TtsSynthesizer.kt` | Synthesizes typed text offline via Android `TextToSpeech.synthesizeToFile()` into temporary WAV files, picking installed offline English Male or Female voices (with pitch fallback) and delivering Base64 audio silently into the WebRTC mixer. |
| `TextCamOverlay.kt` | Draggable top-bar floating capsule (`60dp` right margin, `14dp` top offset default) and compact bottom control panel for live source, voice, media, and theme switching. |
| `OnboardingScreen.kt` | 4-page swipeable onboarding walkthrough with live Dark/Light preview, Male/Female Silent TTS voice setup, and permission status. |
| `AppTheme.kt` | Shared `DarkAppPalette` and `LightAppPalette` Material 3 color systems. |
| `TextCamModels.kt` | Immutable `TextCamUiState` and enums (`CamSource`, `AudioSource`, `TtsVoiceGender`, `CardTheme`, `FontScale`, `MediaKind`). |
| `PrefsManager.kt` | `SharedPreferences` persistence for theme, camera/audio modes, TTS gender, auto-wait, and onboarding completion. |

## Build & FOSS Signing Configuration

- **Package / Namespace:** `com.nuancetextcam.app`
- **Version:** `1.1.0` (`versionCode = 2`)
- **SDK Levels:** `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`
- **Toolchain:** AGP `8.11.0`, Kotlin `1.9.22`, JDK `17`, Compose BOM `2024.02.01`
- **Clean FOSS Binary:** `dependenciesInfo { includeInApk = false; includeInBundle = false }` strips Google Play's encrypted `DEPENDENCY_INFO_BLOCK`.
- **Release Signing:** Reads `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` from environment variables or an untracked `keystore.properties` file, falling back gracefully to debug signing for forks and pull requests.

## License

Licensed under the **MIT License** — see [../LICENSE](../LICENSE).
