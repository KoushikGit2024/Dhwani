# 🎧 Dhwani
**Your music. Your device. Your privacy.**

*A hyper-aesthetic, privacy-first offline Android music player meticulously crafted with Jetpack Compose & Media3.*

---

Dhwani is far more than just a music player. It is a premium, locally-hosted listening experience built for audiophiles and design enthusiasts who refuse to compromise on privacy. 

In an era of subscription fatigue and constant cloud telemetry, Dhwani takes a radically different approach. Unlike streaming services, Dhwani never uploads your listening history, never requires a user account, and never modifies your raw music files. Instead, it securely scans your local device and transforms your chaotic folder of MP3s, FLACs, and WAVs into a visually stunning, highly intelligent, privacy-first application. 

It is your music, beautifully presented, completely offline.

---

## 🌌 The Aesthetic Experience

Dhwani is engineered to be as profoundly beautiful as it is functional. It discards the standard, boring UI of traditional offline players and features a bespoke design system built from the ground up natively in Jetpack Compose:

- ✨ **Glassmorphism & Depth:** The UI heavily utilizes translucent, frosted glass components (like our custom `StatGlassCard`). These components dynamically blur the content behind them, creating a floating, multi-layered visual depth that feels incredibly modern and premium.
- 🎨 **Dynamic Theme Engine:** Why settle for one look? Dhwani features 9 meticulously crafted color palettes (including *Indigo Ink*, *Vaporwave*, *Prism*, *Sunset*, *Reef*, and *Rosewood*). When you switch themes, the entire app—including the interactive custom charts and animations—seamlessly recolors and adapts to match your exact vibe without requiring an app restart.
- ⚡ **Procedural Splash Animation:** Booting up Dhwani isn't just a loading screen; it's an event. It features a lightning-fast, multi-layered glowing neon soundwave that procedurally generates itself using pure Compose Canvas math. Multiple waves (Cyan, Magenta, Orange) seamlessly overlap and use `BlendMode.Screen` to burn bright white-hot where the colors intersect, mirroring high-end motion graphics.
- 🖼️ **Ambient Backgrounds:** When you open the full player, the background isn't a solid color. It extracts the dominant colors from the currently playing Album Art and renders a smooth, animated, glowing ambient mesh that breathes in the background.
- 📊 **Glowing Interactive Analytics:** We didn't just build charts; we built glowing, touch-responsive data visualizations. Dive into your listening habits with custom-drawn Canvas charts (like the Listening Trends bar chart and the Time-of-Day pie chart) that react fluidly to your touch with smooth tooltips and animations.

---

## 📱 App Functionality Walkthrough

Dhwani is divided into several powerful core modules, designed to organize and elevate your listening experience:

### 1. The Library
The heart of the app. Upon launching, Dhwani automatically scans your device via the highly efficient Android MediaStore API. It instantly organizes your music into beautiful, easy-to-navigate tabs: **Songs**, **Albums**, and **Artists**. The library supports lightning-fast deep search and advanced sorting algorithms, all handled locally in milliseconds without a single network request.

### 2. The Player & Persistent Mini-Player
A seamless playback experience designed for one-handed use. The globally persistent **Mini-Player** hovers gracefully above the bottom navigation bar, allowing you to pause, play, or skip from literally any screen in the app. Tapping or swiping it up expands the **Full Player**, featuring massive, high-res album art, a silky-smooth scrubbable waveform/progress bar, shuffle/repeat controls, and the aforementioned dynamic ambient background.

### 3. Smart Playlists & Custom Collections
Gone are the days of manually organizing every single track you download. Dhwani automatically generates **Smart Playlists** for you by analyzing your listening habits locally:
- **Recently Played:** Jump right back into exactly what you were just listening to.
- **Most Played:** Your all-time favorites, mathematically ranked by total play count.
- **Favorites:** A dedicated, easily accessible space for tracks you've explicitly "hearted".
Beyond the smart algorithms, you can create infinite custom playlists, seamlessly adding entire albums, artists, or individual tracks with a single tap.

