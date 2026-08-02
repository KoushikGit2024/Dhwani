# Dhwani

> Your music. Your device. Your privacy.

Dhwani is a modern offline Android music player built with Jetpack Compose and Media3.

Unlike streaming services, Dhwani never uploads your listening history, never requires an account, and never modifies your music files.

Instead, it transforms your local music library into a beautiful, intelligent, and privacy-first listening experience.

---

# Philosophy

Dhwani follows three simple principles.

- Offline First
- Privacy First
- User Data is Sacred

Songs always remain on your device.

Dhwani stores only playlists, preferences, and analytics.

---

# Core Features

- Unlimited playlists
- Spotify-like listening analytics
- Beautiful playback experience
- Bluetooth headset controls
- Background playback
- Lock screen controls
- Media notification
- Smart playlists
- Favorites
- Recently Played
- Most Played
- Powerful search
- Neo-futuristic Material 3 UI

---

# Technology Stack

## Language

Kotlin

## UI

Jetpack Compose

Material 3

## Dependency Injection

Hilt

## Database

Room

## Preferences

DataStore

## Playback

Android Media3

ExoPlayer

MediaSessionService

## Local Music

Android MediaStore

---

# Project Structure

```

app/
├── data/
├── database/
├── playback/
├── repositories/
├── ui/
├── viewmodels/
├── navigation/
├── analytics/

docs/
├── project-vision.md
├── architecture.md
├── feature-specifications.md
├── data-model.md
├── development-rules.md
├── roadmap.md
├── decisions.md

```

---

# Documentation

Start here if you are contributing.

| Document | Purpose |
|-----------|----------|
| 00_PROJECT_VISION | Why Dhwani exists |
| 01_ARCHITECTURE | System architecture |
| 02_FEATURE_SPECIFICATIONS | Product requirements |
| 03_DATA_MODEL | Database design |
| 04_DEVELOPMENT_RULES | Development workflow |
| 05_ROADMAP | Current progress |
| 06_DECISIONS | Architecture decisions |

---

# Development Workflow

Every task follows this process.

1. Inspect the codebase.
2. Produce an implementation plan.
3. Wait for approval.
4. Implement one task.
5. Verify the build.
6. Verify runtime.
7. Update documentation.
8. Commit changes.

One task = One commit.

---

# Building

Requirements

- Android Studio (latest stable)
- JDK 17
- Android SDK 35
- Gradle 8.6+
- Kotlin 2.x

Build

```
./gradlew assembleDebug
```

Run

```
./gradlew installDebug
```

---

# Principles

Never duplicate MediaStore.

Never delete user analytics.

Never use destructive migrations.

Never commit broken builds.

Never implement undocumented architecture.

---

# Current Status

Current Version

v0.1.0

Current Milestone

Project Recovery

Build Status

🟡 Under Development

---

# Long-Term Vision

Dhwani aims to become the best offline music player on Android by combining:

- beautiful design
- intelligent analytics
- complete privacy
- reliable playback
- zero advertisements
- zero subscriptions
- zero cloud dependency

---

Built with ❤️ using Kotlin and Jetpack Compose.
