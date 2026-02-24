# 🎧 Dhwani — Bold Futuristic Music Player

A modern Android music player built with **Kotlin + Jetpack Compose + Media3**, designed with a bold neo-futuristic UI aesthetic.

Target SDK: 35  
Optimized for: Android 13+  

---

## 🚀 Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- Media3 (ExoPlayer)
- Hilt (Dependency Injection)
- Room (Local Database)
- DataStore (Preferences)
- Coroutines & Flow
- MVVM Architecture

---

## 📱 Features

- 🎵 Local audio playback (Android 13+ compliant)
- 📀 Auto-load song metadata & album art
- 🔔 Media-style notification with playback controls
- 💾 Persistent user preferences via DataStore
- ⚡ Smooth Compose animations
- 🌌 Bold Neo-Futuristic UI
- 🎚 Background playback with Foreground Service
- 🧠 Clean MVVM architecture

---

## 🔐 Android 13+ Permissions

This app uses scoped media permissions:

- READ_MEDIA_AUDIO
- POST_NOTIFICATIONS (for playback controls)

---

## 🧠 Architecture

MVVM + Clean separation of layers:

UI (Compose)  
↓  
ViewModel  
↓  
Repository  
↓  
Room Database + Media3 Player  

---

## 📂 Project Structure

```
app/
└── src/
    └── main/
        ├── AndroidManifest.xml
        ├── java/
        │   └── com/
        │       └── yourname/
        │           └── dhwani/
        │               ├── MainActivity.kt
        │               │
        │               ├── di/
        │               │   └── AppModule.kt
        │               │
        │               ├── data/
        │               │   ├── local/
        │               │   │   ├── SongEntity.kt
        │               │   │   ├── SongDao.kt
        │               │   │   └── AppDatabase.kt
        │               │   │
        │               │   └── repository/
        │               │       └── MusicRepository.kt
        │               │
        │               ├── player/
        │               │   ├── PlaybackService.kt
        │               │   └── PlayerManager.kt
        │               │
        │               ├── ui/
        │               │   ├── theme/
        │               │   │   ├── Color.kt
        │               │   │   ├── Type.kt
        │               │   │   └── Theme.kt
        │               │   │
        │               │   ├── screens/
        │               │   │   ├── HomeScreen.kt
        │               │   │   └── PlayerScreen.kt
        │               │   │
        │               │   └── components/
        │               │       ├── FuturisticCard.kt
        │               │       └── GradientButton.kt
        │               │
        │               └── viewmodel/
        │                   └── PlayerViewModel.kt
        │
        └── res/
            ├── drawable/
            ├── values/
            └── xml/
```

---

## 🎨 UI Design Philosophy

Dhwani follows a **Bold Neo-Futuristic design system**:

- High contrast dark surfaces
- Neon accent colors (electric blue / violet / magenta)
- Gradient overlays
- Soft glow effects
- Glassmorphism-inspired layered depth
- Smooth animated transitions

---

## ▶️ How to Run

1. Clone the repository
2. Open in Android Studio (latest stable)
3. Sync Gradle
4. Run on Android 13+ device or emulator

---

## 🏗 Production Notes

- Uses Foreground Service with mediaPlayback type
- Scoped media permissions (Android 13 compliant)
- Lifecycle-aware Media3 integration
- Optimized Compose recomposition
- No context leaks
- Follows modern Android best practices

---

Made with ⚡ Kotlin + Compose + Media3