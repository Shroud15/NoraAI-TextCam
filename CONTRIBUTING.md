# Contributing to NoraAI TextCam

Thank you for your interest in contributing to **NoraAI TextCam**!

## Development Setup

1. Fork this repository and clone your fork:
   ```bash
   git clone https://github.com/Shroud15/NoraAI-TextCam.git
   cd NoraAI-TextCam
   ```
2. Ensure **JDK 17** and **Android SDK (API 36)** are installed.
3. Verify the project builds cleanly:
   ```bash
   ./gradlew assembleDebug
   ```

## Pull Request Guidelines

- Keep changes focused and well-structured.
- Follow official Kotlin coding conventions (`kotlin.code.style=official`).
- Never commit `local.properties`, signing keystores (`*.jks` / `*.keystore`), personal credentials, or compiled APKs.
- Keep `README.md` and `app/README.md` updated whenever features, permissions, or architecture change.
- Test on a physical Android device when modifying WebView behavior, `virtual_cam_hook.js`, TTS synthesis, or Compose gestures.

## Reporting Bugs & Suggesting Features

Please use the GitHub Issue templates under `.github/ISSUE_TEMPLATE/` and include your Android version, device model, Android System WebView version, and relevant `logcat` output (`adb logcat -s NuanceTextCam:V`).

## License

By contributing to this repository, you agree that your contributions will be licensed under the repository's [MIT License](LICENSE).
