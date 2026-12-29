<div align="center">

<img src="composeApp/icon/circle_app_icon.png" width="112" alt="Melophile app icon" />

<h1>Melophile</h1>

<p>An open-source YouTube Music client for Android and desktop.<br />
Built with Kotlin Multiplatform, Compose, and Material 3 Expressive.</p>

<p>
  <a href="https://github.com/beyondbday69/Melophile/releases"><b>Download for Android</b></a> ·
  <a href="#features">Features</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#privacy">Privacy</a> ·
  <a href="#build-from-source">Build from source</a>
</p>

</div>

Melophile is a free, ad-free fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic). It uses unofficial YouTube Music and YouTube endpoints, so changes to those services can temporarily interrupt search or playback.

## Download

### Android

The [Android workflow](.github/workflows/build-apk.yml) publishes **ARM64 APKs for Android 8.0 and newer** as GitHub prereleases.

1. Open [Melophile Releases](https://github.com/beyondbday69/Melophile/releases) and expand **Assets**. Choose the highest build number with a compatible APK. For example, `b52` is newer than `b9`, even if GitHub lists `b9` first.
2. For the standard build, download the file ending in `-full-release-arm64-v8a.apk`. If you already use the FOSS build, look for `-foss-release-arm64-v8a.apk`.
3. Open the APK and follow the Android installation prompts.

### In-app updates

Go to **Settings → About us → Check for update**. Enable **Automatic check for update** to check on launch. The app matches your installed variant, downloads the APK after you confirm, and checks its size, SHA-256 digest, package name, and version before opening the Android installer.

If Android asks for install permission, return to Melophile after granting it and tap **Install Now**. You still confirm each installation.

> [!TIP]
> Older builds checked a different project's releases. If your copy misses an update, install the newest matching Melophile APK manually once, then use the in-app checker for future builds.

### Desktop

For Windows, macOS, or Linux, see the [desktop build instructions](#desktop-build). The Android APK is only for Android devices.

## Features

| Area | What you can do |
| --- | --- |
| Home | Jump into recent shortcuts, browse **Made for you**, and explore **Quick picks** and **Moods & moments**. The transparent header keeps notifications, history, Listen Together, and settings within reach. |
| Now Playing | Expand the mini player into a full-screen player with artwork-based color, playback controls, and a queue. On portrait tablets, the cover scales to leave room for the controls. |
| Lyrics | Open the lyrics card for animated full-screen lyrics. Line and word highlighting depend on the timing data available for each song. |
| Library | Organize playlists, albums, and artists, play local tracks, and access downloaded music. |
| Listening | Keep playing with the screen off, set a sleep timer, or host a shared session with Listen Together. |
| Sound | Adjust the 10-band equalizer, choose a preset, or apply an AutoEq headphone profile. |

## Screenshots

<table>
<tr>
<td width="33%" align="center" valign="top">
  <a href="asset/screenshot/04.png"><img src="asset/screenshot/04.png" width="220" alt="Material 3 Expressive Now Playing screen" /></a><br />
  <sub><b>Now Playing</b><br />Expressive shapes and dynamic color</sub>
</td>
<td width="33%" align="center" valign="top">
  <a href="asset/screenshot/05.png"><img src="asset/screenshot/05.png" width="220" alt="Search and discovery screen" /></a><br />
  <sub><b>Discover</b><br />Search, moods, and new releases</sub>
</td>
<td width="33%" align="center" valign="top">
  <a href="asset/screenshot/06.png"><img src="asset/screenshot/06.png" width="220" alt="Library screen" /></a><br />
  <sub><b>Library</b><br />Playlists, albums, and artists</sub>
</td>
</tr>
<tr>
<td width="33%" align="center" valign="top">
  <a href="asset/screenshot/10.png"><img src="asset/screenshot/10.png" width="220" alt="Listening statistics screen" /></a><br />
  <sub><b>Stats</b><br />Your listening, on-device</sub>
</td>
<td width="33%" align="center" valign="top">
  <a href="asset/screenshot/12.png"><img src="asset/screenshot/12.png" width="220" alt="Playlist screen" /></a><br />
  <sub><b>Playlists</b><br />Artwork-driven color and shape</sub>
</td>
<td width="33%" align="center" valign="top">
  <a href="asset/screenshot/15.png"><img src="asset/screenshot/15.png" width="220" alt="Listen Together screen" /></a><br />
  <sub><b>Listen Together</b><br />Shared rooms, in sync</sub>
</td>
</tr>
</table>

## Privacy

- Melophile stores your library, listening history, and statistics on your device.
- Browsing and playback send requests to YouTube services. Lyrics providers such as LRCLIB receive requests when you look up lyrics.
- The Android updater contacts GitHub for release metadata and APK downloads. You can turn off automatic checks in **Settings → About us**.
- Full builds can enable crash reporting when a Sentry DSN is configured. The [APK workflow](.github/workflows/build-apk.yml) leaves it empty.

## Build from source

Install Git and JDK 21. Android builds also require the Android SDK. These instructions target the branch containing the player and updater changes described above.

```bash
git clone --branch refactor/untangle-composeapp --recurse-submodules https://github.com/beyondbday69/Melophile.git
cd Melophile
```

For an existing checkout, run `git submodule update --init --recursive` to fetch the pinned `core` module.

### Android build

Set `sdk.dir` in the root `local.properties` file to your Android SDK path, then run the debug build.

```bash
./gradlew :androidApp:assembleDebug -PisFullBuild=false
```

Find the debug APK under `androidApp/build/outputs/apk/debug/`. Use `-PisFullBuild=true` for the full variant. For the release configuration and version numbering, see the [Android build workflow](.github/workflows/build-apk.yml).

### Desktop build

Stage the native mpv libraries, then launch the desktop app.

```bash
./gradlew :composeApp:mpvSetupAll
./gradlew :desktopApp:run
```

On Windows, use `gradlew.bat` in place of `./gradlew`.

## Repository layout

| Path | Purpose |
|:---|:---|
| `androidApp/` | Android app entry point and configuration |
| `desktopApp/` | Desktop app entry point and packaging |
| `composeApp/` | Shared UI and platform-specific implementations |
| `core/` | Data, domain, media, and services (git submodule) |
| `docs/design/` | Design guides and Material 3 reference documentation |
| `scripts/` | Build, signing, and packaging helpers |
| `asset/` | Screenshots and project artwork |

See the [Material 3 guide](docs/design/MATERIAL_DESIGN_3_GUIDE.md), [expressive slider guide](docs/design/CUSTOM_M3_EXPRESSIVE_SLIDER_GUIDE.md), and [design reference library](docs/design/m3_material_design/README.md).

## Community & support

Before [opening an issue](https://github.com/beyondbday69/Melophile/issues), check for an existing report. Include your Melophile build number, device, OS version, and steps to reproduce the problem. For layout issues, mention the orientation and attach a screenshot with personal details removed.

See [Contributing](CONTRIBUTING.md), the [Code of Conduct](CODE_OF_CONDUCT.md), and the [GPL-3.0 license](LICENSE).

<p align="center">
  <a href="https://discord.gg/Rq5tWVM9Hg"><img src="https://img.shields.io/badge/Discord-Join_the_community-7D5260?style=for-the-badge&amp;logo=discord&amp;logoColor=white" alt="Join the Discord community" /></a>
  <a href="https://github.com/beyondbday69/Melophile/issues"><img src="https://img.shields.io/badge/GitHub-Report_an_issue-625B71?style=for-the-badge&amp;logo=github&amp;logoColor=white" alt="Report an issue on GitHub" /></a>
</p>

## Acknowledgements

- **[maxrave-dev](https://github.com/maxrave-dev)** (Tuan Minh Nguyen Duc) — original creator and architect of SimpMusic, which established the core architecture and foundations.
- **[InnerTune](https://github.com/z-huang/InnerTune)**, **[SmartTube](https://github.com/yuliskov/SmartTube)** & **[LRCLIB](https://lrclib.net/)** for open-source tools, extractor techniques, and lyric backends.

## Legal disclaimer

Melophile is an independent project with no affiliation to YouTube or Google. The client streams media from external services. Please respect the rights of creators and the terms of the services you use.

<div align="center">
<sub>Made with Kotlin, Compose, and a lot of Material 3.</sub>
</div>
