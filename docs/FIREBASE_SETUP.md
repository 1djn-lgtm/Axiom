# Firebase setup for Axiom

Axiom remains usable offline as a local guest when Firebase is not configured. To enable anonymous Firebase sessions, email/password account linking and cloud progress sync:

1. Create a Firebase project.
2. Add an Android app with package ID `com.axiom.learn`.
3. In Authentication → Sign-in method, enable **Anonymous** and **Email/Password** providers.
4. Create a Cloud Firestore database.
5. Publish the rules from `firestore.rules` in this repository.
6. Copy the Firebase client configuration values into GitHub repository Actions secrets:

| Secret | Firebase value |
|---|---|
| `AXIOM_FIREBASE_API_KEY` | apiKey |
| `AXIOM_FIREBASE_APP_ID` | appId |
| `AXIOM_FIREBASE_PROJECT_ID` | projectId |
| `AXIOM_FIREBASE_SENDER_ID` | messagingSenderId |

For local builds, provide the same values as environment variables before running Gradle. Do not commit credentials, service-account JSON, private keys or passwords.

The app starts with a local guest profile. When Firebase is configured, it also creates an anonymous Firebase user. Choosing **Create** in the account dialog links that same anonymous UID to email/password, preserving the user's cloud identity. **Sign in** on another device loads the saved XP, lesson count and language from Firestore.

Cloud sync currently stores only learning progress and language preferences. It does not store passwords in Axiom or upload lesson answers, personal profile details or analytics.
