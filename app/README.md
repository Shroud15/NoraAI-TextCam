# `app` Module (`com.nuancetextcam.app`)

Android application module for **NoraAI TextCam**, built with Kotlin, Jetpack Compose (Material 3), and AndroidX WebKit (`1.12.1`).

## Key Components

| File | Responsibility |
| --- | --- |
| `MainActivity.kt` | Activity host, runtime `CAMERA` / `RECORD_AUDIO` permission handling, Android Photo Picker launchers, system bar theming, and Compose UI state wiring. |
| `NuanceWebViewManager.kt` | Configures WebView (`DOCUMENT_START_SCRIPT`, `WEB_MESSAGE_LISTENER`, sanitized Chrome Mobile UA & `Sec-CH-UA` brands, third-party cookies, OAuth popup `Dialog`, algorithmic darkening), stages picked media locally, and serves same-origin HTTP `200`/`206` streams. |
| `assets/virtual_cam_hook.js` | Injected at document start exclusively on `https://app.nuancelabs.ai`. Wraps `getUserMedia` / `enumerateDevices`, renders the `960×720` 30 FPS canvas compositor (`text`, `media`, `front`, `back`), and manages the 48 kHz Web Audio API mixer (`ttsGain`, `videoAudioGain`, `realMicGain`, mono RMS loudness normalization). |
| `TtsSynthesizer.kt` | Synthesizes typed text offline via `TextToSpeech.synthesizeToFile()` into temporary WAV files, picking installed offline English Male or Female voices (with pitch fallback) and delivering Base64 audio to the WebView mixer. |
| `TextCamOverlay.kt` | Draggable top-bar floating capsule (`60dp` right margin, `14dp` top offset default) and compact bottom control panel. |
| `OnboardingScreen.kt` | 4-page swipeable onboarding walkthrough with live Dark/Light preview, Male/Female TTS voice setup, and permission status. |
| `AppTheme.kt` | Shared `DarkAppPalette` and `LightAppPalette` color systems. |
| `TextCamModels.kt` | Immutable `TextCamUiState` and enums (`CamSource`, `AudioSource`, `TtsVoiceGender`, `CardTheme`, `FontScale`, `MediaKind`). |
| `PrefsManager.kt` | `SharedPreferences` persistence for theme, camera/audio modes, TTS gender, auto-wait, and onboarding completion. |

## Build Configuration

- **Package / Namespace:** `com.nuancetextcam.app`
- **SDK Levels:** `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`
- **Toolchain:** AGP `8.11.0`, Kotlin `1.9.22`, JDK `17`, Compose BOM `2024.02.01`

## License

Licensed under the **MIT License** — see [../LICENSE](../LICENSE).
