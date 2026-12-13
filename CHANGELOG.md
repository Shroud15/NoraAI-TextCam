# Changelog

All notable changes to **NoraAI TextCam** (unofficial Android app for Nuance Labs — Emma & Nora AI at `app.nuancelabs.ai`) are documented in this file.

## [1.0.0] - 2026-12-13

### Added
- Full-screen, no-root Android WebView client for **Nuance Labs (`https://app.nuancelabs.ai/` — Emma AI & Nora AI)** with runtime Camera & Microphone permission handling and OAuth popup support.
- Document-start WebRTC virtual camera compositor (`960×720` @ 30 FPS `canvas.captureStream()`) with seamless mid-call switching across **Virtual Text**, **Media (Gallery Photos & Videos)**, **Front Camera**, and **Back Camera** (physical camera stopped in Text and Media modes).
- 48 kHz Web Audio API virtual microphone (`MediaStreamAudioDestinationNode`) supporting **Offline Silent TTS**, **Mic + TTS**, and **Real Mic**, with selectable **Male / Female** offline Android TTS voices and zero speaker playback.
- Local Photo & Video streaming via Android Photo Picker with Fit/Fill crop, Play/Pause, Replay, optional Loop (play-once default for full-duplex AI turn-taking), and mono RMS-normalized synced video audio routed into the WebRTC audio channel.
- Automatic `"Writing... Please wait"` video indicator and once-per-draft silent TTS gap-filler (`Wait: ON/OFF`).
- Freely movable header-docked floating capsule with persisted drag coordinates and `Reset Capsule Position`.
- Instant **App Dark Mode / Light Mode** toggle across native UI, onboarding, system bars, and WebView algorithmic darkening.
- 4-page interactive first-launch onboarding walkthrough.
- Adaptive dark dual-wave launcher icon.
- Pre-built **Release APK** (`NoraAI-TextCam-v1.0.0-release.apk`) and **Debug APK** (`NoraAI-TextCam-v1.0.0-debug.apk`) with SHA-256 & MD5 checksums.

---

Licensed under the [MIT License](LICENSE).