### 4. Profile & Analytics (Your Personal "Wrapped")
Why wait until December to see your listening stats? Dhwani includes a dedicated Profile screen mimicking the famous "Wrapped" experience, but it's available year-round and your data is stored 100% locally. It features:
- **Listening Trends:** An interactive glowing chart showing your listening volume over the past 7 days.
- **Time of Day:** A beautiful, animated pie chart breaking down whether you are a Morning, Afternoon, Evening, or Late-Night listener.
- **Top Stats:** Your top 5 most listened to artists, tracks, and albums of all time.

### 5. Advanced Settings & Folder Filtering
Take absolute, granular control of your library. The settings menu allows you to change the app's theme on the fly, but its most powerful feature is **Folder Filtering**. Selectively blacklist folders (like WhatsApp Voice Notes, alarm ringtones, or hidden system folders) so they never pollute your pristine music library ever again.

---

## 🛠️ Technology Stack & Architecture

Dhwani is built using the absolute latest Android development best practices. It strictly adheres to Clean Architecture principles and a Unidirectional Data Flow (UDF), ensuring the codebase is scalable, testable, and highly performant.

### UI Layer (Jetpack Compose)
- **Declarative UI**: 100% Jetpack Compose for a highly reactive, state-driven interface. No XML layouts are used for screens.
- **Material Design 3**: Fully integrated with Material 3 dynamic theming, extended with our 9 custom hardcoded theme palettes for a premium feel.
- **Custom Graphics**: Extensive use of Compose `Canvas` for hardware-accelerated drawing, enabling the procedural multi-layered splash screens, ambient backgrounds, and the glowing, touch-interactive data visualization charts.

### Presentation Layer (MVVM)
- **ViewModels**: Lifecycle-aware `ViewModel` components manage UI state, process user intents, and interact with the Domain layer.
- **StateFlow**: Unidirectional Data Flow is maintained by exposing read-only `StateFlow` from ViewModels, ensuring the Compose screens always reflect the latest state deterministically.

### Domain Layer (Clean Architecture)
- **Use Cases**: Complex business logic (e.g., calculating time-of-day listening metrics, generating smart playlists, parsing folder hierarchies) is encapsulated in isolated, easily testable Use Case classes.
- **Repository Pattern**: Interfaces define data operations (`AnalyticsRepository`, `SongRepository`), abstracting away the concrete data sources from the Presentation layer.
- **Media3 Architecture**: The `PlaybackService` acts as the single source of truth for audio state. The UI communicates with this robust background service entirely via the modern `MediaController` API.

### Data Layer
- **Room Database (SQLite)**: Local, high-performance database for persisting `PlaybackEvent`s, `Playlist`s, and `FolderFilter` configurations. Utilizes Coroutine Flows to provide reactive, real-time query updates to the UI.
- **DataStore Preferences**: Type-safe, asynchronous local storage for user settings (e.g., active theme, smart playlist thresholds, dynamic color toggles).
- **MediaStore API**: Scans and parses the device's local audio files instantly. It leverages MediaStore cursors to read metadata without duplicating files or mutating original tags.

### Dependency Injection & Concurrency
- **Dagger Hilt**: Automates dependency injection across the Application, ViewModels, Services, and Repositories, ensuring loose coupling and easy mocking.
- **Kotlin Coroutines & Flow**: Heavy use of asynchronous programming for database I/O, MediaStore scanning, and reactive UI updates, ensuring the Main thread is never blocked and the UI remains buttery smooth at 120hz.

---

## 📂 Project Structure

Dhwani follows a strictly modular, feature-based package structure inside `app/src/main/java/com/yourname/dhwani/`:

