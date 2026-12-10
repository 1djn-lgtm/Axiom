# Axiom

**Axiom** is a gamified mathematics and physics learning platform. Android is the first native client; a Windows desktop game client uses Godot.

## Languages
- Russian
- English
- Simplified Chinese

## Android app (0.5.0)
- Kotlin + Jetpack Compose interface with a polished Axiom visual theme.
- Two anime-style human characters, Alex and Rina, shared across the profile, mobile lessons and Windows dashboard.
- Learning path, practice arena, achievements, profile and grade selector.
- Russian school routes: grades 1–4 (НОО), 5–9 (ООО), 10–11 (СОО); OGE/EGE 2027 preparation categories.
- Adaptive lesson selection and per-skill difficulty tracking.
- Mistake review with spaced repetition and local-first guest progress.
- XP, daily goal, streak, language and learning history stored locally.
- Personal profile name and selectable Alex / Rina avatar, with optional cloud name sync.
- Reward confetti and motion effects that respect the animation preference.
- Optional Firebase anonymous guest auth, email/password linking and Firestore progress sync, activated only when Firebase client settings are supplied as build environment variables.

## Adaptive learning engine
Android contains a native Kotlin learning engine integrated into the APK. Per skill it stores the last five answers, difficulty level, correct streak, number of misses, repetition interval and next due time. Stable success raises difficulty; recurring errors reduce it. Missed questions return for review after 15 minutes, 6 hours or 1 day; successful recall intervals extend through 1, 3, 7, 14 and 30 days. The practice screen exposes dedicated mistake-review sessions for mathematics and physics.

The Godot desktop client uses a parallel GDScript engine with the same learning principles. Both clients currently persist learning data locally on the device. A common cross-device progress schema and cloud merge strategy are future work; the Godot runtime itself is not embedded inside the Android APK.

## Structured task bank
The current Android generator creates **700 parameterized tasks per subject**: 50 tasks for each of 14 pathways (grades 1–11, college, university and olympiad). Each task has:
- grade/pathway, topic and skill tags;
- difficulty level and estimated time;
- explanation in Russian, English and Simplified Chinese;
- misconception tags;
- Russian school / OGE / EGE route tags.

The Russian route metadata is documented in [docs/RUSSIA_CURRICULUM.md](docs/RUSSIA_CURRICULUM.md). Exam labels are preparation categories, not proof that every generated task is fully aligned to a specific FIPI codifier item. Tasks remain parameterized templates and require subject-expert editorial review and a question-by-question comparison with current specifications before the app is marketed as an official exam simulator.

## Game engine and desktop
The `engine/` folder contains a Godot Engine 4.4.1 Windows desktop client with a wide dashboard, persistent sidebar navigation, shared Alex / Rina character artwork, interactive mathematics/physics lessons, local progress, adaptive difficulty and review of previous mistakes. CI validates the engine headlessly and the Windows export workflow produces a desktop build.

## Accounts
Guest mode works without registration and keeps progress on the device. To activate email accounts and cloud sync, follow [Firebase setup](docs/FIREBASE_SETUP.md), enable Anonymous and Email/Password sign-in in Firebase, create Firestore, publish `firestore.rules`, and add the four documented Firebase values as GitHub Actions secrets. No service-account key or private credential belongs in this repository.

## Build
Android: Android SDK 35, JDK 17 and Gradle 8.14.4. CI runs:

```bash
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Godot: open `engine/project.godot` in Godot 4.4.1 or later.

Package ID: `com.axiom.learn`.
