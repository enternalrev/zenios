<p align="center">
  <img src="docs/zenios.png" alt="Zenios logo — an orange glowing house in a rounded squircle" width="128" height="128">
</p>

<h1 align="center">Zenios</h1>

<p align="center">
  <strong>A calm, glassy Android launcher. No ads. No accounts. No noise.</strong><br>
  Liquid Glass 2.0 home screen · Smart App Library · Zen Center quick controls · remappable volume keys
</p>

<p align="center">
  <a href="https://github.com/enternalrev/zenios/actions/workflows/android.yml"><img alt="Android CI" src="https://github.com/enternalrev/zenios/actions/workflows/android.yml/badge.svg"></a>
  <a href="https://github.com/enternalrev/zenios/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/enternalrev/zenios?color=ff9d4d"></a>
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-ffb454"></a>
  <a href="https://github.com/enternalrev/zenios/releases/latest"><img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3ddc84?logo=android&logoColor=white"></a>
</p>

<p align="center">
  <a href="https://enternalrev.github.io/zenios/"><strong>Website &amp; live preview →</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/enternalrev/zenios/releases/latest"><strong>Download the APK →</strong></a>
</p>

---

## What is Zenios?

Zenios is a free, open-source Android home screen written from scratch in Kotlin and Jetpack Compose.
It keeps the things that make a phone feel effortless — a beautiful clock, your apps, a quick way to
silence the ringer — and removes everything else: **no AdMob, no Firebase, no billing, no analytics,
no trackers and no accounts.**

It is a clean-room project inspired by the *MRiOS Launcher* concept by Rakshittips; it ships no code,
assets or binaries from that project and carries its own Liquid Glass identity, logo and avatar.

<p align="center">
  <img src="site/assets/og.jpg" alt="Zenios social preview card" width="820">
</p>

## Features

- **Liquid Glass 2.0 home screen** — frosted, layered glass panels over procedurally painted wallpapers,
  a bold clock with local weather, a paged app grid and a glass dock.
- **Smart App Library** — apps sorted automatically into gentle folders (Social, Games, Entertainment,
  Productivity, Finance, Utilities, Tools, Travel, Health, Work, Other), plus an A–Z list with sticky
  headers and an alphabet rail.
- **Zen Center** — a swipe-down sheet with Ring / Silent, flashlight, Wi-Fi and Bluetooth tiles and live
  sliders for brightness and media volume. Also opens from the Volume Down shortcut.
