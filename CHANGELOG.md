# Changelog

All notable changes to **NoraAI TextCam** — the open-source, no-root Android app (APK) for **Nuance Labs (`app.nuancelabs.ai` — Emma AI & Nora AI / Nuplex)** — are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-12-13

> **One-Time Upgrade Note (v1.0.0 → v1.1.0):** Release APKs are now signed with a dedicated **4,096-bit RSA production release key** instead of the temporary debug key used in `v1.0.0`. If you already have `v1.0.0` installed, please **uninstall `v1.0.0` once** before installing `v1.1.0`. All future `1.1.0+` releases will upgrade in place automatically.

### Added
- **Production 4,096-bit RSA Release Signing & `SHA256SUMS.txt`:** Automated GitHub Actions release signing (with debug fallback for forks/PRs), automated `apksigner` & APK Signing Block verification, and public signing certificate SHA-256 fingerprint documented in `SECURITY.md` and `README.md`.
- **Clean FOSS Binary Build (`dependenciesInfo` Disabled):** Disabled Google Play's encrypted `DEPENDENCY_INFO_BLOCK` (`includeInApk = false`, `includeInBundle = false`) for clean IzzyOnDroid / F-Droid binary verification.
- **Fastlane Metadata (`fastlane/metadata/android/en-US/`):** Full store titles, descriptions, per-version changelogs, 512×512 vector app icon, 1024×500 feature graphic, and phone screenshots.
- **One-Tap Obtainium Auto-Update Integration:** Added `apps.obtainium.imranr.dev/redirect` links and badges in `README.md`, releases, and the project website.
- **GitHub Pages Landing Site (`site/`):** Responsive, zero-tracker landing page with JSON-LD (`SoftwareApplication` + `FAQPage`), Open Graph metadata, direct APK download, Obtainium install, screenshots, comparison table, OEM tips, and FAQ.
- **Upgraded 1600×800 Hero Banner & 1280×640 Social Preview:** Built faithfully from the app's exact adaptive launcher icon vectors.

### Changed
- Overhauled `README.md`, `SECURITY.md`, `CONTRIBUTING.md`, `app/README.md`, and `.github/ISSUE_TEMPLATE/` for clarity, OEM/offline TTS guidance, and search discoverability.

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
