<p align="center">
  <img src="docs/banner.png" alt="NoraAI TextCam — Open-Source No-Root Android App for Nuance Labs (Emma &amp; Nora AI) with Virtual Text Camera, Media Streaming, and Offline Silent TTS" width="100%" />
</p>

<h1 align="center">NoraAI TextCam</h1>

<p align="center">
  <strong>Open-source, no-root Android client for Nuance Labs (Emma &amp; Nora AI / Nuplex) — video call without showing your face or speaking out loud.</strong>
</p>

<p align="center">
  <a href="https://github.com/Shroud15/NoraAI-TextCam/releases/latest">
    <img src="https://img.shields.io/github/v/release/Shroud15/NoraAI-TextCam?color=22C55E&label=Latest%20Release" alt="Latest Release" />
  </a>
  <a href="https://github.com/Shroud15/NoraAI-TextCam/releases">
    <img src="https://img.shields.io/github/downloads/Shroud15/NoraAI-TextCam/total?color=38BDF8&label=Downloads" alt="Total APK Downloads" />
  </a>
  <a href="https://github.com/Shroud15/NoraAI-TextCam/actions/workflows/android-ci.yml">
    <img src="https://github.com/Shroud15/NoraAI-TextCam/actions/workflows/android-ci.yml/badge.svg" alt="Android CI Build" />
  </a>
  <a href="https://shroud15.github.io/NoraAI-TextCam/">
    <img src="https://img.shields.io/badge/Website-Live%20Page-0EA5E9?logo=githubpages&logoColor=white" alt="Project Website" />
  </a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Shroud15/NoraAI-TextCam">
    <img src="https://img.shields.io/badge/Obtainium-Auto--Update-8B5CF6?logo=android&logoColor=white" alt="Add to Obtainium" />
  </a>
  <br />
  <img src="https://img.shields.io/badge/Android-8.0%E2%80%9316%2B%20(No%20Root)-3DDC84?logo=android&logoColor=white" alt="Android 8.0 to 16+ No Root" />
  <img src="https://img.shields.io/badge/Privacy-Zero%20Trackers%20%C2%B7%20On--Device-0EA5E9" alt="Zero Trackers On-Device Privacy" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-38BDF8.svg" alt="MIT License" />
  </a>
</p>

---

