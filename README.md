<div align="center">

<img src="app/src/main/res/drawable/img_nexo_dino_logo.png" width="112" alt="Nexo Dino Logo" />

# NEXO DINO

**A faithful Chrome-Dino-inspired 2D pixel-art endless runner built with Kotlin & Jetpack Compose, wrapped in a Minimal Editorial 2D interface.**

[![Latest Release](https://img.shields.io/github/v/release/nguyenthanhan12062001/NEXO-DINO?style=for-the-badge&color=111111&labelColor=F4F1EA)](https://github.com/nguyenthanhan12062001/NEXO-DINO/releases)
[![Platform](https://img.shields.io/badge/Android-Min%20SDK%2024%20%7C%20Target%2036-3DDC84?style=for-the-badge&logo=android&logoColor=white)](app/build.gradle.kts)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](gradle/libs.versions.toml)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09.00-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](gradle/libs.versions.toml)

[Features](#-key-highlights) • [Gameplay & Controls](#-gameplay--chrome-dino-physics) • [Themes & Skins](#-themes--dino-skins) • [Auto-Updater](#-in-app-github-auto-updater) • [Architecture](#-project-architecture) • [Build & Versioning](#-build-testing--versioning)

</div>

---

## 📖 Overview

**Nexo Dino** (`com.nexo.dino.an`) brings the crisp rhythm, silhouettes, and responsive physics of the classic Chrome T-Rex runner to Android landscape gaming (`sensorLandscape`), paired with a clean **Minimal Editorial 2D** UI, procedural **44.1 kHz retro audio synthesis**, **60–144 Hz adaptive display pacing**, **4-language instant localization**, and a built-in **GitHub Releases APK auto-updater**.

Every screen—from the asymmetric Main Menu and horizontal Split-Pane Settings to the 2-column Skin Showcase and frosted Game Over card—is rendered natively in **Jetpack Compose** and **Canvas**, with zero third-party game engine overhead.

---

## ✨ Key Highlights

- **Authentic T-Rex Pixel Sprites (`22×24` / `28×14` Grids)** — Crisp pixel-art silhouettes anchored consistently across 7+ states (`Idle/Blink`, `Run 1/2`, `Jump`, `Fall`, `Land Squash`, `Duck 1/2`, `Dead`).
- **Tuned Chrome-Dino Physics** — Smooth ~22-second opening glide from center screen (`320 px/s`) to the left anchor (`560 px/s`), gradually scaling up to `1020 px/s` with variable jump height, mid-air fast-fall, collision hitstop (`55 ms`), and heavy-landing dust bursts.
- **Minimal Editorial 2D UI** — Asymmetric Main Menu with live animated T-Rex stage, Floating Pill Navigation Rail, Split-Pane Settings, Top-10 local Leaderboard, and interactive Onboarding overlay.
- **6 Curated Themes + Dynamic Weather** — Classic monochrome **Ink & Paper** default (`CLASSIC` switches seamlessly to chalk-white on dark night cycles) alongside **Dusk Mirage**, **Glacier Drift**, **Matcha Zen**, **Neon Grid**, and **Custom Studio**.
- **6 Unlockable Pixel Skins** — Distinct pixel-art accessories (`Chrome Original`, `Bandana Runner`, `Desert Explorer`, `Royal Rex`, `Cyber Visor`, `Fossil Rex`) unlocked directly through high-score progression.
- **44.1 kHz Procedural Retro Audio** — Pure software-synthesized `AudioTrack` waveforms for jumps, 100-pt milestones, landings, ducking, impacts, and game over—no static MP3 bloat.
- **Adaptive Hardware Pacing** — Detects `60 / 90 / 120 / 144 Hz` displays, power-saver mode, and thermal throttling to balance frame smoothness and battery draw.
- **Built-In GitHub OTA Updater** — Checks [GitHub Releases](https://github.com/nguyenthanhan12062001/NEXO-DINO/releases), prompts for unknown-source install permission if needed, downloads the APK with progress & integrity validation, installs via `PackageInstaller` (with `FileProvider` manual fallback), and cleans up cached APKs after installation.

---

## 🎮 Gameplay & Chrome-Dino Physics

### Controls
Designed specifically for fast, conflict-free landscape touch play—no cluttered virtual D-pads or extra jump buttons:

| Input | Action | Notes |
| --- | --- | --- |
| **Tap / Hold Playfield** | Jump (Variable Height) | Hold longer for a higher arc; release early for controlled low hops |
| **Hold Bottom-Right Button** | Duck / Fast-Fall | Crouches horizontally on ground; triggers high-gravity fast-fall mid-air + dust burst on landing |
| **Top-Right Button** | Pause / Resume | Opens clean pause overlay without breaking run state |

### Mechanics & Pacing
- **Opening Acceleration Curve**: Runs start slowly near center stage (`x = 430f`, speed `320f`) and smoothly glide leftward over `~22s` (`EARLY_ACCEL_SCORE = 400f`) into the stable left running anchor (`x = 128f`, speed `560f`), climbing gradually toward `MAX_SPEED = 1020f`.
- **Obstacles & Skill Waves**:
  - 3 Cactus silhouettes (single, wide, cluster) + Pterodactyls across 3 altitudes (`LOW`, `MID`, `HIGH`).
  - Curated 2-obstacle **Skill Waves** begin appearing at `>= 300` points with speed-scaled reaction spacing.
- **3-Heart Resilience**: Collisions trigger a `55 ms` hitstop, brief invulnerability blink, and screen shake instead of unfair instant deaths on minor mistakes.
- **Classic HUD Polish**: 3-blink milestone flash every `100` points, live `NEW BEST` pill when surpassing `HI`, and automatic day/night sky transitions.

---

## 🎨 Themes & Dino Skins

### Appearance Themes (`Theme.kt` / `Color.kt`)
All menus, HUD elements, ground lines, obstacles, and particle weather sync automatically with the active theme while keeping gameplay contrast sharp:

| Theme Key | Display Name | Style & Palette | Ambient Weather FX |
| --- | --- | --- | --- |
| `CLASSIC` | **Ink & Paper** *(Default)* | Minimal monochrome white/black paper & ink (inverts cleanly at night) | Clear |
| `DESERT` | **Dusk Mirage** | Warm sand parchment & terracotta ink | Sand Drift (`SAND_DRIFT`) |
| `OCEAN` | **Glacier Drift** | Crisp glacier blue & deep sea slate | Snowfall (`SNOWFALL`) |
| `FOREST` | **Matcha Zen** | Soft sage paper & moss-ink contrast | Mist (`MIST`) |
| `SUNSET` | **Neon Grid** | Synthwave violet sky & electric dusk accents | Neon Streaks (`NEON_STREAKS`) |
| `CUSTOM` | **Custom Studio** | 4 presets (*Editorial, Cyber, Amber, Mint*) + 4 live hex swatches with auto luminance contrast | Configurable |

### Unlockable Dino Skins (`PixelSprites.kt`)
All skins share consistent `22×24` standing and `28×14` ducking anchor bounds so hitboxes remain 100% fair:

| Skin | Unlock Score | Pixel Accessory |
| --- | --- | --- |
| **Chrome Original** | `0` pts *(Default)* | Pure silhouette faithful to the classic Chrome T-Rex |
| **Bandana Runner** | `250` pts | Trailing pixel headband |
| **Desert Explorer** | `600` pts | Wide-brim pixel explorer hat |
| **Royal Rex** | `1,000` pts | Pixel gold crown |
| **Cyber Visor** | `1,500` pts | Glowing pixel visor |
| **Fossil Rex** | `2,200` pts | Exposed skeletal rib & skull detail |

---

## 🔄 In-App GitHub Auto-Updater

Nexo Dino includes a zero-dependency OTA updater in `AppUpdateManager.kt` backed by GitHub Releases (`nguyenthanhan12062001/NEXO-DINO`):

```mermaid
flowchart LR
    A[Check GitHub Releases API] --> B{Newer SemVer?}
    B -- No --> C[Show Up-to-Date Status]
    B -- Yes --> D{Install Permission Granted?}
    D -- No --> E[Open ACTION_MANAGE_UNKNOWN_APP_SOURCES]
    E --> D
    D -- Yes --> F[Download APK + Verify ZIP 'PK' Header]
    F --> G[Install via PackageInstaller Session]
    G -- Auto Install OK --> H[Cleanup Cached APKs on Startup]
    G -- Fallback Needed --> I[Show Manual FileProvider Install Button]
    I --> H
```

- **Endpoints**: Queries `/releases/latest` with `/releases` fallback and parses release notes + `.apk` assets.
- **Validation**: Verifies downloaded binary integrity (`PK` ZIP magic bytes) in `cacheDir/updates/`.
- **Clean Lifecycle**: Automatically purges stale downloaded APKs after a successful update or on next app launch.

---

## 🏗 Project Architecture

The codebase follows a clean **MVVM + Unidirectional StateFlow** architecture with Jetpack Compose:

```text
NEXO-DINO/
├── app/src/main/java/com/example/
│   ├── MainActivity.kt                  # Edge-to-edge host, orientation, update & lifecycle wiring
│   ├── MainViewModel.kt                 # Central StateFlow state, persistence & game coordination
│   ├── audio/
│   │   ├── AudioSynthesizer.kt          # 44.1 kHz PCM waveform synthesis (square/triangle/noise)
│   │   └── RetroAudioEngine.kt          # Sound pool & event playback controller
│   ├── data/
│   │   ├── AppLanguage.kt               # Supported locale definitions (EN, VI, ID, ZH_CN)
│   │   ├── GameModels.kt                # Theme, Skin, Obstacle, Particle & UI state models
│   │   ├── NexoPreferencesRepository.kt # Jetpack DataStore persistence (scores, themes, settings)
│   │   └── StringsCatalog.kt            # Instant in-app 4-language string catalog
│   ├── game/
│   │   ├── GameEngine.kt                # Fixed-timestep physics, hitbox collision, wave spawner
│   │   └── PixelSprites.kt              # 22x24 / 28x14 pixel matrices & skin accessory overlays
│   ├── hardware/
│   │   ├── AdaptiveDisplayController.kt # Refresh rate detection (60–144 Hz) & frame pacing
│   │   └── DeviceProfileManager.kt      # Thermal & power-saver profile heuristics
│   ├── ui/
│   │   ├── components/
│   │   │   └── PixelUiComponents.kt     # Editorial cards, pixel sprites, floating rails, badges
│   │   ├── screens/
│   │   │   ├── MainMenuScreen.kt        # Asymmetric masthead, live T-Rex stage, update badge
│   │   │   ├── GameplayScreen.kt        # Canvas playfield, HUD, touch jump & duck/fast-fall zones
│   │   │   ├── GameOverScreen.kt        # Frosted editorial summary & instant retry CTA
│   │   │   ├── SettingsScreen.kt        # Horizontal Split-Pane Settings container
│   │   │   ├── SettingsTabs.kt          # Theme, Play, Audio, and System configuration panes
│   │   │   ├── SkinSelectorScreen.kt    # 2-column pixel-art Skin showcase & unlock tracker
│   │   │   ├── LeaderboardScreen.kt     # Top-10 local runs & personal statistics
│   │   │   ├── OnboardingOverlay.kt     # First-run interactive control guide
│   │   │   ├── SplashScreen.kt          # Editorial launch intro
│   │   │   ├── AboutDialog.kt           # App info, credits & version metadata
│   │   │   └── UpdateDialog.kt          # Release notes, progress bar & APK install controls
│   │   └── theme/
│   │       ├── Color.kt                 # 6 curated palettes & Custom Studio presets
│   │       ├── Theme.kt                 # Dynamic Material 3 & editorial color tokens
│   │       └── Type.kt                  # Typography scale & monospace HUD styling
│   └── update/
│       └── AppUpdateManager.kt          # GitHub Releases API client, APK downloader & installer
├── app/src/test/java/com/example/
│   ├── NexoDinoUnitTests.kt             # Physics, themes, skins, localization & SemVer tests
│   ├── ExampleRobolectricTest.kt        # Robolectric JVM environment tests
│   └── ExampleUnitTest.kt               # Baseline unit tests
├── gradle/
│   ├── libs.versions.toml               # Centralized dependency catalog
│   └── versioning.gradle.kts            # Reads version.json into Gradle & generates CHANGELOG.md
├── docs/
│   └── VERSIONING_AND_WORKFLOW_LIFECYCLE.md
├── scripts/ci/                          # Workflow comparison, rollback & validation scripts
├── version.json                         # Single source of truth for stable & beta versions
└── CHANGELOG.md                         # Auto-generated release history
```

---

## 🛠 Tech Stack

| Category | Technology / Version |
| --- | --- |
| **Language** | Kotlin `2.4.21` |
| **UI Framework** | Jetpack Compose BOM `2024.09.00` (Material 3, Canvas, Material Icons Extended) |
| **Android Gradle Plugin** | AGP `9.1.1` (`compileSdk 36`, `minSdk 24`, `targetSdk 36`, Java 11) |
| **Architecture & State** | MVVM, Kotlin Coroutines `1.10.2`, `StateFlow`, `lifecycle-runtime-compose` `2.8.7` |
| **Local Persistence** | Jetpack `datastore-preferences` `1.1.7` |
| **Audio & OTA Networking** | Native Android `AudioTrack` (`44.1 kHz` PCM) & `HttpURLConnection` + `PackageInstaller` |
| **Testing** | JUnit `4.13.2`, Robolectric `4.16.1`, `kotlinx-coroutines-test`, Compose UI Test JUnit4 |

---

## 🚀 Build, Testing & Versioning

### Prerequisites
- **JDK 11+**
- **Android SDK** (API 36)

### Local Build & Tests
```bash
# Clone repository
git clone https://github.com/nguyenthanhan12062001/NEXO-DINO.git
cd NEXO-DINO

# Build debug APK
./gradlew assembleDebug

# Run all local JVM & Robolectric unit tests
./gradlew :app:testDebugUnitTest
```

### Versioning & Release Automation
Version metadata is driven by [`version.json`](version.json) via [`gradle/versioning.gradle.kts`](gradle/versioning.gradle.kts) (current stable: **`v1.3.0`** / `versionCode: 7`; next beta baseline: **`v1.4.0-beta.1`** / `versionCode: 8`):

```bash
# Validate monotonic versionCode, released tags, and version history integrity
./gradlew validateVersionHistory

# Regenerate CHANGELOG.md from version.json
./gradlew generateChangelog

# Validate GitHub Actions workflows locally
bash scripts/ci/validate-workflows.sh
```

See [Versioning & Workflow Lifecycle](docs/VERSIONING_AND_WORKFLOW_LIFECYCLE.md) and [CHANGELOG.md](CHANGELOG.md) for CI/CD workflow details, release signing secrets, and full release notes.

---

## 🌐 Localization

Switch languages instantaneously in **Settings → System** without restarting the app:

- 🇺🇸 **English** (`EN`)
- 🇻🇳 **Tiếng Việt** (`VI`)
- 🇮🇩 **Bahasa Indonesia** (`ID`)
- 🇨🇳 **简体中文** (`ZH_CN`)

---

## 👤 Author & Releases

- **Developer**: **Nguyen Thanh An**
- **Releases & APK Downloads**: [github.com/nguyenthanhan12062001/NEXO-DINO/releases](https://github.com/nguyenthanhan12062001/NEXO-DINO/releases)

<div align="center">

*Built with precision pixels and Chrome-Dino nostalgia.*

</div>
