<div align="center">

<img src="assets/lastwave_logo.png" alt="VoidWave" width="120" />

<h1>VoidWave</h1>

**A fast, native YouTube Music client for Android with Material 3 Expressive, Liquid Glass, bit-perfect playback, Automix and audiophile tools.**

Made by **[void.dev](https://abhinavzmp.bond/)**.

<br/>

<p align="center">
  <a href="https://abhinavzmp.bond/">Website</a> ·
  <a href="https://abhinavzmp.bond/#projects">Projects</a> ·
  <a href="https://abhinavzmp.bond/support/">Support</a>
</p>
</div>

---

## Overview

VoidWave is a native Android YouTube Music client built with Jetpack Compose. It pairs a fluid Liquid Glass interface with an Oboe-based audio pipeline, offline downloads, synced lyrics, scrobbling and Android Auto support.

The app keeps its technical package (`com.lastwave.app`), storage paths and Wear OS protocol IDs for update compatibility.

---

## Features

<table>
  <tr>
    <td width="50%" valign="top">

#### Playback
- Stream tracks and videos from YouTube Music
- Background playback with lockscreen and Android Auto controls
- High-res downloads with embedded tags and `.lrc` lyrics
- Offline cache and downloads
- Skip silence and sleep timer

</td>
    <td width="50%" valign="top">

#### Audio
- Bit-perfect USB DAC output
- Lossless FLAC addon support
- 15-band parametric EQ and AutoEQ presets
- Automix transitions and crossfade
- ReplayGain / LUFS normalization
- Tempo and pitch control

</td>
  </tr>
  <tr>
    <td width="50%" valign="top">

#### Lyrics & Discovery
- Millisecond-synced lyrics (LRCLIB and other providers)
- Romanization and translation
- Spotify Canvas and animated video backgrounds
- Personalized quick picks, radios and genre discovery
- Search songs, albums, artists, videos and playlists

</td>
    <td width="50%" valign="top">

#### Library & Account
- Library management with an offline cache
- Spotify login, Liked Songs sync and deep links
- Playlist import from Spotify and Apple Music
- YouTube Music login and bidirectional sync
- Local and cloud playlists
- Audio tag and cover art editing

</td>
  </tr>
  <tr>
    <td width="50%" valign="top">

#### Social
- Listen Together (Jam) sessions
- Last.fm scrobbling
- Discord Rich Presence
- Lyrics share cards

</td>
    <td width="50%" valign="top">

#### Interface
- Material 3 Expressive and Liquid Glass
- Dynamic color and preset palettes
- Light, dark and pure-black themes
- Home-screen widgets
- Reduced effects on 4 GB devices

</td>
  </tr>
</table>

---

## Installation

| Channel | Source | Compatibility |
|:---|:---|:---|
| **Stable** | [void.dev](https://abhinavzmp.bond/#projects) | Android 10+ (API 29+) |
| **Legacy build** | [void.dev](https://abhinavzmp.bond/#projects) | Android 7+ (API 24+) |

In-app updates read a static manifest at `https://abhinavzmp.bond/voidwave/update.json`.
The format is documented in [docs/voidwave-update-manifest.md](docs/voidwave-update-manifest.md).

### Quick setup

1. Install the APK on your Android device.
2. Optionally open **Settings → Audio** to configure:
   - **Bit-Perfect Output:** exclusive USB DAC mode.
   - **AutoEQ Presets:** calibrated parametric EQ for your headphones or IEMs.
   - **Lossless Addons:** modular 24-bit Hi-Res FLAC playback.
3. Start listening.

---

## Building from source

### Prerequisites
- **JDK:** OpenJDK 17 or newer
- **Android SDK:** compileSdk 37 with CMake and the Android NDK
- **Gradle:** use the included wrapper

### Build

```bash
# Debug APK
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk

# Release APK (signing must be configured)
./gradlew assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

For local testing on a connected device:

```bash
./gradlew installDebug
```

Release signing reads `RELEASE_STORE_FILE`, `RELEASE_KEY_ALIAS`, `RELEASE_STORE_PASSWORD`
and `RELEASE_KEY_PASSWORD`; without them the release build is unsigned.

---

## Support

- Website: [abhinavzmp.bond](https://abhinavzmp.bond/)
- Projects: [abhinavzmp.bond/#projects](https://abhinavzmp.bond/#projects)
- Support: [abhinavzmp.bond/support](https://abhinavzmp.bond/support/)

---

## Acknowledgements

VoidWave builds on open-source work including Metrolist, InnerTubeX, NewPipe
Extractor, SimpMusic, AutoEQ, LRCLIB, libsoxr, Oboe and AndroidX Media3.
See [docs/credits.md](docs/credits.md) for the full list.

---

## Disclaimer

VoidWave is a non-commercial application for educational and research purposes.

- **No affiliation:** not affiliated with, funded, authorized or endorsed by Google LLC, YouTube, YouTube Music, Spotify, Apple Inc., Last.fm or their subsidiaries.
- **Content delivery:** the app does not host or distribute copyrighted media. Streams and metadata are resolved from public endpoints.
- **Trademarks:** product names, logos and trademarks belong to their respective owners.
