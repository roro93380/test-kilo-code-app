# Active Context: Pépite Android App

## Current State

**Project Status**: ✅ Full Android app created in `pepite-app/` directory

The project is a complete Android application (Kotlin + Jetpack Compose) called "Pépite" - a shopping deal scanner that records the screen, analyzes content with Gemini AI, and finds profitable deals.

## Recently Completed

- [x] Full Android project structure with Gradle build system
- [x] Kotlin + Jetpack Compose UI framework
- [x] "Midnight Trading" OLED dark theme (#000000 background, #FFD700 gold accent)
- [x] Quick Settings Tile (PepiteTileService) for launching scans
- [x] MediaProjection screen recording service
- [x] Floating bubble overlay (Messenger-style) with rotating red border
- [x] Gemini 1.5 Flash API integration for video analysis
- [x] Room database with DAOs for Pepite, Scan, UserProfile
- [x] DataStore preferences for app settings
- [x] Navigation Compose with full nav graph
- [x] All 17 screens implemented:
  - Splash Screen (animated logo)
  - Onboarding (3 pages: welcome, permissions, tile setup)
  - Login / Register / Forgot Password
  - Tutorial (3 overlays)
  - Dashboard (feed with stats, empty state)
  - Results List
  - Pepite Detail (financial analysis)
  - Favorites
  - Trash (with empty trash)
  - History
  - Settings
  - Edit Profile
  - Subscription
  - Premium Upgrade
  - Notification Settings
  - Help (FAQ)
- [x] Swipe actions on cards (right=favorite, left=trash)
- [x] Haptic feedback (vibration on start/stop recording)
- [x] Notification system (recording, analyzing, results)
- [x] ProGuard rules for release builds
- [x] App icons (adaptive icons with gold gem design)

## Current Structure

| Directory | Purpose | Status |
|-----------|---------|--------|
| `pepite-app/` | Android app root | ✅ Complete |
| `pepite-app/app/src/main/java/com/pepite/app/` | Kotlin source | ✅ Complete |
| `pepite-app/app/src/main/java/com/pepite/app/data/` | Data layer (Room, API) | ✅ Complete |
| `pepite-app/app/src/main/java/com/pepite/app/service/` | Android services | ✅ Complete |
| `pepite-app/app/src/main/java/com/pepite/app/ui/` | UI layer (Compose) | ✅ Complete |
| `pepite-app/app/src/main/res/` | Resources | ✅ Complete |

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Database**: Room
- **Network**: Ktor
- **Serialization**: Kotlinx Serialization
- **Navigation**: Navigation Compose
- **Preferences**: DataStore
- **Image Loading**: Coil 3
- **AI**: Gemini 1.5 Flash API

## Setup Instructions

1. Open `pepite-app/` in Android Studio
2. Set `GEMINI_API_KEY` in `gradle.properties`
3. Build and run on Android 10+ device
4. Add "Pépite Scan" tile to Quick Settings

## Session History

| Date | Changes |
|------|---------|
| Initial | Next.js template created |
| 2026-02-26 | Full Pépite Android app created with all 17 screens, services, and Gemini AI integration |
| 2026-02-26 | Verified app code structure, added missing app icons (adaptive icons with gold gem design) |
