# VelaStream

**VelaStream** is a fast, modern, ad-free-focused Android video and music streaming app designed for both **phones and tablets**.

## Features
- **Adaptive Phone & Tablet UI:** Compact bottom navigation bar on phones (`< 600dp`), wide navigation rail and multi-column grid on tablets (`≥ 600dp`).
- **Fluid Animations & Physics:** Elastic touch-follow press deformation, liquid-glass press glow, and rubber-band overscroll across feeds, grids, and sheets.
- **Obsidian Design:** Deep obsidian dark canvas (`#0A0D14`) with electric indigo (`#6366F1`) and luminous cyan (`#22D3EE`) accents.
- **High-Performance Playback:** Powered by Media3 / ExoPlayer with embedded Cronet (QUIC) networking, adaptive quality selection, and resilient stream recovery.
- **Background Play & PiP:** Continue watching in Picture-in-Picture or listening in the background with lock-screen and media-session controls.
- **Smart Watching Tools:** SponsorBlock segment skipping, DeArrow title/thumbnail cleanup, dislike counts, synced lyrics, captions, storyboards, and chapters.
- **Offline Downloads & Library:** Save videos/audio locally, manage playlists, subscriptions, watch history, and multiple household profiles.
- **Multi-window & Android Auto:** Full split-screen/resizable tablet support plus Android Auto media browsing.
- **Optional Self-Hosted Sync:** Sync library and preferences with your own server over your local network or HTTPS.

## How It Works
1. **Content & Metadata Fetching:** Requests video info, search results, channels, comments, and playlists directly via YouTube's web/client endpoints (`InnerTube`) — no Google Play Services required.
2. **Stream Resolution & Playback:** Selects the best available audio/video formats (DASH/HLS with SABR fallback) and plays them through Media3/ExoPlayer over HTTP/3 (QUIC via embedded Cronet) for faster startup and smoother seeking.
3. **Adaptive Interface Layer:** A single Jetpack Compose UI adapts automatically between compact phone layouts and wide tablet layouts, enhanced with spring-based press deformation, press glow, and elastic overscroll physics.
4. **Local-First Data:** Watch history, subscriptions, playlists, and settings are stored directly on the device, with optional export/import and server sync.
5. **Automated Builds:** GitHub Actions compiles and packages the Android APK cleanly in the cloud.

## Building with GitHub Actions
1. Push this repository to `main` (or open **Actions → Build VelaStream APK → Run workflow**).
2. Download the built APK from the workflow run's **Artifacts** section (`VelaStream-APK`).

### Optional Release Signing
Add these repository secrets in GitHub **Settings → Secrets and variables → Actions**:
- `KEYSTORE_B64` — base64-encoded release keystore
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

Without those secrets, CI signs the APK with a debug key so you can install and test immediately.

## Disclaimer
**VelaStream** is an independent, unofficial client that fetches publicly available content from YouTube. It is **not affiliated with, endorsed by, sponsored by, or officially connected to YouTube or Google LLC**.

- All video content, audio, thumbnails, trademarks, and brand names belong to their respective owners and copyright holders.
- VelaStream does not host, upload, or distribute any media content on its own servers.
- Users are solely responsible for complying with applicable laws and the terms of service of the platforms they access.

## License
This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
