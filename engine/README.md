# Axiom Game Engine

Axiom's Windows desktop learning client uses **Godot Engine 4.7.2** with the **Forward+ renderer**.

## Desktop experience

- Wide 1600 × 980 dashboard with a left navigation rail, search, profile avatar and progress panel.
- Dark indigo / violet interface with glass-like cards, staggered entrance transitions and softly animated character portraits.
- Shared anime-inspired human characters Alex and Rina, also used in the Android app.
- Mathematics and physics lesson entry points, progress, achievement list, profile, settings, review controls and local persistence.
- Settings include a motion toggle; disabling it suppresses the looping and entrance animations.

## Accounts and cloud data

The Windows client uses Firebase Authentication REST endpoints and Firestore REST APIs through \`scripts/firebase_client.gd\`. It supports email/password registration, sign-in, password reset, verification-email requests, profile sync, sign-out and account deletion.

To configure it locally, copy \`firebase_config.example.cfg\` to \`firebase_config.cfg\` and add a Firebase Web API key and project ID. The config is git-ignored. The export workflow creates that file from GitHub Actions secrets when they are configured.

The Windows client keeps the Firebase refresh token in memory only. A user signs in again after restarting the app. Firestore profile data is shared with Android: XP, completed lessons, streak, language, display name and avatar. Windows and Android keep separate skill-state fields because their learning-engine formats differ.

## Why Godot Forward+

Forward+ is used for the Windows desktop build to provide the modern renderer path for richer 2D effects and future shader / particle work. It is not required by the Android client, which remains a native Kotlin / Jetpack Compose application. The project still uses the dedicated mobile renderer setting for mobile targets.

## Integration status

The Android app remains a native Kotlin / Jetpack Compose client and uses its own compact mobile layout. The Godot project is a separate Windows desktop client; it is not embedded in the Android APK.
