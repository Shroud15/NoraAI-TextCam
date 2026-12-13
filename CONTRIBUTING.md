# Contributing to NoraAI TextCam

Thank you for helping improve **NoraAI TextCam** — the open-source, no-root Android virtual camera and offline silent TTS client for **Nuance Labs (Emma & Nora AI / Nuplex)**!

## Development Setup

1. Fork this repository and clone your fork:
   ```bash
   git clone https://github.com/Shroud15/NoraAI-TextCam.git
   cd NoraAI-TextCam
   ```
2. Install **JDK 17** and **Android SDK (API 36, `minSdk = 26`)**.
3. Verify the project builds cleanly:
   ```bash
   ./gradlew assembleDebug
   ```

## Pull Request Guidelines

- Keep changes focused, clean, and well-tested.
- Follow official Kotlin coding conventions (`kotlin.code.style=official`).
- Maintain strict **zero-tracker, on-device privacy**: do not add analytics, telemetry, ads, or proprietary SDKs.
- Keep `virtual_cam_hook.js` and `WebMessageListener` strictly origin-scoped to `https://app.nuancelabs.ai`.
- Never commit `local.properties`, signing keystores (`*.jks`, `*.keystore`, `*.p12`), `keystore.properties`, personal credentials, or compiled APKs.
- Keep `README.md`, `app/README.md`, `CHANGELOG.md`, and `SECURITY.md` synced whenever features, permissions, or architecture change.
- Test on a physical Android device when changing WebView behavior, `virtual_cam_hook.js`, offline TTS synthesis, or Jetpack Compose gestures.

## Reporting Bugs & Suggesting Features

- **Bugs & Device Compatibility:** Use the [Bug Report template](.github/ISSUE_TEMPLATE/bug_report.md) and include your device model, Android version, OEM skin (One UI, HyperOS, Pixel, GrapheneOS, etc.), Android System WebView version, TTS engine, and relevant `logcat` output (`adb logcat -d -s NuanceTextCam:V AndroidRuntime:E`).
- **Feature Requests:** Use the [Feature Request template](.github/ISSUE_TEMPLATE/feature_request.md).

## License

By contributing to this repository, you agree that your contributions will be licensed under the repository's [MIT License](LICENSE).
