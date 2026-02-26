# 💎 Pépite - Shopping Deal Scanner

An Android app that records your screen while browsing shopping apps, analyzes the content with Gemini AI, and finds the best deals (pépites) for you.

## 🏗️ Architecture

```
pepite-app/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/pepite/app/
│   │   │   ├── PepiteApplication.kt          # App class + notification channels
│   │   │   ├── MainActivity.kt               # Main entry point
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   │   ├── PepiteDatabase.kt     # Room database
│   │   │   │   │   ├── PepiteDao.kt          # Pepite CRUD operations
│   │   │   │   │   ├── ScanDao.kt            # Scan CRUD operations
│   │   │   │   │   ├── UserProfileDao.kt     # User profile operations
│   │   │   │   │   └── PreferencesManager.kt # DataStore preferences
│   │   │   │   ├── model/
│   │   │   │   │   └── Pepite.kt             # Data models (Pepite, Scan, etc.)
│   │   │   │   └── remote/
│   │   │   │       └── GeminiApiClient.kt    # Gemini 1.5 Flash API client
│   │   │   ├── service/
│   │   │   │   ├── ScreenRecordService.kt    # MediaProjection screen recording
│   │   │   │   ├── PepiteTileService.kt      # Quick Settings Tile
│   │   │   │   ├── FloatingBubbleService.kt  # Floating bubble overlay
│   │   │   │   └── MediaProjectionPermissionActivity.kt
│   │   │   └── ui/
│   │   │       ├── MainViewModel.kt          # Main ViewModel
│   │   │       ├── theme/                    # Midnight Trading theme
│   │   │       ├── components/               # Reusable UI components
│   │   │       ├── navigation/               # Navigation routes & graph
│   │   │       └── screens/                  # All app screens
│   │   └── res/
│   │       ├── drawable/                     # Vector drawables
│   │       └── values/                       # Strings, themes
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## 📱 Screens

| Screen | Description |
|--------|-------------|
| 🚀 Splash | Animated logo with gold theme |
| 👋 Onboarding (3 pages) | Welcome, permissions, tile setup |
| 🔐 Login / Register / Forgot Password | Auth flow |
| 🎓 Tutorial (3 overlays) | How to scan, bubble, results |
| 🏠 Dashboard | Feed of pepites with stats |
| 📡 Scan Overlay | Floating bubble during recording |
| 📋 Results List | Scan results with summary |
| 💎 Pepite Detail | Full analysis with pricing |
| ❤️ Favorites | Saved pepites |
| 🗑️ Trash | Deleted items |
| 🕒 History | Past scans |
| ⚙️ Settings | App configuration |
| ✏️ Edit Profile | User profile management |
| 💳 Subscription | Plan management |
| 👑 Premium | Upgrade page |
| 🔔 Notification Settings | Sound, vibration, alerts |
| 🆘 Help | FAQ & support |

## 🎨 Design System

- **Theme**: "Midnight Trading" - OLED Black (#000000)
- **Accent**: Gold (#FFD700)
- **Profit**: Green (#00E676)
- **Loss**: Red (#FF5252)
- **Recording**: Red (#FF1744)
- **Typography**: System font (Roboto) with bold weights for prices

## 🔧 Key Features

### Quick Settings Tile
- Tap to start/stop screen recording
- Shows active state when recording

### Floating Bubble
- Messenger-style floating bubble
- Rotating red border during recording
- Tap to stop, long-press to hide
- Draggable with edge snapping

### Screen Recording + AI Analysis
1. MediaProjection captures screen at half resolution
2. Video compressed to 2Mbps H.264
3. Uploaded to Gemini File API
4. Gemini 1.5 Flash analyzes for deals
5. Results parsed and stored in Room DB

### Haptic Feedback
- Short vibration on record start
- Double vibration on record stop

### Swipe Actions
- Swipe right → Save to favorites
- Swipe left → Move to trash

## 🛠️ Tech Stack

| Technology | Purpose |
|-----------|---------|
| Kotlin | Language |
| Jetpack Compose | UI Framework |
| Material 3 | Design System |
| Room | Local Database |
| Ktor | HTTP Client |
| Kotlinx Serialization | JSON Parsing |
| DataStore | Preferences |
| Coil 3 | Image Loading |
| Navigation Compose | Screen Navigation |

## 🚀 Setup

1. Open in Android Studio
2. Add your Gemini API key in `gradle.properties`:
   ```
   GEMINI_API_KEY=your_api_key_here
   ```
3. Build and run on Android 10+ device
4. Add the "Pépite Scan" tile to Quick Settings

## 📋 Requirements

- Android 10 (API 29) minimum
- Android 15 (API 35) target
- Permissions: Screen recording, notifications, overlay
