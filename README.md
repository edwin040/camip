# Color Palette Camera

Android Native Kotlin camera application. This repository is the official development home for Color Palette Camera.

## Phase 1 — Foundation
- Kotlin + Android Gradle Plugin
- Jetpack Compose and Navigation
- Hilt dependency injection
- Room database foundation
- Permission policy helpers
- Minimum Android 8.0 (API 26)

Camera hardware integration is intentionally excluded from Phase 1. The camera module will only begin after foundation build and tests pass.

## Build requirements
- JDK 17
- Android SDK Platform 35
- Gradle 8.11.1

## Build
```bash
gradle wrapper --gradle-version 8.11.1
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Foundation CI is configured to run unit tests and assemble a debug APK on pushes to `main`.
