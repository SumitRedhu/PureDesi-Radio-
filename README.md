# 📻 Pure Desi Radio (Tarang)

> **Lightweight, zero-telemetry live Indian radio player built with Jetpack Compose & Android Media3.**
> Listen to 60+ curated All India Radio (AIR) and regional stations, explore 1,000+ community broadcasts worldwide, adjust audio with a 5-band studio equalizer, and record live broadcasts straight to your storage.

---

<div align="center">

[![Download Latest APK](https://img.shields.io/badge/Download-Latest_APK-00E676?style=for-the-badge&logo=android&logoColor=black)](../../releases/latest/download/Pure-Desi-Radio.apk)
[![All Versions & Releases](https://img.shields.io/badge/Releases-All_Versions-00B0FF?style=for-the-badge&logo=github&logoColor=white)](../../releases)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen?style=for-the-badge&logo=githubactions&logoColor=white)](../../actions)
[![Android Compatibility](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%20--%2036)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Privacy First](https://img.shields.io/badge/Privacy-Zero%20Tracking-00E5FF?style=for-the-badge)](../../blob/main/README.md)

</div>

---

## 📥 Downloads & Version Archive

You can install Pure Desi Radio directly on any Android device without the Google Play Store:

| Release | Description | Direct Download |
| :--- | :--- | :--- |
| **Latest Release (Recommended)** | Stable build with all 60 curated stations, 1,000+ online directory, studio EQ & large text support | [⬇️ **Download Pure-Desi-Radio.apk**](../../releases/latest/download/Pure-Desi-Radio.apk) |
| **All Version Archive** | Browse all past builds, release notes, and changelogs | [📦 **View All Releases**](../../releases) |

### 📲 How to Install the APK on Your Phone
1. Tap the **[Download Latest APK](../../releases/latest/download/Pure-Desi-Radio.apk)** button above on your Android phone.
2. When the download finishes, tap the notification or open the file in your **Downloads** folder.
3. If prompted by Android, allow **"Install unknown apps"** for your web browser or file manager (this is standard for APKs downloaded outside the Play Store).
4. Tap **Install** and enjoy uninterrupted live radio!

---

## ✨ Features at a Glance

### 📡 60+ Curated High-Fidelity Stations
- **All India Radio (AIR)**: AIR Vividh Bharati, AIR FM Gold, AIR FM Rainbow, AIR National, AIR Urdu Service.
- **Regional Languages**: Hindi, Punjabi, Tamil, Telugu, Malayalam, Kannada, Bengali, Marathi, Gujarati, and Urdu.
- **Genres & Moods**: Bollywood Hits, 70s/80s Golden Retro, Sufi & Ghazals, Devotional Bhakti, Classical Carnatic & Hindustani, News & Sports.
- **Verified Audio Streams**: Every station feed is continuously tested and verified for instant connection and playback resilience.

### 🌐 1,000+ Online Radio Directory
- Live connection to the decentralized Radio-Browser community network.
- Filter by country (India, USA, UK, Canada, Australia, UAE, Singapore, and more).
- Search by language, tag, state, or city name.
- Save any online station into your personal **Library** with one tap.

### 🎚️ 5-Band Studio Equalizer & Tone Controls
- Real-time hardware audio processing with 5 adjustable frequency bands (60 Hz, 230 Hz, 910 Hz, 3.6 kHz, 14 kHz).
- Bass Boost & Treble tone enhancement sliders.
- Studio presets: **Flat**, **Bass Boost**, **Vocal Booster**, **Classical**, **Rock**, **Pop**, and **Custom**.
- Accessible directly from the top navigation bar or the active player sheet.

### 🔴 Live Broadcast Recorder
- Capture live radio moments straight into `.mp3`/`.aac` audio files.
- Dedicated **Recordings** library with built-in playback, elapsed timer, file size tracker, and one-tap share/delete controls.
- Works offline—listen back to recorded broadcasts without an active internet connection.

### 🌙 OLED Zen Mode & Smart Timers
- **Pure Black Interface**: Ultra-low battery consumption designed for night listening on OLED/AMOLED screens.
- **Sleep Timer**: Automatically fades and stops audio after 15, 30, 45, 60, 90, or 120 minutes.
- **Radio Alarm**: Wake up to your favorite live station with configurable gentle volume ramp-up.

### 🔠 Accessibility & Adaptive Screen Support
- Fully optimized for devices with **maximum system font scaling**.
- Nested-weight scrollable layout ensures search and filter buttons remain pinned at the top while channels take full flexible height.
- Works across phones, foldables, and tablets with edge-to-edge Material 3 styling.

---

## 🛠️ Tech Stack & Architecture

Pure Desi Radio is built following modern Android Clean Architecture and MVVM patterns:

- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material Design 3 (M3).
- **Audio Engine**: [AndroidX Media3 ExoPlayer](https://developer.android.com/media/media3) supporting HLS (`.m3u8`), AAC, MP3, and Icecast metadata.
- **Local Persistence**: [Android Room Database](https://developer.android.com/training/data-storage/room) with SQLite for favorites, recent stations, custom channels, and recordings.
- **Networking**: [Retrofit 2](https://square.github.io/retrofit/) & [Moshi](https://github.com/square/moshi) for decentralized radio directory querying.
- **Concurrency**: Kotlin Coroutines & reactive `StateFlow`.
- **System Integration**: Background MediaSession service, lock-screen notifications, audio focus ducking, and home screen app widgets.

---

## 🚀 How to Release a New Version (For Repository Maintainers)

The repository includes an automated GitHub Actions pipeline (`.github/workflows/build-apk.yml`) that builds, signs, and releases APKs automatically whenever a git version tag is pushed:

```bash
# 1. Commit your changes
git add .
git commit -m "feat: Add new regional stations and equalizer presets"

# 2. Tag the release (use standard semantic versioning)
git tag v1.3.0

# 3. Push code and tag to GitHub
git push origin main --tags
```

### What happens automatically:
1. GitHub Actions initiates the **Build & Release Android APK** job.
2. The APK is built, optimized, and renamed to `Pure-Desi-Radio.apk`.
3. A formal GitHub Release is published under `v1.3.0` with auto-generated release notes.
4. The `[Download Latest APK](../../releases/latest/download/Pure-Desi-Radio.apk)` link on the homepage automatically updates to the new build!

---

## 💻 Building from Source

To compile the application locally:

### Prerequisites
- JDK 17 or higher
- Android SDK (API 36, Build-Tools 36.0.0)

### Steps
```bash
# Clone the repository
git clone https://github.com/<your-username>/<your-repo-name>.git
cd <your-repo-name>

# Build debug APK
./gradlew assembleDebug

# Run unit and Robolectric tests
./gradlew testDebugUnitTest
```

The output APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 🔒 Privacy & Permissions

- **Zero Telemetry**: No third-party analytics SDKs, tracking pixels, or advertising frameworks.
- **Direct Streaming**: Audio streams directly from the broadcaster to your device.
- **Minimal Permissions**:
  - `INTERNET`: Required to stream audio feeds.
  - `POST_NOTIFICATIONS`: Required for background media playback controls on Android 13+.
  - `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Required to keep audio playing when screen is turned off.
  - `RECORD_AUDIO` / `MODIFY_AUDIO_SETTINGS`: Required strictly for the studio equalizer and broadcast recorder.

---

## 📄 License
This project is open-source under the Apache License 2.0.
