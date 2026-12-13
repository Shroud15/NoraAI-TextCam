<p align="center">
  <img src="docs/social-preview.png" alt="NoraAI TextCam — Open-Source Android App for Nuance Labs (Emma &amp; Nora AI)" width="100%" />
</p>

# NoraAI TextCam — Android App for Nuance Labs (Emma & Nora AI)

[![Android CI](https://github.com/Shroud15/NoraAI-TextCam/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Shroud15/NoraAI-TextCam/actions/workflows/android-ci.yml)
[![GitHub Release](https://img.shields.io/github/v/release/Shroud15/NoraAI-TextCam?color=22C55E&label=Download%20APK)](https://github.com/Shroud15/NoraAI-TextCam/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(No%20Root)-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-38BDF8.svg)](LICENSE)

An open-source, **no-root Android app (APK)** for **[Nuance Labs (`app.nuancelabs.ai`)](https://app.nuancelabs.ai/)** — letting you video call **Emma AI** and **Nora AI** (powered by Nuance Labs' Nuplex full-duplex audiovisual model) **without showing your face or speaking out loud**.

Switch live mid-call between a **Virtual Text Camera**, **Gallery Photos & Videos (with synced silent video audio)**, or your real **Front / Back Camera**, paired with an **Offline Silent Text-to-Speech (Male / Female)** virtual microphone that injects speech directly into the WebRTC call with zero speaker sound in your room.

> **Disclaimer:** NoraAI TextCam is an independent, unofficial open-source accessibility and privacy client. It is not affiliated with, endorsed by, or sponsored by Nuance Labs.

---

## Why Use NoraAI TextCam?

Nuance Labs' **Emma** and **Nora** AI personas run as a real-time browser video call (`app.nuancelabs.ai`) with **no official Android app** and **no built-in text chat window** — they expect a live webcam and spoken voice. **NoraAI TextCam** bridges that gap on any stock Android phone (**no root, no Xposed, no Shizuku required**):

- **Talk to Emma & Nora Without Speaking Out Loud:** Type replies in quiet rooms, public transit, shared offices, or late at night — offline **Silent TTS** (Male or Female voice) speaks directly into the WebRTC audio stream while your phone stays silent.
- **Keep Your Face & Room Private:** Replace your webcam with a crisp **Virtual Text Camera** while your physical camera hardware stays **completely OFF**.
- **Show Photos & Videos Directly to Emma and Nora:** Stream images and videos from your Android gallery right through the camera feed so the visual conversational AI can actually see and react to them — with the video's audio cleanly normalized and piped into the call.
- **Accessibility-First Communication:** Enables non-verbal, speech-impaired, or camera-shy users to enjoy real-time full-duplex AI video conversations naturally.

---

## App Previews

<table>
  <tr>
    <td width="25%" align="center" valign="top">
      <a href="docs/screenshots/01-home-capsule.png">
        <img src="docs/screenshots/01-home-capsule.png" alt="NoraAI TextCam Home Screen — Movable floating control capsule docked beside the Nuance Labs header bar for Emma and Nora AI" width="100%" />
      </a>
      <br />
      <strong>1. Docked Header Capsule</strong><br />
      <sub>Freely movable quick-status pill docked cleanly in the top bar.</sub>
    </td>
    <td width="25%" align="center" valign="top">
      <a href="docs/screenshots/02-textcam-standby.png">
        <img src="docs/screenshots/02-textcam-standby.png" alt="NoraAI TextCam Live Call Standby — Virtual Text Camera active while physical Android camera stays completely off during a Nora AI video call" width="100%" />
      </a>
      <br />
      <strong>2. Virtual TextCam Active</strong><br />
      <sub>Physical camera hardware stays off while live on call with Nora.</sub>
    </td>
    <td width="25%" align="center" valign="top">
      <a href="docs/screenshots/03-control-drawer.png">
        <img src="docs/screenshots/03-control-drawer.png" alt="NoraAI TextCam Control Drawer — Switch between Text, Media, Front, and Back cameras plus offline Male and Female Silent TTS voices and quick replies" width="100%" />
      </a>
      <br />
      <strong>3. Controls &amp; Silent TTS</strong><br />
      <sub>Switch Text/Media/Cams, Male/Female Silent TTS, quick replies &amp; theme.</sub>
    </td>
    <td width="25%" align="center" valign="top">
      <a href="docs/screenshots/04-live-text-feed.png">
        <img src="docs/screenshots/04-live-text-feed.png" alt="NoraAI TextCam Live Text Broadcast — High-contrast typed message streamed at 30 FPS through the virtual camera feed alongside Silent TTS voice" width="100%" />
      </a>
      <br />
      <strong>4. Live Text Broadcast</strong><br />
      <sub>Crisp auto-sized text streamed at 30 FPS with silent voice injection.</sub>
    </td>
  </tr>
</table>

<p align="center">
  <sub>Tap any preview above to inspect full resolution.</sub>
</p>

---

## Download & Install (Android APK)

Download the pre-built APK directly from **[GitHub Releases](https://github.com/Shroud15/NoraAI-TextCam/releases/latest)** (Android 8.0 / API 26+):

1. Download **`NoraAI-TextCam-v1.0.0-release.apk`** *(recommended — 8.56 MB optimized build)*, or **`NoraAI-TextCam-v1.0.0-debug.apk`** for developer diagnostics.
2. Allow **Install unknown apps** for your browser or file manager if prompted, then install.
3. Open **NoraAI TextCam**, complete the 4-step onboarding (pick **Dark / Light Mode**, choose **Male / Female Silent TTS**, and grant **Camera & Microphone** permissions), sign in, and start calling **Nora** or **Emma**.

---

## Key Features

### 1. 4-Way Live Virtual Camera & Media Switcher (`Text` | `Media` | `Front` | `Back`)
- **Virtual Text Camera (`Text`):** Renders auto-sized, high-contrast wrapped text onto a persistent `960×720` 30 FPS canvas stream (`Dark`, `Light`, and `High-Contrast` themes, `Auto / S / M / L` font size, horizontal flip toggle, and safe margins). Physical camera hardware is immediately stopped.
- **Automatic `"Writing... Please wait"` Gap-Filler (`Wait: ON/OFF`):** While you type a reply, automatically shows `"Writing... Please wait"` on the video feed (and speaks a brief once-per-draft silent TTS cue) so full-duplex AI turn-taking doesn't assume you stopped responding.
- **Gallery Photo & Video Streaming (`Media`):** Select any photo or video via Android Photo Picker (`ActivityResultContracts.PickVisualMedia`) and stream it straight through the live camera channel with **`Crop: Fit / Fill`**, **`Play / Pause`**, **`Replay`**, and **`Loop: OFF / ON`** (defaults to play-once so Emma/Nora receives a clean end-of-turn pause to reply).
- **Instant Real Camera Switching (`Front` | `Back`):** Switch back to your physical Front or Back camera anytime mid-call without dropping the LiveKit WebRTC session.

### 2. 3-Way Virtual Microphone & Silent TTS Mixer (`Silent TTS` | `Mic + TTS` | `Real Mic`)
- **Offline Silent Text-to-Speech (`Male` | `Female`):** Synthesizes typed messages on-device using Android's `TextToSpeech.synthesizeToFile()` (automatically picking installed offline English Male or Female voices, with pitch fallback) and injects WAV audio into a 48 kHz Web Audio API `MediaStreamAudioDestinationNode` — **zero speaker output in your room**.
- **Synced Video Audio (`Vid Audio: ON/OFF`):** Decodes picked video audio into an anti-phase-safe, RMS-loudness-normalized mono PCM buffer injected directly into the exact same WebRTC audio channel as TTS (with automatic ducking whenever TTS speaks).
- **Flexible Voice Routing:** Keep your physical microphone completely **OFF** in **Silent TTS**, blend live speech + typed TTS in **Mic + TTS**, or use **Real Mic** directly.

### 3. Call-First Native Jetpack Compose UI
- **Freely Movable Floating Capsule:** Docked cleanly in the top header bar beside the profile avatar by default (`⋮⋮ ● TEXT · TTS ▾` with live `LIVE` / `TTS` / `VID AUD` badges) and draggable anywhere across the screen (`Reset Capsule Position` in `⋮`).
- **App Dark Mode & Light Mode:** Instant zero-restart switching across onboarding, floating capsule, bottom control drawer, system status/navigation bars, and WebView algorithmic darkening.
- **4-Page Interactive Onboarding:** Guided setup with live theme preview, Male/Female TTS picker, header capsule preview, and permission check (re-openable anytime from `⋮ → App Guide (Onboarding)`).

---

## Quick Controls Reference

| Control | Location | Behavior |
| --- | --- | --- |
| **Floating Capsule** | Top header bar (draggable anywhere) | Tap to expand/collapse the bottom control drawer; drag anywhere on screen. |
| **`Text` / `Media` / `Front` / `Back`** | Drawer Row 1 | Instant mid-call video source switcher. Stops physical camera in `Text` and `Media` modes. |
| **`Silent TTS` / `Mic + TTS` / `Real Mic`** | Drawer Row 2 (left) | Switches call audio routing. Stops physical microphone in `Silent TTS` mode. |
| **`Male` / `Female`** | Drawer Row 2 (right) | Switches offline Silent TTS voice gender instantly. |
| **`Pick Photo` / `Pick Video`** | Media Bar / Utility Row | Streams a gallery image or video directly through the virtual camera feed. |
| **`Pause` / `Replay` / `Loop` / `Vid Audio`** | Media Bar (video selected) | Controls video playback, replay from `0:00`, optional looping, and synced silent video audio. |
| **`Wait: ON / OFF`** | Utility Row | Shows `"Writing... Please wait"` on video (+ once-per-draft silent TTS cue) while composing. |
| **`App: Dark / Light`** | Utility Row & `⋮` Menu | Toggles Dark / Light theme across native controls, system bars, and WebView live. |
| **`Card: Dark / Light / Hi-Con`** | Utility Row | Cycles the visual color theme of the virtual text camera card. |
| **`Mode: Send` / `Live: ON`** | Utility Row | Compose first then tap **Speak/Send**, or stream every keystroke live. |

---

## How It Works (Technical Architecture)

For Android & WebRTC developers interested in how no-root WebView virtual camera and audio injection works:

1. **Document-Start `getUserMedia` Interception (`virtual_cam_hook.js`):** Injected via `WebViewCompat.addDocumentStartJavaScript` strictly scoped to `https://app.nuancelabs.ai` so `navigator.mediaDevices.getUserMedia` and `enumerateDevices` are wrapped **before** `webrtc-adapter` and **LiveKit** initialize.
2. **Persistent `960×720` 30 FPS Video Compositor:** Routes `constraints.video` through a DOM-attached, CPU-backed HTML5 `<canvas>` (`willReadFrequently: true`) driven by a `setInterval` heartbeat + explicit `CanvasCaptureMediaStreamTrack.requestFrame()` calls so frames never stall on mobile GPUs or when the keyboard opens.
3. **48 kHz Web Audio Virtual Microphone:** Routes `constraints.audio` through `AudioContext.createMediaStreamDestination()` mixing offline `TextToSpeech.synthesizeToFile()` WAV buffers, RMS-normalized mono video PCM buffers, and optional live mic tracks seamlessly without touching device speakers.
4. **Same-Origin Local Media Server (`NuanceWebViewManager.kt`):** Stages Android Photo Picker URIs into private cache and serves them same-origin via `shouldInterceptRequest` (`200 OK` + capped 2 MB `RandomAccessFile` HTTP `206 Partial Content` chunks) to avoid FUSE descriptor timeouts and cross-origin canvas tainting.
5. **Origin-Scoped Native Bridge:** Uses `WebViewCompat.addWebMessageListener` restricted solely to `https://app.nuancelabs.ai` alongside modal popup WebView support for OAuth sign-in and Turnstile challenges.

---

## Permissions & Hardware Privacy

| Permission | Purpose | Hardware Privacy Guarantee |
| --- | --- | --- |
| `INTERNET` | Loads `https://app.nuancelabs.ai/` and LiveKit WebRTC call sessions. | Zero analytics, zero telemetry, zero third-party tracking servers. |
| `CAMERA` | Grants WebView WebRTC video access and optional Front/Back camera switching. | Physical camera tracks are immediately `.stop()`ped in **Text** and **Media** modes. |
| `RECORD_AUDIO` | Grants WebView WebRTC audio access and optional `Mic + TTS` / `Real Mic` modes. | Physical microphone tracks are immediately `.stop()`ped in **Silent TTS** mode. |
| `MODIFY_AUDIO_SETTINGS` | Enables clean WebRTC audio routing during live calls. | Offline TTS & video audio stay strictly inside WebRTC (zero speaker playback). |

- **100% On-Device Processing:** All text rendering, offline TTS synthesis, and media staging stay inside the app's private local cache and are cleaned up automatically.

---

## Frequently Asked Questions (FAQ)

### Is there an official Android app or APK for Nuance Labs (Emma & Nora AI)?
No — Nuance Labs currently offers Emma and Nora as a web preview at `app.nuancelabs.ai`. **NoraAI TextCam** is an independent, open-source Android client built specifically to add virtual camera, media sharing, and silent TTS controls on top of the web experience.

### Can I talk to Emma or Nora AI without showing my face or turning on my real camera?
Yes. In **Text** or **Media** mode, your physical camera sensor is completely stopped, and the call receives either your crisp **Virtual Text Camera** feed or your chosen gallery photo/video.

### Can I type / text to Emma and Nora instead of speaking out loud?
Yes. Switch audio to **Silent TTS**, pick **Male** or **Female**, type your message, and tap **Speak**. Your phone synthesizes the voice offline and feeds it directly into the WebRTC call while keeping your room completely silent.

### Can I show photos and videos (with audio) to Emma and Nora on Android?
Yes. Tap **Media** (or **Photo** / **Video** in the bottom bar) to pick any image or video from your gallery. Videos stream through the camera feed at 30 FPS while their audio track is normalized to mono and routed directly into the call audio channel (`Vid Audio: ON`).

### Does NoraAI TextCam require root, Xposed, or Shizuku?
No. Everything runs inside standard Android WebView + Jetpack Compose on unrooted stock Android 8.0+ devices.

### Why does a video pause after finishing once (`Loop: OFF`)?
Full-duplex audiovisual AI models wait for a brief silence boundary before responding. Playing a clip once by default gives Emma or Nora a clean pause to react immediately; you can tap **Replay** or toggle **Loop: ON** anytime.

### Does this app collect my camera, voice, photos, or Google login data?
No. The app has no backend server and collects zero telemetry. Login cookies stay strictly inside your device's Android WebView storage, and staged media files are kept locally in private cache and deleted on switch or exit.

---

## Project Structure

```text
.
├── .github/
│   ├── ISSUE_TEMPLATE/           # Bug report & feature request templates
│   └── workflows/android-ci.yml  # GitHub Actions CI build workflow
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
├── docs/
│   ├── social-preview.png / .svg # Repository hero banner & social preview
│   └── screenshots/              # Studio-framed app preview screenshots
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
# Or build the release APK:
./gradlew assembleRelease
```

**Windows (PowerShell / CMD):**
```powershell
git clone https://github.com/Shroud15/NoraAI-TextCam.git
cd NoraAI-TextCam
.\gradlew.bat assembleDebug
```

Output APKs:
- Release: `app/build/outputs/apk/release/app-release.apk`
- Debug: `app/build/outputs/apk/debug/app-debug.apk`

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
