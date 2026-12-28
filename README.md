<div align="center">

<img src="https://raw.githubusercontent.com/masudur0411/VelaStream/main/android/src/main/res/drawable-nodpi/ic_launcher_art.jpg" width="96" height="96" alt="VelaStream">

# VelaStream

**YouTube & Music, reimagined for Android phones and tablets with Pure Clear Liquid Glass.**

No Google account. No ads. No tracking. Your subscriptions, history, playlists, and profiles stay right on your device.

**[⬇ Get the app](#get-the-app)** · **[✨ Why VelaStream](#why-velastream)** · **[⚙️ How it works](#how-it-works)** · **[🛠️ Build](#build-with-github-actions)** · **[❓ FAQ](#faq)** · **[⚠️ Disclaimer](#disclaimer)**

[![Latest release](https://img.shields.io/github/v/release/masudur0411/VelaStream?style=flat-square&label=latest%20release&cacheSeconds=300)](https://github.com/masudur0411/VelaStream/releases)
[![Build VelaStream APK](https://github.com/masudur0411/VelaStream/actions/workflows/build.yml/badge.svg)](https://github.com/masudur0411/VelaStream/actions/workflows/build.yml)
[![License](https://img.shields.io/github/license/masudur0411/VelaStream?style=flat-square&cacheSeconds=300)](LICENSE)
[![Last commit](https://img.shields.io/github/last-commit/masudur0411/VelaStream?style=flat-square&cacheSeconds=300)](https://github.com/masudur0411/VelaStream/commits)
![Platform: Android Phone & Tablet](https://img.shields.io/badge/platform-Android%20Phone%20%26%20Tablet-3DDC84?style=flat-square&logo=android&logoColor=white)

</div>

> [!IMPORTANT]
> **Official downloads only:** Download VelaStream exclusively from [GitHub Releases](https://github.com/masudur0411/VelaStream/releases). Every release ships signed `arm64` and `universal` Android APKs built directly by GitHub Actions.

## At a glance

- Watch videos and listen to music with **no Google account, no ads, and no tracking**.
- Built with **Pure Clear Liquid Glass** surfaces, floating navigation, and elastic **Masud UI** animations.
- Adaptive layout tuned for both **phones** (`< 600dp`) and **tablets** (`≥ 600dp`) — split-screen and multi-window ready.
- Import subscriptions from **Google Takeout, NewPipe, FreeTube, Invidious, or OPML**, or start fresh with topics you pick.

## Get the app

| Build | Best for | Size | Notes |
|---|---|---|---|
| **ARM64 APK** *(recommended)* | Most modern Android phones & tablets | ~13 MB | Signed release build, fastest download & smallest footprint |
| **Universal APK** | Older 32-bit devices or emulators | ~37 MB | Signed release build with all native ABIs bundled |

Download the latest version from the **[Releases page](https://github.com/masudur0411/VelaStream/releases/latest)**.

### First run

1. Install the APK and open **VelaStream**.
2. Pick a few interests or import your subscriptions (`YouTube Takeout`, `NewPipe`, `FreeTube`, `Invidious`, or `OPML`).
3. Play one normal video to verify playback.
4. If playback ever stalls, check **Settings → Playback method** is set to **Auto** before tweaking advanced options.

## First success checklist

1. Install the signed `arm64` (or `universal`) APK from GitHub Releases.
2. Complete the quick language & interests setup (or skip and jump straight in).
3. Play a video, try the floating **MiniPlayer** and **Picture-in-Picture / popup** player.
4. Open the **Music** tab and test synced lyrics.
5. Check **Settings → About → Check for updates** to verify your installed version.

## Why VelaStream

- **Pure Clear Liquid Glass UI:** Neutral frosted floating bottom bar, rounded floating `MiniPlayer`, glass popovers/menus, search bars, and smooth elastic overscroll & spring physics powered by the built-in `:masud-ui` module.
- **No Google account required:** Subscriptions, watch history, playlists, and settings stay local on your device — no Google Play Services needed.
- **Adaptive Phone & Tablet layout:** Compact bottom bar on phones, navigation rail, multi-column video grids, and side-by-side watch layout on wide tablet screens.
- **Profiles ("People"):** Give each person on the device their own Home feed, subscriptions, history, and preferences, plus quick Incognito mode.
- **Focused Home:** Keep recommendations aligned with what you actually watch and subscribe to, or switch to **Discover** when exploring.
- **High-performance playback:** Powered by Media3 / ExoPlayer with embedded Cronet (HTTP/3 QUIC), DASH/HLS + SABR fallback, adaptive quality control, and resilient stream recovery.
- **Reliable popup & background play:** Hardware-friendly `TextureView` floating popup window (fixes black video frames on Android 14+), Picture-in-Picture, and full lock-screen media controls.
- **Multi-provider synced lyrics:** Fetches lyrics across **7 keyless providers** (*YouTube Music*, *LRCLIB*, *NetEase*, *KuGou*, *LyricsPlus*, *SimpMusic*, and *lyrics.ovh*) with smart query cleanup, automatic fallback, and cooldown backoff so lyrics keep working if one source rate-limits.
- **Smart viewing tools:** Built-in **SponsorBlock**, **DeArrow**, **Return YouTube Dislike**, captions, storyboards, and chapters.
- **Offline downloads & Android Auto:** Save videos/audio to local storage and browse media seamlessly on Android Auto.
- **Optional self-hosted sync:** Connect to your own server over LAN or HTTPS if you want one shared household library across devices.

## How it works

1. **Direct content & metadata:** Fetches video metadata, search results, channels, comments, and playlists directly via YouTube's web/client endpoints (`InnerTube`) — no VelaStream backend server or tracking.
2. **Stream resolution & playback:** Picks the best available audio/video formats (DASH/HLS with SABR fallback) and streams them through Media3/ExoPlayer over HTTP/3 (QUIC via embedded Cronet).
3. **Resilient lyrics engine:** Queries keyless lyrics APIs in priority order, normalizes titles/artists, and temporarily backs off providers that return `403`/`429`/`503` or time out.
4. **Adaptive Compose interface:** A single Jetpack Compose UI adapts automatically between phone and tablet widths, layered over `:masud-ui` backdrop blur, Liquid Glass surfaces, and elastic gesture physics.
5. **Local-first storage:** History, subscriptions, playlists, and offline downloads live inside app storage on your device, with portable import/export.

## Build with GitHub Actions

VelaStream compiles completely in the cloud — no local Android Studio required.

1. Push to `main` (or open **Actions → Build VelaStream APK → Run workflow**).
2. Download the built APKs from the workflow run's **Artifacts**.
3. Push a version tag (e.g. `v0.0.16`) to automatically build and publish a **GitHub Release** with both `arm64` and `universal` APKs.

### Release signing secrets

Add these secrets under **Settings → Secrets and variables → Actions**:

| Secret | Description |
|---|---|
| `KEYSTORE_B64` | Base64-encoded release keystore (`.p12` / `.jks`) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Signing key alias |
| `KEY_PASSWORD` | Signing key password |

Without those secrets, CI falls back to debug signing for test builds.

## FAQ

**Do I need a server?**  
No. VelaStream works completely standalone on your phone or tablet. Connecting to a self-hosted server is entirely optional.

**Do I need a Google account?**  
No. VelaStream never requires signing in to a Google account.

**Which APK should I install — `arm64` or `universal`?**  
Install **`arm64`** (~13 MB) on almost every modern Android phone or tablet. Only use **`universal`** (~37 MB) on older 32-bit devices or emulators.

**Can I import my YouTube subscriptions?**  
Yes. Import from **Google Takeout** (`subscriptions.csv`), **NewPipe**, **FreeTube**, **Invidious**, or **OPML**. Recommendations are built locally from what you watch inside VelaStream.

**How does in-app update checking work?**  
On launch (or from **Settings → About → Check now**), VelaStream checks the latest GitHub Release tag and prompts you if a newer version is available.

**Why does Home show broad videos at first?**  
A new profile starts with no local watch history. Pick interests, subscribe to channels, and watch a few videos — Home adapts quickly.

**Do age-restricted videos play?**  
Usually not, since VelaStream does not use a signed-in Google account to bypass age checks.

**Is VelaStream affiliated with YouTube or Google?**  
No.

## Support & bug reports

Open an issue on [GitHub Issues](https://github.com/masudur0411/VelaStream/issues) and include:

- VelaStream version (from **Settings → About**)
- Device model and Android version
- Whether you installed the `arm64` or `universal` APK
- Exact steps to reproduce, expected result, and actual result
- Screenshot or screen recording (for UI/player issues) and the copied error log from **Settings → About → Copy error log**

## Disclaimer

> [!CAUTION]
> **VelaStream is independent, free, open-source software. It is not affiliated with, endorsed by, or sponsored by YouTube or Google.** "YouTube" is a trademark of Google LLC.
>
> VelaStream does not host, store, or distribute any videos or audio on its own servers. Downloaded media is strictly for your own personal viewing. This software is provided "as is", without warranty of any kind, under the MIT License. You are responsible for using it in compliance with your local laws and the terms of the services you access.

## License

VelaStream is open-source software licensed under the **MIT License** — see [LICENSE](LICENSE) for details.

VelaStream is not affiliated with YouTube or Google.
