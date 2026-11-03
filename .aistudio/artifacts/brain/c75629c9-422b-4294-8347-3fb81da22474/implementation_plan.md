# Implementation Plan: GitHub Actions APK Automation & Repository README Showcase

Provide a complete guide and automated setup for publishing Android APK releases to the GitHub repository homepage (`README.md`), explain and resolve all CI build annotations, and implement an automated workflow for managing multiple app versions.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> Based on your feedback, we will:
> 1. **Explain Every CI Annotation**: Break down what each of the 4 warnings/errors in your GitHub Actions build output means in plain English, and provide automated fixes.
> 2. **Add Dynamic APK Badges & Releases to the Repo Homepage**: Add prominent "Download Latest APK" badges, direct download buttons, and a dedicated **All Versions & Releases** section at the very top of `README.md`.
> 3. **Upgrade GitHub Actions Workflow**: Bump `actions/setup-java` to `v5`, optimize Gradle JVM/AWT headless daemon arguments to eliminate the KSP warning, and automate GitHub Releases with release notes.
> 4. **Create a Full Showcase README**: Craft a professional, production-grade `README.md` complete with app badges, feature highlights (60+ verified AIR/regional stations, studio equalizer, broadcast recorder, zen mode), tech stack, architecture, and step-by-step instructions for installing and releasing new versions.

---

## 1. Explanation of GitHub Actions Build Annotations

Here is what each message in your build output means:

### 1. `Cannot invoke "ksp.com.intellij...ApplicationManager.getApplication()" because return value is null`
- **What it means**: Kotlin Symbol Processing (KSP2) uses parts of JetBrains' compiler backend that were originally built for the IntelliJ desktop IDE. In a headless environment (like a GitHub Actions Linux server with no screen/desktop UI), KSP's background thread tries to query the desktop IDE window manager.
- **Is it breaking?**: No, this is a non-fatal daemon warning that Gradle logs to standard error. However, GitHub Actions interprets anything printed to stderr as an error annotation.
- **The Fix**: Add `-Djava.awt.headless=true` to the Gradle daemon JVM arguments in `gradle.properties` and the GitHub Actions runner. This tells Java and KSP that it is running in headless cloud mode, silencing the desktop context call.

### 2. `Node.js 20 is deprecated... forced to run on Node.js 24`
- **What it means**: GitHub Actions runners are transitioning from Node.js 20 to Node.js 24. Older action versions that targeted Node 20 are being automatically bridged to Node 24.
- **The Fix**: Upgrading GitHub Action references in `.github/workflows/build-apk.yml` to their latest revisions (`actions/checkout@v4`, `actions/setup-java@v5`, `actions/upload-artifact@v4`) ensures compatibility with the new runtime.

### 3. `setup-java v4 is deprecated... Please migrate to actions/setup-java@v5`
- **What it means**: GitHub released `v5` of the Java setup action, which uses Node 24 and offers enhanced Gradle build cache support.
- **The Fix**: Change `uses: actions/setup-java@v4` to `uses: actions/setup-java@v5` in `.github/workflows/build-apk.yml`.

### 4. `The ubuntu-latest label will migrate to Ubuntu 26 beginning October 19, 2026`
- **What it means**: GitHub periodically updates their default runner image (`ubuntu-latest`). This is purely an informational notice about GitHub's runner roadmap for late 2026 and requires no manual action.

---

## 2. Showcasing APKs & Managing Multiple Versions

### How users get the APK from your GitHub repo homepage:
1. **Top Badge & Download Button**: A prominent badge and table directly under the project title linking to `https://github.com/<owner>/<repo>/releases/latest/download/Pure-Desi-Radio.apk`. Anyone visiting your repo can download the APK with a single click.
2. **"All Releases & Versions" Section**: A table linking to all releases (`/releases`), explaining how to install and update the app.
3. **Automated GitHub Releases**:
   - Every time you push a git tag like `v1.2.0`, GitHub Actions builds the APK, creates a formal GitHub Release, attaches `Pure-Desi-Radio.apk`, and auto-generates release notes.
   - Users can download any previous version at any time from the GitHub Releases tab.

---

## 3. Technical Implementation Details

### File 1: `README.md` (New File at Project Root)
Create a comprehensive showcase documentation file:
- **Header Section**: App title, logo, dynamic shields.io badges (Latest Release, Android 7.0+ API 24-36, Kotlin 2.2, Jetpack Compose M3, License, Build Status).
- **Direct Download Quick Links**: Single-click APK download link and QR code instructions.
- **Feature Showcase**:
  - 60+ Curated Live Indian Radio Stations (AIR Vividh Bharati, AIR FM Gold, regional language feeds).
  - 1,000+ Online Radio Directory with search by country, language, tag, or city.
  - 5-Band Studio Equalizer with presets (Bass Boost, Vocal, Classical, Treble) and tone knobs.
  - Offline Broadcast Recording straight to device storage with built-in playback manager.
  - OLED Zen Mode with sleep timers and morning radio alarms.
  - Media3 ExoPlayer background playback with lock screen and notification controls.
- **How to Install**: Steps for sideloading on Android devices (enabling "Install unknown apps").
- **How to Release New Versions**: Simple 3-step guide using git tags (`git tag v1.3.0 && git push origin v1.3.0`) or the GitHub web interface.
- **Build from Source**: Gradle commands for local development (`./gradlew assembleDebug`).

### File 2: `.github/workflows/build-apk.yml` (Updated Workflow)
- Upgrade `actions/setup-java@v4` to `actions/setup-java@v5`.
- Set `java-version: '17'`.
- Add `-Djava.awt.headless=true` to the Gradle execution command (`./gradlew assembleDebug -Djava.awt.headless=true`).
- Ensure both push on `master`/`main` and tags `v*` generate release artifacts.
- Configure `softprops/action-gh-release@v2` with `generate_release_notes: true` so each version automatically gets a dedicated release page with download links.

### File 3: `gradle.properties` (Build Environment Tuning)
- Add `-Djava.awt.headless=true` to `org.gradle.jvmargs` so both local and CI builds run in headless mode without tripping KSP's IntelliJ desktop manager.

---

## 4. Verification Plan

1. **Local Compilation**: Run `compile_applet` to ensure Gradle configuration remains 100% valid.
2. **Unit & Robolectric Tests**: Run `gradle :app:testDebugUnitTest` to verify no regressions in business logic.
3. **Markdown Validation**: Verify all links, shields badges, and release paths in `README.md` follow standard GitHub and Markdown syntax.
