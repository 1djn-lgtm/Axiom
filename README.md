# Axiom

Axiom is a gamified mathematics and physics learning app. Android is the first target; a Windows desktop client is planned.

## Languages
Russian, English and Simplified Chinese.

## Android build
Open this project in Android Studio with Android SDK 35 and JDK 17. Gradle 8.11.1 is configured in CI. Run `gradle :app:assembleDebug` to build a debug APK.

GitHub Actions builds a debug APK on pushes and pull requests and uploads it as the `axiom-debug-apk` artifact.

## Current prototype
- Three-language interface switcher
- Grade 1 sample addition lesson with answer feedback
- Hearts and XP counters
- Local progress persistence using Preferences DataStore

This is an early prototype, not a complete curriculum or production release. The full mathematics and physics curricula, adaptive review, optional accounts/cloud sync, and desktop support are future milestones.

## Architecture
Kotlin + Jetpack Compose. Astra Engine integration is deferred until its Android native build and JNI bridge can be independently validated. The app does not depend on unverified engine capabilities.
