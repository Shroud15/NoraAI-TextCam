# Security Policy

## Privacy & Security Design

NoraAI TextCam operates **100% locally on-device**:
- No user text, audio, photos, videos, or session data are sent to any developer-controlled server.
- Document-start hooks and `WebMessageListener` bridges are strictly scoped to `https://app.nuancelabs.ai` and are never injected into OAuth or external origins.
- Local media files picked via Android Photo Picker are staged in the app's private cache directory and cleaned up on switch or exit.

## Reporting a Vulnerability

If you discover a security vulnerability, please **do not open a public issue with exploit details**.

Instead, open a private security advisory via GitHub Security Advisories on this repository with:
- Steps to reproduce
- Affected component/file
- Android & System WebView versions

We will acknowledge and address verified reports promptly.
