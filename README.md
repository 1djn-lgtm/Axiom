# Axiom

**Axiom** is a gamified mathematics and physics learning platform. Android is the first native client; a Windows desktop game client uses Godot.

## Languages
- Russian
- English
- Simplified Chinese

## Android app (0.7.0)
- Kotlin + Jetpack Compose interface with a dark violet Axiom visual theme.
- Two anime-style human characters, Alex and Rina, shared across the profile, mobile lessons and Windows dashboard.
- Learning path, practice arena, achievements, profile and an education profile for school, lyceum, college, university, tutoring or home study.
- Education profiles: Russia, Romania or international; school class / preparatory grade, college or university course, institution name, study direction, language and country-specific goal (OGE/EGE, Bacalaureat or IB).
- Adaptive lesson selection and per-skill difficulty tracking.
- Mistake review with spaced repetition and local-first guest progress.
- XP, daily goal, streak, language and learning history stored locally.
- Personal profile name and selectable Alex / Rina avatar, synced to the authenticated cloud profile.
- Reward confetti and motion effects that respect the animation preference.
- Firebase email/password accounts, email verification, password reset and account deletion. Guest progress remains local; linking a guest profile preserves its Firebase UID.

## Adaptive learning engine
Android contains a native Kotlin learning engine integrated into the APK. Per skill it stores the last five answers, difficulty level, correct streak, number of misses, repetition interval and next due time. Stable success raises difficulty; recurring errors reduce it. Missed questions return for review after 15 minutes, 6 hours or 1 day; successful recall intervals extend through 1, 3, 7, 14 and 30 days. The practice screen exposes dedicated mistake-review sessions for mathematics and physics.

Both clients keep their learning-engine state locally and sync a shared account summary through Firestore when Firebase is configured. Android stores its skill state in \`skillState\`; Windows stores its separate GDScript state in \`desktopSkillState\` so the two formats do not overwrite each other. XP, completed lesson count, streak, language, display name and avatar are shared. Counter merging uses the higher saved value; it is not a full event-by-event conflict resolver. The Godot runtime is a separate Windows client and is not embedded into the Android APK.

## Structured task bank
The current Android generator creates **840 parameterized tasks per subject**: 60 tasks for each of 14 pathways (grades 1–11, college, university and olympiad), including applied word problems in mathematics and lab-style problems in physics. A separate homework mode generates 15 questions on Android and 10 on Windows for the selected education profile. Each task has:
- grade/pathway, topic and skill tags;
- difficulty level and estimated time;
- explanation in Russian, English and Simplified Chinese;
- misconception tags;
- Russian school / OGE / EGE route tags.

Education profile behavior and supported routes are documented in [docs/EDUCATION_PROFILE.md](docs/EDUCATION_PROFILE.md); Russian route metadata is documented in [docs/RUSSIA_CURRICULUM.md](docs/RUSSIA_CURRICULUM.md). Exam labels are preparation categories, not proof that every generated task is fully aligned to a specific FIPI codifier item. Tasks remain parameterized templates and require subject-expert editorial review and a question-by-question comparison with current specifications before the app is marketed as an official exam simulator.

## Game engine and desktop
The \`engine/\` folder contains a Godot Engine 4.7.2 Windows desktop client using the Forward+ renderer, a wide dashboard, sidebar navigation, animated Alex / Rina portraits, courses, progress, achievements, profile, settings, password reset, email verification and account deletion. The Windows client talks to Firebase Auth and Firestore through the Identity Toolkit / Firestore REST APIs. It keeps its refresh token in memory only, so a user signs in again after restarting the Windows app.

## Accounts
Guest mode works without registration and keeps progress on the device. To activate email accounts and cross-device summary sync, follow [Firebase setup](docs/FIREBASE_SETUP.md), enable Email/Password sign-in in Firebase, create Firestore, publish \`firestore.rules\`, and add the documented client configuration values as GitHub Actions secrets. Firestore rules reject anonymous sessions. Never commit service-account JSON, private keys or passwords.

## Build
Android: Android SDK 36, JDK 17, Android Gradle Plugin 8.13.2 and Gradle 8.14.4. \`targetSdk\` is 36. CI runs:

\`\`\`bash
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
\`\`\`

Godot: open \`engine/project.godot\` in Godot 4.7.2 or later. Forward+ is used for the Windows desktop client; the mobile renderer setting remains separate.

Package ID: \`com.axiom.learn\`.
