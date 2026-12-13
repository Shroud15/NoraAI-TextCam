# Changelog

All notable changes to **NoraAI TextCam** — the open-source, no-root Android app (APK) for **Nuance Labs (`app.nuancelabs.ai` — Emma AI & Nora AI / Nuplex)** — are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-13

### Added
- Full-screen, no-root Android WebView client for **Nuance Labs (`https://app.nuancelabs.ai/` — Emma AI & Nora AI / Nuplex)** with runtime Camera & Microphone permission handling, Chrome Mobile UA / `Sec-CH-UA` normalization, and fullscreen OAuth popup support.
- Document-start WebRTC virtual camera compositor (`960×720` @ 30 FPS `canvas.captureStream()`) with seamless mid-call switching across **Virtual Text**, **Media (Gallery Photos & Videos)**, **Front Camera**, and **Back Camera** (physical camera tracks immediately stopped in Text and Media modes).
- 48 kHz Web Audio API virtual microphone (`MediaStreamAudioDestinationNode`) supporting **Offline Silent TTS**, **Mic + TTS**, and **Real Mic**, with selectable **Male / Female** offline Android TTS voices and zero device speaker playback.
- Local Photo & Video streaming via Android Photo Picker (`PickVisualMedia`, zero broad storage permissions) with Fit/Fill crop, Play/Pause, Replay, optional Loop (play-once default for full-duplex turn-taking), and anti-phase-safe, mono RMS-normalized synced video audio routed into the LiveKit WebRTC audio channel.
- Automatic `"Writing... Please wait"` video indicator and once-per-draft silent TTS gap-filler (`Wait: ON / OFF`) plus 7 built-in 1-tap quick-reply chips.
- Freely movable top-bar floating capsule (`⋮⋮ ● TEXT · TTS ▾`) with `Reset Capsule Position`.
- Instant zero-restart **App Dark Mode / Light Mode** toggle across Jetpack Compose UI, onboarding, system bars, and WebView algorithmic darkening.
- 4-page interactive first-launch onboarding walkthrough (`⋮ → App Guide (Onboarding)`).
- Adaptive dark dual-wave launcher icon (`ic_launcher_background` + `ic_launcher_foreground`).
- Pre-built Release APK (`NoraAI-TextCam-v1.0.0-release.apk`) and Debug APK (`NoraAI-TextCam-v1.0.0-debug.apk`) with SHA-256 & MD5 checksums.

---

Licensed under the [MIT License](LICENSE).
