# Axiom

**Axiom** is a gamified mathematics and physics learning app. Android is the first target; a Windows desktop client is planned.

## Languages
- Russian
- English
- Simplified Chinese

## Current Android prototype
- Duolingo-inspired learning interface with an original Axiom palette and launcher mark
- Main learning path, practice arena, achievements and profile tabs
- Grade selector from 1–11, college, university and olympiad roadmap
- Playable introductory mathematics and physics rounds
- Answer feedback with explanations
- XP and completed-lesson progress stored locally with Preferences DataStore
- Language switcher for RU / EN / 中文
- GitHub Actions debug APK build

Only the introductory sample units are currently playable. The complete year-by-year school curriculum, college and university content, adaptive review, optional accounts/cloud sync, social leagues and desktop client remain planned development work.

## Build
Open in Android Studio with Android SDK 35 and JDK 17. The CI workflow uses Gradle 8.11.1 and runs `gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`. A successful workflow uploads `app-debug.apk` as an artifact named `axiom-debug-apk`.

## Architecture
Kotlin + Jetpack Compose. Astra Engine integration is deferred until its Android native build and JNI bridge can be independently validated. The Android app does not depend on unverified engine capabilities.

Package ID: `com.axiom.learn`.