**NoraAI TextCam** is a free, open-source, **no-root Android app (APK)** for **[Nuance Labs (`app.nuancelabs.ai`)](https://app.nuancelabs.ai/)** that lets you video call **Emma AI** and **Nora AI** (powered by the **Nuplex** full-duplex audiovisual model) with full camera and microphone privacy. Swap live mid-call between a **WebRTC Virtual Text Camera**, **Gallery Photos & Videos** (with synced silent audio), or your physical **Front / Back Camera**, paired with an **Offline Silent Text-to-Speech (TTS) virtual microphone** that injects Male or Female voice directly into LiveKit with **zero speaker sound in your room**.

> **Disclaimer:** NoraAI TextCam is an independent, unofficial open-source accessibility and privacy client. It is not affiliated with, endorsed by, or sponsored by Nuance Labs.

---

## Why Use NoraAI TextCam? (Problem & Solution)

Nuance Labs' **Emma** and **Nora** AI personas run as a real-time browser video call at `app.nuancelabs.ai` with **no official Android app** and **no built-in text chat box**. That creates real friction for everyday users:

| Common Problem on `app.nuancelabs.ai` | How NoraAI TextCam Solves It (No Root Needed) |
| --- | --- |
| **Can't speak out loud** in quiet rooms, public transit, shared offices, or late at night | **Offline Silent TTS Virtual Microphone (`Male` / `Female`):** Type your reply and tap **Speak** — Android synthesizes voice locally and injects it straight into WebRTC while your phone speaker stays completely silent and your real mic stays **OFF**. |
| **Don't want to expose your face or room** on a live AI webcam call | **Virtual Text Camera (`960×720` @ 30 FPS):** Replaces your webcam feed with crisp, high-contrast wrapped text while your physical Android camera hardware is immediately `.stop()`ped. |
| **Nuplex interrupts while you think or type** (full-duplex turn-taking) | **Auto `"Writing... Please wait"` Gap-Filler (`Wait: ON`):** Automatically displays an animated writing card on video and speaks a brief once-per-draft silent TTS cue so Emma or Nora waits patiently while you compose. |
| **Can't show gallery photos or videos** directly to visual AI on mobile | **Local Photo & Video Streaming (`Media`):** Pick any photo or video via Android Photo Picker and stream it through the camera feed at 30 FPS with mono RMS-normalized video audio routed cleanly into the call (defaults to play-once so the AI gets a clean silence boundary to reply). |
| **Want real-time AI video calls as a non-verbal or speech-impaired user** | **AAC & Accessibility-First Design:** Combines visual text cards, 1-tap quick replies, High-Contrast yellow-on-black theme, and offline speech synthesis into one frictionless call interface. |
| **System-wide Android virtual cameras require Root / Magisk / LSPosed** | **100% No-Root WebView WebRTC Architecture:** Intercepts `getUserMedia` at document start strictly inside the `app.nuancelabs.ai` WebView — zero root, zero Xposed, zero Shizuku, zero Overlay permission. |

---

## App Previews

<table width="100%">
  <tr>
    <td width="50%" align="center" valign="top">
      <a href="docs/screenshots/01-home-capsule.png">
        <img src="docs/screenshots/01-home-capsule.png" alt="NoraAI TextCam Android Home Screen — Movable floating status capsule docked neatly beside the Nuance Labs preview header for Emma AI and Nora AI without obstructing the interface" width="100%" />
      </a>
      <br />
      <strong>1. Docked Header Capsule</strong><br />
      <sub>Movable quick status pill docked beside the top header bar.</sub>
    </td>
    <td width="50%" align="center" valign="top">
      <a href="docs/screenshots/02-textcam-standby.png">
        <img src="docs/screenshots/02-textcam-standby.png" alt="NoraAI TextCam Live Video Call Standby — Virtual Text Camera streaming Listening standby card to Nora AI over LiveKit WebRTC while the physical Android camera stays completely turned off" width="100%" />
      </a>
      <br />
      <strong>2. Virtual TextCam Active</strong><br />
      <sub>Physical camera hardware stays off during a live call.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <a href="docs/screenshots/03-control-drawer.png">
        <img src="docs/screenshots/03-control-drawer.png" alt="NoraAI TextCam Jetpack Compose Control Drawer — Live 4-way camera switcher for Text, Media, Front, and Back cameras alongside Silent TTS Male and Female voice controls, quick-reply chips, and message composer" width="100%" />
      </a>
      <br />
      <strong>3. Controls &amp; Silent TTS</strong><br />
      <sub>Switch cams, media, Male/Female Silent TTS, quick replies &amp; theme.</sub>
    </td>
    <td width="50%" align="center" valign="top">
      <a href="docs/screenshots/04-live-text-feed.png">
        <img src="docs/screenshots/04-live-text-feed.png" alt="NoraAI TextCam Live Text Broadcast — Crisp auto-sized high-contrast typed message streamed at 30 FPS through the WebRTC virtual text camera paired with silent offline TTS voice injection" width="100%" />
      </a>
      <br />
      <strong>4. Live Text Broadcast</strong><br />
      <sub>Crisp 30 FPS text feed paired with silent voice audio.</sub>
    </td>
  </tr>
</table>

<p align="center">
  <sub>Tap any screenshot above to view full resolution.</sub>
</p>

---

## Key Features

### 1. 4-Way Live Virtual Camera & Media Switcher (`Text` | `Media` | `Front` | `Back`)
- **Virtual Text Camera (`Text`):** Renders auto-sized, word-wrapped text onto a persistent `960×720` @ 30 FPS canvas stream (`Dark`, `Light`, and `Hi-Con` yellow-on-black themes; `Auto / S / M / L` font size; horizontal `Flip` toggle; `Mode: Send` or `Live: ON` keystroke streaming). Physical camera tracks are immediately stopped.
- **Gallery Photo & Video Streaming (`Media`):** Pick any image (`JPG`, `PNG`, `WebP`) or video (`MP4`, `WebM`, `MKV`) using Android's privacy-preserving Photo Picker (`PickVisualMedia` — no broad storage permissions). Supports `Crop: Fit / Fill`, `Play / Pause`, `Replay`, and `Loop: OFF / ON` (defaults to play-once for clean full-duplex pauses).
- **Seamless Real Camera Toggle (`Front` | `Back`):** Switch to your physical Front or Back camera anytime mid-call without dropping the LiveKit WebRTC connection.

### 2. 3-Way Virtual Microphone & Offline Silent TTS Mixer (`Silent TTS` | `Mic + TTS` | `Real Mic`)
- **Offline Silent Text-to-Speech (`Male` | `Female`):** Synthesizes typed messages on-device with Android `TextToSpeech.synthesizeToFile()` (prioritizing installed offline English Male/Female voices with automatic pitch fallback) and feeds WAV audio directly into a 48 kHz Web Audio `MediaStreamAudioDestinationNode` — **zero sound from your phone speakers**.
- **Synced Mono Video Audio (`Vid Audio: ON / OFF`):** Decodes selected video clips (up to 80 MB) into an anti-phase-safe, RMS-loudness-normalized mono PCM buffer injected into the exact same WebRTC audio channel as TTS — with automatic ducking (`0.12` gain) whenever TTS speaks. Larger videos fall back gracefully to direct HTTP 206 streaming.
- **Hardware Mic Isolation:** Physical microphone tracks are immediately `.stop()`ped in `Silent TTS` mode. Switch to `Mic + TTS` to mix live speech with typed TTS, or `Real Mic` for normal voice calls.

### 3. Call-First Native Jetpack Compose UI
- **Automatic `"Writing... Please wait"` Gap-Filler (`Wait: ON / OFF`):** Shows an animated typing card on video (or compact overlay over Media/Camera) and plays a once-per-draft silent TTS cue (`"Writing, please wait."`) after 650 ms while you type.
- **7 Built-In Quick-Reply Chips:** One-tap replies like *"Hi, I can't talk right now so I'm typing to you"*, *"Look at what I'm showing you on my camera"*, *"One second please"*, and *"Can you repeat that?"*.
- **Freely Movable Floating Capsule:** Compact top-bar pill (`⋮⋮ ● TEXT · TTS ▾` with live `LIVE` / `TTS` / `VID AUD` badges) draggable anywhere on screen (`⋮ → Reset Capsule Position`).
- **Instant App Dark & Light Mode:** Zero-restart switching across native Compose controls, onboarding, system status/navigation bars, and WebView algorithmic darkening.
- **4-Page Interactive Onboarding:** Guided first-launch setup for theme, Male/Female Silent TTS, capsule controls, and Camera/Mic permissions (re-open anytime from `⋮ → App Guide (Onboarding)`).

---

## Download & Install (Android APK)

Requires **Android 8.0 (Oreo / API 26) or newer** — **no root required**.

### Option 1: Direct APK from GitHub Releases
1. Download the latest release APK from **[GitHub Releases](https://github.com/Shroud15/NoraAI-TextCam/releases/latest)**.
2. Allow **Install unknown apps** for your browser or file manager if prompted, then install.
3. Open **NoraAI TextCam**, complete the 4-step onboarding (pick **Dark / Light Mode**, choose **Male / Female Silent TTS**, and grant **Camera & Microphone** permissions), sign in to `app.nuancelabs.ai`, and start calling **Nora** or **Emma**.

### Option 2: Auto-Updates with Obtainium (Recommended for FOSS Users)
Tap the badge below to add **NoraAI TextCam** directly into **[Obtainium](https://github.com/ImranR98/Obtainium)** for automatic GitHub release notifications and updates:

<p>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Shroud15/NoraAI-TextCam">
    <img src="https://img.shields.io/badge/Install%20%26%20Update%20via-Obtainium-8B5CF6?style=for-the-badge&logo=android&logoColor=white" alt="Install and Update NoraAI TextCam via Obtainium" />
  </a>
</p>

---

## How NoraAI TextCam Compares

| Capability | Mobile Browser (`app.nuancelabs.ai`) | Root Virtual Cam Modules (Magisk / LSPosed) | **NoraAI TextCam** |
| --- | --- | --- | --- |
| **No Root / Locked Bootloader** | Yes | No (requires unlocked bootloader & root) | **Yes (100% stock Android)** |
| **Virtual Text Camera (Real Cam OFF)** | No | No | **Yes (`960×720` @ 30 FPS)** |
| **Offline Silent TTS Virtual Mic** | No | No | **Yes (Male/Female, zero speaker sound)** |
| **Stream Gallery Photos & Videos** | No | Video only (often no synced audio) | **Yes (Photos + Videos + RMS-normalized audio)** |
| **Auto `"Writing... Please wait"` Cue** | No | No | **Yes (Visual + Silent TTS)** |
| **Instant Mid-Call Source Switching** | Front/Back only | Usually requires app restart | **Yes (`Text` / `Media` / `Front` / `Back`)** |
| **Open Source & Zero Trackers** | Proprietary web page | Varies | **Yes (MIT License, auditable code)** |

---

## Supported Devices, Requirements & OEM Tips

### Requirements

| Component | Requirement / Notes |
| --- | --- |
| **Android Version** | Android 8.0 (API 26) through Android 16+ (`targetSdk = 36`) |
| **Android System WebView** | Up-to-date Chromium-based **Android System WebView** (or Trichrome/Vanadium WebView) with WebRTC & `DOCUMENT_START_SCRIPT` support |
| **Offline Text-to-Speech** | Any Android TTS engine (e.g., **Speech Recognition & Synthesis from Google**, **SherpaTTS**, **RHVoice**, or **eSpeak NG**) |
| **Nuance Labs Account** | Sign in directly inside the app's WebView (full OAuth popup & Turnstile support) |

### OEM & Custom ROM Tips

- **Google Pixel / Stock Android:** Works out of the box. For crispest Male & Female Silent TTS voices, check *Settings → System → Languages → Text-to-speech output* and ensure English offline voice data is installed.
- **Samsung One UI:** Samsung ships both Samsung TTS and Google Speech Services. If Male/Female switching sounds identical, switch the preferred engine under *Settings → General management → Text-to-speech* to **Speech Recognition and Synthesis from Google** (or install **SherpaTTS** / **RHVoice**).
- **Xiaomi (HyperOS / MIUI):** Set battery mode to **No restrictions** for your chosen TTS engine under *Settings → Additional settings → Accessibility → Text-to-speech output* so HyperOS doesn't kill TTS synthesis during longer calls.
- **OnePlus / OPPO / Realme (OxygenOS / ColorOS) & Vivo / iQOO (FuntouchOS / OriginOS):** Keep **Android System WebView** updated via Play Store or Aurora Store for optimal WebRTC video encoding and hardware H.264/VP8 stability.
- **GrapheneOS / CalyxOS / De-Googled Android:** Works cleanly without Google Play Services! Install an open-source offline TTS engine such as **SherpaTTS** (Piper neural voices), **RHVoice**, or **eSpeak NG** from F-Droid/Obtainium and select it in *Settings → System → Languages & region → Speech → Text-to-speech output*.

---

## Quick Controls Reference

| Control | Location | Behavior |
| --- | --- | --- |
| **Floating Capsule** | Top header bar (draggable anywhere) | Tap to open/close the bottom control drawer; drag anywhere on screen. |
| **`Text` / `Media` / `Front` / `Back`** | Drawer Row 1 | Instant mid-call video source switcher. Stops physical camera in `Text` and `Media` modes. |
| **`Silent TTS` / `Mic + TTS` / `Real Mic`** | Drawer Row 2 (left) | Switches call audio routing. Stops physical microphone in `Silent TTS` mode. |
| **`Male` / `Female`** | Drawer Row 2 (right) | Switches offline Silent TTS voice gender instantly. |
| **`Pick Photo` / `Pick Video`** | Media Bar / Utility Row | Streams a gallery image or video through the virtual camera feed via Android Photo Picker. |
| **`Pause` / `Replay` / `Loop` / `Vid Audio`** | Media Bar (when video selected) | Controls video playback, replay from `0:00`, optional looping, and synced silent video audio. |
| **`Wait: ON / OFF`** | Utility Row | Shows `"Writing... Please wait"` on video (+ once-per-draft silent TTS cue) while composing. |
| **`App: Dark / Light`** | Utility Row & `⋮` Menu | Toggles Dark / Light theme across native Compose UI, system bars, and WebView live. |
| **`Card: Dark / Light / Hi-Con`** | Utility Row | Cycles the color theme of the virtual text camera card. |
| **`Size: Auto / S / M / L`** & **`Flip`** | Utility Row | Adjusts virtual text camera font sizing or mirrors video horizontally. |
| **`Mode: Send` / `Live: ON`** | Utility Row | Compose first then tap **Speak/Send**, or stream every keystroke live onto video. |
| **`⋮` Overflow Menu** | Bottom-right of Utility Row | Theme switch, App Guide (Onboarding), Reset Capsule Position, Photo/Video picker, Reload, Go Home, Clear Text, Clear Cache & Reload. |

---

## How It Works (Technical Architecture)

For Android and WebRTC developers interested in how no-root WebView virtual camera and silent audio injection works:

1. **Document-Start `getUserMedia` Interception (`virtual_cam_hook.js`):** Injected via `WebViewCompat.addDocumentStartJavaScript` strictly scoped to `https://app.nuancelabs.ai` so `navigator.mediaDevices.getUserMedia` and `enumerateDevices` are wrapped **before** `webrtc-adapter` and **LiveKit** initialize.
2. **Persistent `960×720` 30 FPS Video Compositor:** Routes `constraints.video` through a DOM-attached, CPU-backed HTML5 `<canvas>` (`willReadFrequently: true`) driven by a `setInterval` heartbeat plus explicit `CanvasCaptureMediaStreamTrack.requestFrame()` calls so frames never stall on mobile GPUs or when the keyboard opens.
3. **48 kHz Web Audio Virtual Microphone:** Routes `constraints.audio` through `AudioContext.createMediaStreamDestination()` mixing offline `TextToSpeech.synthesizeToFile()` WAV buffers, anti-phase-safe RMS-normalized mono video PCM buffers, and optional live microphone tracks without outputting audio to device speakers.
4. **Same-Origin Local Media Server (`NuanceWebViewManager.kt`):** Stages Android Photo Picker URIs into private app cache and serves them same-origin via `shouldInterceptRequest` (`200 OK` + capped 2 MB `RandomAccessFile` HTTP `206 Partial Content` chunks) to avoid FUSE descriptor timeouts and cross-origin canvas tainting.
5. **Origin-Scoped Native Bridge & OAuth Support:** Uses `WebViewCompat.addWebMessageListener` restricted exclusively to `https://app.nuancelabs.ai`, Chrome Mobile UA & `Sec-CH-UA` brand normalization, `WEB_AUTHENTICATION_SUPPORT_FOR_APP`, and a fullscreen modal popup WebView for OAuth sign-in and Turnstile challenges.

---

## Permissions, Privacy & Security

NoraAI TextCam requests **only 4 standard permissions** — zero storage permissions (`READ_MEDIA_*` / `READ_EXTERNAL_STORAGE`), zero Accessibility Service, zero Draw-Over-Other-Apps (`SYSTEM_ALERT_WINDOW`), and zero root/Shizuku privileges:

| Permission | Purpose | Hardware & Privacy Guarantee |
| --- | --- | --- |
| `INTERNET` | Loads `https://app.nuancelabs.ai/` and LiveKit WebRTC call sessions (`usesCleartextTraffic="false"`). | Zero developer servers, zero analytics, zero ad SDKs, zero third-party trackers. |
| `CAMERA` | Grants WebView WebRTC video permission and optional Front/Back camera switching. | Physical camera tracks are immediately `.stop()`ped in **Text** and **Media** modes. |
| `RECORD_AUDIO` | Grants WebView WebRTC audio permission and optional `Mic + TTS` / `Real Mic` modes. | Physical microphone tracks are immediately `.stop()`ped in **Silent TTS** mode. |
| `MODIFY_AUDIO_SETTINGS` | Enables clean WebRTC audio routing during live calls. | Offline TTS and video audio stay strictly inside WebRTC (zero phone speaker playback). |

- **100% On-Device Hook & Synthesis:** Text rendering, offline TTS synthesis, and media staging stay exclusively inside the app's private cache directory and are cleaned up automatically on switch or exit.
- **Clean FOSS Binary:** `dependenciesInfo` is disabled (`includeInApk = false`, `includeInBundle = false`), stripping Google Play's encrypted `DEPENDENCY_INFO_BLOCK` for clean FOSS scanner verification.
- **Production Release Signing (`v1.1.0+`):** Release APKs are signed with a dedicated **4,096-bit RSA (`SHA256withRSA`)** key with published `SHA256SUMS.txt`. *(Upgrading from debug-signed `v1.0.0` requires a one-time uninstall before installing `v1.1.0+`.)*
  - **Signing Certificate SHA-256:** `6B:B2:08:E7:7C:F9:E5:8E:4F:AE:6D:17:5B:FC:0F:A1:BA:4F:7A:5E:6E:6D:2B:16:17:DD:F1:7A:D3:1F:51:BB`
  - **Verify locally:** `sha256sum -c SHA256SUMS.txt` and `apksigner verify --print-certs NoraAI-TextCam-v1.1.0-release.apk`
- **Third-Party Service Note:** Because this app is a client for `https://app.nuancelabs.ai/`, any live video/audio stream you intentionally transmit during a call is sent directly to Nuance Labs under your own session and subject to Nuance Labs' privacy policy.
- **Security Policy:** See [SECURITY.md](SECURITY.md) for vulnerability reporting and full verification details.

---

## Frequently Asked Questions (FAQ) & Troubleshooting

### Is there an official Android app or APK for Nuance Labs (Emma & Nora AI)?
No — Nuance Labs offers Emma and Nora as a web preview at `app.nuancelabs.ai`. **NoraAI TextCam** is an independent, open-source Android client built specifically to add a virtual text/media camera and offline silent TTS microphone on top of the web experience.

### Can I talk to Emma or Nora AI without showing my face or turning on my real camera?
Yes. In **Text** or **Media** mode, your physical camera sensor is completely stopped (`.stop()`), and the WebRTC call receives either your crisp **Virtual Text Camera** feed or your chosen gallery photo/video.

### Can I type / text to Emma and Nora instead of speaking out loud?
Yes. Keep audio set to **Silent TTS**, pick **Male** or **Female**, type your message, and tap **Speak**. Your phone synthesizes speech offline and injects it straight into the LiveKit audio stream while your room remains completely silent.

### Can I show photos and videos (with audio) to Emma and Nora on Android?
Yes. Tap **Media** (or **Photo** / **Video** in the bottom utility bar) to pick any image or video from your gallery. Videos stream through the virtual camera at 30 FPS while their audio track is normalized to mono and piped directly into the call (`Vid Audio: ON`).

### Does NoraAI TextCam require root, Magisk, LSPosed/Xposed, or Shizuku?
No. Everything runs inside standard Android WebView + Jetpack Compose on unrooted stock Android 8.0–16+ devices.

### Why does a video pause after playing once (`Loop: OFF`)?
Full-duplex audiovisual AI models (Nuplex) listen for a brief silence boundary before responding. Playing a clip once by default gives Emma or Nora a clean pause to react immediately; tap **Replay** or toggle **Loop: ON** anytime.

### Male and Female Silent TTS voices sound the same — how do I fix it?
Your device likely only has one offline English voice installed (the app automatically applies a pitch fallback). Open Android **Text-to-speech output** settings and install additional English voice packs in Google Speech Services, or switch to an offline neural TTS engine like **SherpaTTS** or **RHVoice**.

### Sign-in or call video isn't loading — what should I check?
1. Update **Android System WebView** to the latest version.
2. Open the `⋮` menu in the control drawer and tap **Clear Cache & Reload**.
3. Ensure both **Camera** and **Microphone** permissions are granted (required by WebView before `getUserMedia` can open even virtual streams).

---

## Project Structure

```text
.
├── .github/
│   ├── ISSUE_TEMPLATE/           # Bug report & feature request templates
│   └── workflows/
│       ├── android-ci.yml        # Signed FOSS APK builds, verification & tag releases
│       └── pages.yml             # Zero-duplication GitHub Pages landing site deploy
├── app/
│   ├── README.md                 # Module-level architecture & bridge documentation
│   ├── build.gradle.kts          # Gradle config (compileSdk 36, minSdk 26, FOSS signing)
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
│   ├── banner.png                # 1600×800 studio hero banner
│   ├── social-preview.png / .svg # 1280×640 GitHub Social Preview & vector master
│   └── screenshots/              # Studio-framed app preview screenshots
├── fastlane/
│   └── metadata/android/en-US/   # Store metadata, changelogs, 512px icon & 1024×500 graphic
├── site/
│   ├── index.html                # SEO-optimized zero-tracker GitHub Pages landing page
│   ├── robots.txt
│   └── sitemap.xml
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
