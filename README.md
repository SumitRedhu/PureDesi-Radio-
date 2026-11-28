# 📻 Pure Desi Radio (Tarang)

> **Lightweight, zero-telemetry live Indian & diaspora radio player built with Jetpack Compose & Android Media3.**
> Listen to 45+ curated All India Radio (AIR), Bollywood, regional, devotional, and global diaspora stations, explore 1,000+ community broadcasts worldwide, shape audio with a 5-band hardware equalizer, and record live MP3/AAC streams locally.

---

<div align="center">

[![Download Latest APK](https://img.shields.io/badge/Download-Latest_APK-00E676?style=for-the-badge&logo=android&logoColor=black)](https://github.com/SumitRedhu/PureDesi-Radio-/releases/latest/download/Pure-Desi-Radio.apk)
[![All Versions & Releases](https://img.shields.io/badge/Releases-All_Versions-00B0FF?style=for-the-badge&logo=github&logoColor=white)](https://github.com/SumitRedhu/PureDesi-Radio-/releases)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen?style=for-the-badge&logo=githubactions&logoColor=white)](https://github.com/SumitRedhu/PureDesi-Radio-/actions)
[![Android Compatibility](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%20--%2036)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)

</div>

---

## 📥 Downloads & Version Archive

You can install Pure Desi Radio directly on any Android device without the Google Play Store:

| Release | Description | Direct Download |
| :--- | :--- | :--- |
| **Latest Release (Recommended)** | Minified release build with 45+ curated stations, 1,000+ online directory, Media3 lock-screen controls, studio EQ & Senior Mode | [⬇️ **Download Pure-Desi-Radio.apk**](https://github.com/SumitRedhu/PureDesi-Radio-/releases/latest/download/Pure-Desi-Radio.apk) |
| **All Version Archive** | Browse all past builds, release notes, and changelogs | [📦 **View All Releases**](https://github.com/SumitRedhu/PureDesi-Radio-/releases) |
| **Workflow Artifacts** | Direct APK download from the latest automated CI run | [⚡ **Download from GitHub Actions**](https://github.com/SumitRedhu/PureDesi-Radio-/actions) |

### 📲 How to Install the APK on Your Phone
1. Tap **[Download Latest APK](https://github.com/SumitRedhu/PureDesi-Radio-/releases/latest/download/Pure-Desi-Radio.apk)** on your Android phone (or download `Pure-Desi-Radio-APK.zip` from [Actions](https://github.com/SumitRedhu/PureDesi-Radio-/actions)).
2. Open the downloaded file from your notification shade or **Downloads** folder.
3. If prompted, allow **"Install unknown apps"** for your browser or file manager.
4. Tap **Install** and start listening immediately.

---

## ✨ Features

### 📡 45+ Curated Indian & Diaspora Stations
- **All India Radio (AIR)**: AIR Vividh Bharati, AIR FM Gold, AIR FM Rainbow, AIR National News 24x7, AIR Urdu Service, AIR Jalandhar, AIR Chennai, AIR Mumbai Asmita, AIR Kolkata, AIR Gujarati.
- **Regional Languages**: Hindi, Punjabi, Tamil, Telugu, Malayalam, Kannada, Bengali, Marathi, and Gujarati.
- **Genres & Diaspora**: Bollywood, Golden Retro legends (Kishore, Rafi, Lata, Mukesh, Asha, RD Burman), Devotional & Live Gurbani, Ghazals & Sufi, plus UK, USA/Canada, UAE, Australia, Pakistan, and Bangladesh diaspora broadcasts.
- **Add Custom Streams**: Paste any `http://` or `https://` Icecast, Shoutcast, or HLS stream URL directly into your personal library.

### 🌐 1,000+ Online Radio Directory
- Queries public [Radio-Browser](https://www.radio-browser.info/) HTTPS mirrors with automatic mirror failover.
- Browse by country (India, UK, USA, UAE, Canada, Australia, Pakistan, Bangladesh, Nepal) or search by station name.
- Save any online station to your personal **Library** with one tap.
- Open HTTP + HTTPS stream playback so small independent and community radio stations can broadcast with minimal server setup.

### 🎚️ 5-Band Hardware Equalizer & Auto-Tuning
- Hardware `android.media.audiofx.Equalizer` attached dynamically via ExoPlayer's `AnalyticsListener` audio session callbacks.
- Presets: **Retro Golden Voice**, **Classical Raga**, **Bass Booster**, **Devotional Warmth**, **Flat / Natural**, and **Custom**, with optional per-station memory.

### 🔴 Live Broadcast Recorder
- Captures progressive live audio streams (`.mp3` / `.aac`) onto local app storage on an independent background IO scope so navigating away doesn't interrupt recording.
- Automatically saves partial/completed recordings if a broadcast disconnects unexpectedly; explicitly guards against unsupported HLS (`.m3u8`/`.m3u`) streams.
- Play back, share, or delete saved recordings offline from the **Library** tab.

### 🌙 OLED Zen Mode, Sleep Timer & Reboot-Safe Radio Alarm
- **OLED Zen Mode**: Pure-black distraction-free player for night listening.
- **Sleep Timer**: Smooth 5-second audio fade-out before pausing.
- **Radio Alarm**: Checks Android 12+ exact-alarm permission safely with graceful fallback, prompts with a quick **Allow** settings shortcut when disabled, and automatically re-arms saved alarms after device reboots via `BootReceiver`.

### 🔠 Senior Mode & Adaptive Layouts
- Respects Android system font scaling up to **200%** plus an optional persisted **Senior Mode** (`Aa`) toggle with high-contrast surfaces, 2-line station titles, and `54dp` touch targets.
- Collapsible search and filter header scrolls out of the way while browsing stations, with a quick jump-to-search icon in the slim top bar.
- Responsive layouts across compact phones (`320dp`), landscape displays, foldables, and tablets (adaptive multi-column grid + side `NavigationRail`).

---

## 🛠️ Tech Stack & Architecture

Pure Desi Radio follows MVVM architecture with unidirectional `StateFlow` state:

- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material Design 3 (M3).
- **Playback & Media Controls**: [AndroidX Media3](https://developer.android.com/media/media3) (`ExoPlayer`, `media3-exoplayer-hls`, `MediaSessionService` + `ForwardingPlayer` for lock-screen, Bluetooth, and system notification controls).
- **Local Storage**: [Room](https://developer.android.com/training/data-storage/room) (stations, favorites, recents, recordings) + [Preferences DataStore](https://developer.android.com/topic/libraries/architecture/datastore) (Senior Mode).
- **Networking**: Standard Java `HttpURLConnection` + `org.json` directly against Radio-Browser HTTPS mirrors (no bloated networking or telemetry SDKs).
- **Build Optimization**: Release APKs ship with R8 code minification and resource shrinking enabled (`com.puredesi.radio`).

---

## 🔐 Release Signing (CI)

The automated GitHub Actions workflow (`.github/workflows/build-apk.yml`) runs unit & Robolectric UI tests on every pull request and push, builds a minified release APK (`assembleRelease`), and publishes GitHub Releases only on pushes to `main`/`master` or `v*` tags.

**Zero secrets are required to build**: if no signing secrets are set, CI automatically generates a temporary fallback keystore so every build succeeds.

To sign official release APKs with your own permanent upload key (recommended before distributing updates so Android can upgrade in-place), add these repository secrets under **Settings → Secrets and variables → Actions**:

| Secret | Description |
| :--- | :--- |
| `KEYSTORE_BASE64` | Base64-encoded contents of your `.jks` upload keystore (alias `upload`) |
| `KEYSTORE_STORE_PASSWORD` | Keystore password |
| `KEYSTORE_KEY_PASSWORD` | Key password |
| `KEYSTORE_KEY_ALIAS` | Optional key alias (default `upload`) |

---

## 💻 Building from Source

### Prerequisites
- JDK 17 or higher
- Android SDK (API 36)

### Commands
```bash
# Run unit and Robolectric Compose UI tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build minified release APK
./gradlew assembleRelease
```

---

## 🔒 Privacy & Permissions

- **Zero Telemetry**: No Firebase, no analytics SDKs, no ads, and no tracking.
- **Direct Streaming**: Audio streams directly from the broadcaster to your device.
- **Permissions**:
  - `INTERNET` / `ACCESS_NETWORK_STATE`: Live audio streaming and network reconnect detection.
  - `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Uninterrupted background playback with Media3 notification controls.
  - `POST_NOTIFICATIONS`: Media playback notifications on Android 13+.
  - `WAKE_LOCK` / `VIBRATE`: Reliable background playback and tactile feedback.
  - `SCHEDULE_EXACT_ALARM` / `RECEIVE_BOOT_COMPLETED`: Wake-up radio alarm scheduling and automatic restoration after reboot.
  - `MODIFY_AUDIO_SETTINGS`: Hardware 5-band studio equalizer.

---

## 📄 License

This project is open-source under the [Apache License 2.0](LICENSE).
