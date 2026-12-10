# Firebase setup for Axiom

Axiom can be used without Firebase in local guest mode. Guest progress stays on the current device. To enable account sign-in and cloud profile sync across the Android app and Windows client:

## 1. Create the Firebase project

1. Create a Firebase project.
2. Add an Android app with package ID \`com.axiom.learn\`.
3. In Authentication → Sign-in method, enable **Email/Password**. The app can create anonymous Firebase sessions during onboarding, but anonymous users cannot read or write Firestore profiles.
4. Create a Cloud Firestore database.
5. Publish the rules from \`firestore.rules\` in the Firebase console. These rules restrict each profile to its authenticated owner and require a non-anonymous sign-in provider.
6. In Project settings, copy the Firebase client configuration values.

## 2. Configure Android builds

Add these GitHub Actions repository secrets:

| Secret | Firebase value |
|---|---|
| \`AXIOM_FIREBASE_API_KEY\` | \`apiKey\` |
| \`AXIOM_FIREBASE_APP_ID\` | \`appId\` |
| \`AXIOM_FIREBASE_PROJECT_ID\` | \`projectId\` |
| \`AXIOM_FIREBASE_SENDER_ID\` | \`messagingSenderId\` |

For local Android builds, set the same values as environment variables before running Gradle.

## 3. Configure Windows builds and local runs

For GitHub Actions Windows exports, set these two secrets as well (they can share the same project values):

- \`AXIOM_FIREBASE_API_KEY\`
- \`AXIOM_FIREBASE_PROJECT_ID\`

The desktop export workflow generates \`engine/firebase_config.cfg\` from these secrets. For local Windows development, copy \`engine/firebase_config.example.cfg\` to \`engine/firebase_config.cfg\` and fill in the Firebase Web API key and project ID:

\`\`\`ini
[firebase]
api_key="YOUR_FIREBASE_WEB_API_KEY"
project_id="YOUR_FIREBASE_PROJECT_ID"
\`\`\`

The config file is git-ignored. A Firebase Web API key is client configuration, not a service-account credential. Do not put service-account JSON, private keys or passwords in the app or repository.

## 4. Account and data behaviour

- Creating an account on Android links the guest Firebase UID to email/password, preserving the identity created during onboarding.
- Windows can create an email/password account, sign in, send password-reset and verification emails, sync the profile, sign out, and delete an account.
- Android supports account creation/linking, sign-in, email verification, password reset, sign-out and password-confirmed account deletion.
- Firestore stores the shared summary: XP, completed lessons, streak, language, display name, avatar ID and both clients' separate learning-engine state fields.
- Android writes its engine state to \`skillState\`; Windows writes to \`desktopSkillState\`. The two JSON formats are intentionally not merged into one another.
- Progress counters merge by taking the larger saved value. This is a simple summary merge, not a conflict-free event log.
- Passwords are handled by Firebase Authentication and are never stored in Axiom's Firestore profile.
- Windows keeps the Firebase refresh token in memory only. For security, it does not write that bearer credential to a plain-text settings file; users sign in again after restarting the desktop app.
- If Firebase secrets are absent, accounts and cloud sync are unavailable, but the local guest mode remains usable.

If you change Firestore fields, deploy the updated \`firestore.rules\` from this repository before testing the new clients.
