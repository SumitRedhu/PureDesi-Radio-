# Tarang Roadmap: Equalizer, Home Screen Widget & Alarm Clock (Phase 1)

This plan implements **Direction 2** first (5-Band Audio Equalizer, Home Screen Playback Widget, and Live Radio Alarm Clock), followed by scheduled phases for **Direction 1** (Live Stream Recorder) and **Direction 3** (Song Metadata & Directory Search), as well as step-by-step guidance for pushing the codebase to your GitHub account.

---

## Architecture & Phasing Overview

```
                        ┌──────────────────────────────────────────────┐
                        │              Tarang Player Core              │
                        │    ExoPlayer + RadioPlaybackService (Live)   │
                        └──────────────────────┬───────────────────────┘
                                               │
             ┌─────────────────────────────────┼────────────────────────────────┐
             ▼                                 ▼                                ▼
┌───────────────────────────┐    ┌───────────────────────────┐    ┌───────────────────────────┐
│     5-Band Equalizer      │    │  Home Screen App Widget   │    │  Live Radio Alarm Clock   │
│ • android.media.audiofx   │    │ • AppWidgetProvider       │    │ • Android AlarmManager    │
│ • Retro, Classical, Bass  │    │ • Play/Pause, Next Track  │    │ • Gentle volume fade-in   │
│ • Tied to audioSessionId  │    │ • Station & Live Status   │    │ • Wake up to chosen feed  │
└───────────────────────────┘    └───────────────────────────┘    └───────────────────────────┘
```

---

## Phase 1: Direction 2 (Immediate Implementation)

### 1. 5-Band Hardware Equalizer & Audio Presets
* **Audio Session Hook**: Link `android.media.audiofx.Equalizer` to ExoPlayer's `audioSessionId` in `RadioPlaybackService`.
* **Desi Acoustic Presets**:
  * **Retro Golden Voice**: Attenuates vintage tape hiss (high frequencies) and amplifies mid-range vocal clarity for Kishore, Lata, and Rafi classics.
  * **Classical Raga**: Sharpens mid-high frequencies for sitar, flute, and bansuri harmonics while boosting low frequencies for tabla resonance.
  * **Devotional Warmth**: Subtle vocal elevation and rich ambient presence for morning Bhajans and Kirtan.
  * **Bass Booster**: Deep low-end punch for Punjabi beats and modern Bollywood dance tracks.
  * **Flat / Custom**: User-customizable sliders for 60Hz, 230Hz, 910Hz, 3.6kHz, and 14kHz bands.
* **Equalizer Dialog / Sheet**: Accessible via a sleek slider icon on the player screen with active preset toggles.
* **Persistence**: Stores custom band levels in Room / SharedPreferences so sound profiles survive app restarts.

---

### 2. Home Screen Playback Widget (`AppWidgetProvider`)
* **Layout Design**: Sleek dark slate 4×1 and 4×2 widget matching Tarang's minimalist aesthetic (`#0B0F14` background, emerald accents).
* **Interactive Remote Controls**:
  * Station name and frequency label.
  * Live status indicator.
  * Play / Pause button (`RemoteViews` pending intent to `RadioPlaybackService`).
  * Next station button.
  * Tap widget body to open Tarang directly to the playing station.
* **Reactive Updates**: Synchronizes automatically with `RadioPlaybackService` state changes (`PLAYING`, `PAUSED`, `BUFFERING`).

---

### 3. Live Radio Alarm Clock
* **Android `AlarmManager` Integration**: Schedules reliable exact alarms via `setExactAndAllowWhileIdle`.
* **Alarm Setup UI**: Set wakeup time, recurrence (daily, weekdays, weekends), and select any favorited station.
* **Gentle Volume Fade-In**: Automatically starts playing at 10% volume and smoothly ramps to 100% over 30 seconds to wake you up peacefully.

---

## Phase 2: Direction 1 (Live Broadcast Recorder & Vault)
* **Stream Capture Engine**: Tap "Record" while listening to capture the live incoming stream bytes directly to local storage (`.mp3`/`.aac`).
* **My Recordings Tab**: Local library view to play back saved shows, rename clips, and share audio files.

---

## Phase 3: Direction 3 (Live Song Metadata & 30k Directory)
* **ICY Metadata Parser**: Extract real-time song title and artist information from Shoutcast / Icecast stream headers.
* **Radio Browser Directory**: Search 30,000+ global and regional stations by Indian state, language, or country.

---

## Pushing to Your GitHub Repository

Your project is currently on a clean, dedicated Git branch: `feature/radio-enhancements`, with the stable baseline preserved on `master`.

To push directly to your GitHub account:

### Method A: 1-Click Push via AI Studio UI (Easiest)
1. In the top-right header of AI Studio, click the **Settings / Share** icon.
2. Select **Push to GitHub** or **Export to GitHub**.
3. Authorize your GitHub account if prompted, choose your repository name (e.g. `tarang-radio`), and click **Push**.

### Method B: Connecting a GitHub Remote via Terminal
If you already created an empty repository on GitHub (e.g., `https://github.com/your-username/tarang-radio.git`), you can share your Personal Access Token (PAT) or remote URL, and we can link the remote:
```bash
git remote add origin https://<TOKEN>@github.com/<USERNAME>/<REPO>.git
git push -u origin master
git push -u origin feature/radio-enhancements
```

---

## Verification Plan

1. **Equalizer Verification**:
   - Verify equalizer attaches cleanly to `exoPlayer.audioSessionId`.
   - Test band frequency adjustments and preset switching between Retro, Classical, Bass, and Flat.
2. **Widget Verification**:
   - Verify widget displays properly on the home screen.
   - Test Play, Pause, and Next station click responses from the widget.
3. **Alarm Clock Verification**:
   - Schedule a 1-minute test alarm; verify wakeup trigger, foreground service activation, and audio fade-in.
4. **Compilation & Unit Tests**:
   - Run `compile_applet` and `gradle :app:testDebugUnitTest` to guarantee 0 build or lint errors.
