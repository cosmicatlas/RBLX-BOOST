# RBLX Boost

A lightweight Android companion launcher for Roblox, built with Kotlin and Jetpack Compose.

## Current status
The first foundation build includes:
- Dark dashboard UI
- Shortcut to launch the official Roblox app
- Available RAM, display refresh-rate, battery-temperature and Android-version readings
- Smooth, Balanced and Battery profile selectors (informational presets only)
- GitHub Actions workflow to build a debug APK

## Requirements
- Android 8.0 Oreo (API 26) or newer
- No root access required

## Important limitations
Android does not let an ordinary app safely force another app to render at a higher FPS or provide a reliable live FPS counter for Roblox. The profile selector currently provides guidance only; it does not modify system settings or Roblox files.

## Build
Run `gradle assembleDebug` with JDK 17. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds the APK after pushes to `main`. Download it from the workflow run's Artifacts section.
