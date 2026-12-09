# Axiom

**Axiom** is a gamified mathematics and physics learning platform. Android is the first native target; a Windows desktop game client is being built with Godot.

## Languages
- Russian
- English
- Simplified Chinese

## Android app (0.3.0)
- Kotlin + Jetpack Compose interface with original Axiom palette.
- Animated original companions: Finn the fox and Nova the owl.
- Learning path, practice arena, achievements and profile.
- Grade selector: 1–11, college, university and olympiad.
- Ten-question sessions drawn from the structured task bank.
- XP, daily goal, streak, language and guest identity stored locally.
- Optional Firebase anonymous guest auth, email/password linking and Firestore progress sync. It is activated only when the Firebase client settings are supplied as build environment variables.

## Structured task bank
The current generator creates **700 parameterized tasks per subject**: 50 tasks for each of 14 pathways (grades 1–11, college, university and olympiad). Every task has:
- grade/pathway, topic and skill tags;
- difficulty level and estimated time;
- explanation in Russian, English and Simplified Chinese;
- misconception tags;
- a candidate exam pathway label.

Exam labels are preparation categories, not a claim of official alignment. National standards and exam syllabi differ; exact mapping requires choosing a country and exam board and reviewing the question bank against their current specifications. Generated tasks still need expert editorial review before high-stakes exam use.

## Game engine and desktop
The `engine/` folder contains a Godot Engine 4.4.1 2D game-client foundation with an animated original fox companion. Its headless validation workflow passes, and a Windows desktop export pipeline produces a Windows build.

**Integration status:** the Godot client is currently a separate game foundation; it is not yet embedded in the Kotlin Android APK. The current Android app uses native Compose animations. A shared runtime and Godot Android integration remain follow-up engineering work.

## Accounts
Guest mode works without registration and keeps progress on the device. To activate email accounts and cloud sync, follow [Firebase setup](docs/FIREBASE_SETUP.md), enable Anonymous and Email/Password sign-in in Firebase, create Firestore, publish `firestore.rules`, and add the four documented Firebase values as GitHub Actions secrets. No service-account key or private credential belongs in this repository.

## Build
Android: Android SDK 35, JDK 17 and Gradle 8.14.4. CI runs:

```bash
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Godot: open `engine/project.godot` in Godot 4.4.1 or later.

Package ID: `com.axiom.learn`.