```text
app/src/main/java/com/yourname/dhwani/
├── core/
│   └── utils/          # Extension functions, formatters, and global helpers
├── data/
│   ├── local/          # Room database (entities, DAOs, Datastore)
│   ├── repository/     # Data sources bridging local DB and MediaStore
│   └── source/         # Abstract data source interfaces
├── di/                 # Dagger Hilt dependency injection modules
├── domain/             # Core business logic (Clean Architecture)
│   ├── model/          # Pure Kotlin data classes (Song, Album, PlaybackEvent)
│   ├── playback/       # Domain representations of playback state
│   ├── provider/       # Smart playlist generation logic
│   └── repository/     # Interfaces defining data contracts
├── prefs/              # DataStore preference definitions
├── service/            # Background MediaSessionService and Playback logic
├── ui/                 # Presentation layer (Jetpack Compose)
│   ├── album/          # Album details screen
│   ├── analytics/      # Profile & Statistics screens
│   ├── artist/         # Artist details screen
│   ├── category/       # Library categorizations
│   ├── components/     # Reusable UI (GlassCard, MiniPlayer, Charts)
│   ├── debug/          # Developer tools and debug screens
│   ├── folder/         # Folder filtering and browsing
│   ├── home/           # Main landing screen
│   ├── library/        # Songs, Albums, Artists views
│   ├── navigation/     # Jetpack Navigation and main scaffold
│   ├── nowplaying/     # Expanded player UI
│   ├── permission/     # Runtime permission requests
│   ├── playlists/      # Smart & Custom playlists UI
│   ├── profile/        # User profile and listening habits
│   ├── queue/          # Playback queue management
│   ├── scan/           # MediaStore scanning UI
│   ├── search/         # Deep library search
│   ├── settings/       # App preferences
│   ├── splash/         # Procedural neon intro animation
│   └── theme/          # 9-palette dynamic theme engine (Color, Type, Shapes)
└── MainActivity.kt     # Single-Activity entry point
```

---

## 🔒 Philosophy

Dhwani follows three unbreakable principles:
1. **Offline First:** No cloud sync. No required internet connection. Your music plays instantly, regardless of your signal strength.
2. **Privacy First:** Your data never leaves your device. Period. We do not collect telemetry, crash logs, or listening habits.
3. **User Data is Sacred:** We store only your custom playlists, user preferences, and local listening analytics on the internal storage of your device.

---

## 🚀 Building & Running

### Requirements
- Android Studio (latest stable, currently Jellyfish or Koala)
- JDK 17
- Android SDK 35
- Gradle 8.6+
- Kotlin 2.x (with Compose Compiler 2.0+)

### Build Instructions
To compile the app in debug mode, open the terminal in the root directory and run:
```bash
./gradlew assembleDebug
```

To install directly to a connected device or emulator:
```bash
./gradlew installDebug
```

---

## 📖 Documentation

If you are contributing or want to understand the system design deeper, start here:
| Document | Purpose |
|-----------|----------|
| `00_PROJECT_VISION` | Why Dhwani exists and its core principles |
| `01_ARCHITECTURE` | System architecture, UDF, and Media3 flow |
| `02_FEATURE_SPECIFICATIONS` | Product requirements and feature scope |
| `03_DATA_MODEL` | Database design, entities, and MediaStore mapping |
| `04_DEVELOPMENT_RULES` | Development workflow, branching, and code style |

*(Note: See the `/docs` folder in the repository root for these detailed markdown files).*

---

## 🤝 Contributing
While Dhwani is built as a personal offline sanctuary, we welcome improvements! If you want to contribute, please ensure you read the `04_DEVELOPMENT_RULES` document first. We highly value clean architecture, strict UDF, and maintaining the highly polished aesthetic of the application.

---

## 🧭 Long-Term Vision

Dhwani aims to become the definitive offline music player on the Android platform by combining:
- **Beautiful, Uncompromised Design**
- **Intelligent, On-Device Analytics**
- **Complete, Unwavering Privacy**
- **Reliable, Battery-Efficient Playback**
- **Zero Advertisements & Zero Subscriptions**

---

Built with ❤️ using Kotlin and Jetpack Compose.