- **Volume-button shortcuts** — inspired by
  [anthropics/claude-code#110748](https://github.com/anthropics/claude-code/issues/110748). Turn the
  volume rocker into fast shortcuts on Home. Every slot is remappable, and any slot can be set to
  *Nothing* so the key behaves normally.
- **Zen Search** — swipe down on Home for a full-screen command palette. Find apps by name, package or
  category or trigger quick actions.
- **Make it yours** — rename apps, replace any icon with your own picture, hide apps, choose 4 or 5
  columns, adjust icon size, icon shape (Squircle / Circle / Rounded), show or hide labels, and pick
  four apps for the dock.
- **Finishes, accents and wallpapers** — Glass, Clear and Midnight finishes; Zen, Aurora, Sakura and
  Matcha accent glows; hand-built Aurora, Ember, Dusk and Lagoon procedural wallpapers; or bring your
  own photo.
- **Local weather, privately** — an optional forecast under the clock from
  [Open-Meteo](https://open-meteo.com/). No API key, only fetched after you grant location access and
  enable it.
- **Small, fast and honest** — a single universal APK under 2 MB, one activity, no background services, no
  advertising IDs, `allowBackup="false"`.

### Default volume-key mapping

The shortcuts only fire while Zenios is the active Home screen with no sheet or overlay open. Release
the key to act: a quick press runs the *tap* action, holding for about 0.42 s runs the *hold* action.

| Key | Tap | Hold (~0.42 s) |
| --- | --- | --- |
| **Volume Up** | App Library | Zen Search |
| **Volume Down** | Zen Center | Ring / Silent toggle |

Every slot can be reassigned in **Settings → Volume shortcuts** to App Library, Zen Center, Search,
Ring / Silent or **Nothing**. Turn the master switch off to get plain volume keys back. Each action
requires its own Android grant the first time (Notification Policy access for Ring / Silent,
Modify system settings for brightness, flashlight permission, and so on) and Zenios opens the right
system screen for you.

## Install

1. Download `zenios-1.0.0.apk` (or the latest `zenios.apk`) from
   [GitHub Releases](https://github.com/enternalrev/zenios/releases/latest).
2. Allow your browser or file manager to install unknown apps when Android asks.
3. Open **Zenios** and choose **Set Zenios as default Home** when you are ready. You can also keep it
   as a normal app and open it any time — it never forces itself to be your launcher.
4. On Home, try **Volume Up** (App Library), **Volume Down** (Zen Center) and **hold Volume Down**
   (Ring / Silent).

Requirements: Android 8.0 (API 26) or newer. The release APK is signed and verified in CI; the SHA-256
checksum is published on each release page.

**Zenios 1.0.0 checksum** (APK size 1,874,824 bytes):

```text
9ec4cbd889c3fbd665a8f87e6f1c75464fc08a749ec4737696b3ffcbf34d539d  zenios-1.0.0.apk
9ec4cbd889c3fbd665a8f87e6f1c75464fc08a749ec4737696b3ffcbf34d539d  zenios.apk
```

### Permissions, and why

| Permission | Used for |
| --- | --- |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Optional Open-Meteo weather lookup and Open-Meteo only |
| `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION` | Optional local weather; requested only when you enable weather |
| `ACCESS_NOTIFICATION_POLICY` | Ring / Silent toggle via the notification policy grant |
| `FLASHLIGHT` | Flashlight tile in Zen Center |
| `WRITE_SETTINGS` | Brightness slider (system brightness requires the user grant) |
| `QUERY_ALL_PACKAGES` | Showing your installed apps in the launcher, Library and Search |
| `VIBRATE` | Subtle haptic feedback on long-press and actions |

There is no `AD_ID`, no billing, no `RECEIVE_BOOT_COMPLETED`, no foreground service and no
accessibility service.

## Build from source

**Prerequisites:** JDK 17+ (JDK 21 works), Android SDK with platform 35 and build-tools 35.0.0, or
just Android Studio Ladybug / Meerkat with the bundled SDK.

```bash
git clone https://github.com/enternalrev/zenios.git
cd zenios

# Debug build
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk

# Release build (needs SDK 35 + build-tools 35.0.0)
./gradlew assembleRelease      # app/build/outputs/apk/release/app-release.apk
```

On a non-x86_64 host (for example an arm64 Termux environment), point AGP at a host-native `aapt2`:

```bash
./gradlew assembleDebug -Pandroid.aapt2FromMavenOverride=/path/to/aapt2
```

### Release signing

`app/build.gradle.kts` reads four environment variables and signs the release build when
`ZENIOS_KEYSTORE` points to an existing keystore. Without them the release build falls back to debug
signing, which is fine for local smoke tests and never acceptable for publishing.

| Variable | Value |
| --- | --- |
| `ZENIOS_KEYSTORE` | Absolute path to the release keystore (`.jks`) |
| `ZENIOS_KEYSTORE_PASSWORD` | Keystore password |
| `ZENIOS_KEY_ALIAS` | Key alias (CI uses `zenios`) |
| `ZENIOS_KEY_PASSWORD` | Key password |

The GitHub Actions release workflow expects four repository secrets with the same values, plus the
keystore itself:

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64 of the release keystore file (`base64 -w0 zenios-release.jks`) |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias |
| `ANDROID_KEY_PASSWORD` | Key password |

Pushing a tag like `v1.0.0` (or running **Release** manually from the Actions tab) builds, signs,
verifies and attaches `zenios.apk` and `zenios-<version>.apk` to a GitHub Release.

## Tech stack

- **Kotlin 2.0.21**, **Jetpack Compose** (BOM 2024.12.01, Material 3, extended Material icons)
- **AGP 8.7.3**, **Gradle 8.9**, `compileSdk`/`targetSdk` 35, `minSdk` 26
- Single module `:app`, package `com.enternalrev.zenios`
- Plain `SharedPreferences`-backed state via `PrefsStore`; no database, no DI framework, no network
  library (weather uses `HttpURLConnection`)
- Typeface: **Plus Jakarta Sans** (SIL OFL 1.1, see `licenses/PlusJakartaSans-OFL.txt`)

### Project layout

```
app/src/main/java/com/enternalrev/zenios/
  MainActivity.kt          edge-to-edge activity, system result launchers, volume key dispatch
  ZeniosRoot.kt            top-level navigation between Home, Library and Settings
  LauncherViewModel.kt     UI state, volume shortcuts, overlays, weather, notices
  model/Models.kt          AppInfo, folders, settings, weather models
  data/PrefsStore.kt       SharedPreferences persistence
  data/AppRepository.kt    installed-app queries, sorting, folder assignment, custom icons
  data/WeatherRepository.kt  Open-Meteo client + cache
  util/DeviceControls.kt   ringer, torch, brightness, volume helpers
  util/ContextExt.kt       small context/package helpers
  ui/                      Theme, HomeScreen, LibraryScreen, ZenCenter, SearchOverlay,
                           Sheets, SettingsScreen, Components
site/                      landing page published to GitHub Pages
docs/                      logo and creator assets used in this README
.github/workflows/         android.yml (CI + Release) and pages.yml (GitHub Pages)
```

## Credits & inspiration

- **Concept inspiration:** [MRiOS Launcher](https://github.com/Rakshittips/MRiOS-Launcher) by
  Rakshittips. The idea of a glassy launcher and the push to keep refining the UI came from that
  project; Zenios is an independent clean-room implementation with its own name, logo, avatar, code,
  copy and visual system.
- **Volume-key shortcut request:** [anthropics/claude-code#110748](https://github.com/anthropics/claude-code/issues/110748).
- **Weather:** [Open-Meteo](https://open-meteo.com/) — free, keyless forecast API.
- **Typeface:** [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans) by Tokotype, SIL OFL 1.1.

## License

[MIT](LICENSE) © 2026 [enternalrev](https://github.com/enternalrev). Do what you like — keep the
copyright notice and have fun.
