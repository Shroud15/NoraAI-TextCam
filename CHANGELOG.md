# Changelog

All notable changes to **NoraAI TextCam** are documented in this file.

## [1.0.0] - 2026-12-13

### Added
- Full-screen Android WebView client for `https://app.nuancelabs.ai/` with runtime Camera & Microphone permission handling and OAuth popup support.
- Document-start virtual camera compositor (`960×720` @ 30 FPS) with live mid-call switching across **Text**, **Media (Photos & Videos)**, **Front**, and **Back** cameras.
- 48 kHz Web Audio virtual microphone mixer supporting **Silent TTS**, **Mic + TTS**, and **Real Mic** with selectable offline **Male / Female** TTS voices.
- Local Photo & Video streaming via Android Photo Picker with Fit/Fill crop, Play/Pause, Replay, optional Loop, and mono RMS-normalized synced video audio routed through the TTS WebRTC channel.
- Automatic `"Writing... Please wait"` video indicator and once-per-draft silent TTS gap-filler (`Wait: ON/OFF`).
- Freely movable header-docked floating capsule with persisted drag coordinates and `Reset Capsule Position`.
- Instant **App Dark Mode / Light Mode** toggle across native UI, onboarding, system bars, and WebView algorithmic darkening.
- 4-page interactive first-launch onboarding walkthrough.
- Adaptive dark dual-wave launcher icon.

---

Licensed under the [MIT License](LICENSE).
