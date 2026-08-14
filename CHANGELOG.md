# Changelog

## [2026-08-14] - Performance Audit & Optimizations
### Fixed & Changed
- **Database Layer**: Eliminated N+1 queries by joining Playlist and Song tables. Swapped O(N) full table scans with `WHERE id IN (...)` for queue generation.
- **Queue Transition Optimization**: Added `ORDER BY RANDOM() LIMIT 5` for endless playback suggestions.
- **Render Overdraw**: Stripped nested `Surface` components with heavy `shadowElevation` from `NowPlayingScreen`.
- **CPU Offloading**: Hoisted `Palette.from().generate()` to `Dispatchers.Default` to prevent main thread blocking during artwork load.
- **I/O Debouncing**: `LocalQueueRepository` now debounces its DataStore persistence writes by 500ms to eliminate storage thrashing on fast skips.
- **Animations**: Consolidated `shimmerEffect` instances in `NeonSkeleton.kt` to share a single `rememberInfiniteTransition()`, drastically reducing Compose overhead on lists.


All notable changes to this project will be documented in this file.

## [Unreleased] - Milestone 4 (Polish & Optimization)

### Added
- Created 9 stunning dynamic themes (Prism, Vaporwave, Sunset, etc.) with `DynamicTheme.kt`.
- Added completely procedural, math-driven animated splash screen with neon waves (`SplashScreen.kt`).
- Introduced glowing, animated Ambient Backgrounds behind the player powered by Compose Canvas.
- Re-architected UI into a "Glasmorphism" aesthetic, featuring heavily frosted cards (`StatGlassCard`, `GlassSheet`) and neon glows.
- Added elegant Loading Skeletons (`NeonQuickAccessSkeleton`, `NeonListSkeleton`) with shimmering gradients.
- Added dynamic color palette extraction using `Palette` API from Android to theme the UI around the currently playing Album Art.

### Changed
- Moved heavy File I/O operations (missing file scanning and playlist exports) to `Dispatchers.IO` to completely eliminate UI lag and ANRs.
- Replaced hardcoded `Color.White` with dynamic `onSurface` coloring for splash screen elements to seamlessly adapt to both Light and Dark themes.
- Cleaned the codebase by removing all stray debug logs and `TODO` comments.

### Fixed
- Fixed fatal crash during `VectorDrawable` / `AdaptiveIconDrawable` bitmap conversion in `ArtworkImage` by using AndroidX Core's `toBitmap()`.
- Fixed sharp, unnatural horizontal cut-offs in neon waves by extending the `closeToBaseline` parameter to the full screen height.

## [Unreleased] - Milestone 3 (Media Playback & Service)

### Added
- Fully integrated AndroidX Media3 `MediaSessionService` for background playback (`PlaybackService`).
- Created robust `PlaybackRepository` for MediaController connection and playback state flow management.
- Implemented persistent Mini-Player accessible globally across all tabs.
- Added comprehensive Queue management (`QueueBottomSheet`), supporting Play Next and Add to Queue.
- Implemented Smart Playlists (Recently Played, Most Played, Favorites) using local SQLite aggregates.

### Changed
- Converted MainActivity into a single-activity Compose host using Jetpack Navigation.

## [Unreleased] - Milestone 2
### Added
- Created comprehensive `Song` domain model matching MediaStore schema.
- Recreated Repository interfaces (`SongRepository`, `PlaylistRepository`, `AnalyticsRepository`) in the domain layer.
- Added `MediaStoreDataSource` to safely query `MediaStore.Audio.Media.EXTERNAL_CONTENT_URI` filtering out zero-duration elements and non-music audio files.
- Implemented `LocalSongRepository`, `LocalPlaylistRepository`, and `LocalAnalyticsRepository` using Room and MediaStore.
- Created `LibraryUiState` and `LibraryViewModel` with immutable state flow handling.
- Scaffolded `LibraryScreen` with Jetpack Compose, handling runtime permissions before accessing local media.
- Updated `MainActivity` to use `Navigation` via a `DhwaniApp` composable hosting `LibraryScreen`.

### Changed
- Modified `PlaylistEntity`, `PlaylistSongCrossRef`, and `SongAnalyticsEntity` to perfectly match the `data-model.md` schemas avoiding future migration churn.
- Restored `RepositoryModule` inside `AppModule.kt` replacing commented-out implementations with working `@Binds` to `Local*` instances.

## [Unreleased] - Milestone 1

### Added
- Created `.gitignore` file to prevent build artifacts from entering version control (M1-001).
- Generated standard Gradle Wrapper scripts for version 8.6.0 (M1-001).
- Initialized `CHANGELOG.md` and `docs/MASTER_TASK_BOARD.md` to track project progress (M1-001).
- Created a minimal Jetpack Compose `MainActivity` with `@AndroidEntryPoint` to serve as the application's mandatory launch target (M1-005).

### Changed
- Migrated from legacy `composeOptions` to the official Kotlin 2.0 `org.jetbrains.kotlin.plugin.compose` compiler plugin in `build.gradle` and `app/build.gradle` (M1-002).
- Fixed Kotlin and Java JVM target mismatch by aligning compileOptions to Java 17 (M1-008).

### Fixed
- Resolved 7 Groovy deprecation warnings in `app/build.gradle` by updating AGP DSL syntax for property assignments (M1-002).
- Recreated missing Gradle wrapper properties, updated Gradle to version 8.7, and added gradle.properties to ensure AndroidX compatibility (M1-007).
- Replaced missing app icons with standard Android drawable in `AndroidManifest.xml` to fix AAPT linking error during build (M1-008).

### Removed
- Removed ghost `<service>` declaration for `PlaybackService` from `AndroidManifest.xml` to prevent fatal build/launch crashes (M1-003).

### Technical Debt
- Temporarily commented out `RepositoryModule` bindings in `AppModule.kt` and `provideExoPlayerManager` in `PlayerModule.kt` because the target classes were deleted. This bypasses Hilt "Unresolved Reference" compilation failures without injecting artificial stubs. These bindings will be restored in Milestones 2 and 3 when the implementations are rebuilt (M1-004).

### Security & Permissions
- Added `FOREGROUND_SERVICE` and `READ_EXTERNAL_STORAGE` to `AndroidManifest.xml` to satisfy system requirements and support backward compatibility (M1-003).

### Documentation
- Finalized Milestone 1 project documentation, including the `ARCHITECTURE_DECISIONS.md` (ADR) log and Milestone Completion Report (M1-006).

