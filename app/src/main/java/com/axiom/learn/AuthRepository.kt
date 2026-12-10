package com.axiom.learn

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

internal fun createAxiomFirebaseAuth(context: Context): FirebaseAuth? {
    if (
        BuildConfig.AXIOM_FIREBASE_API_KEY.isBlank() ||
        BuildConfig.AXIOM_FIREBASE_APP_ID.isBlank() ||
        BuildConfig.AXIOM_FIREBASE_PROJECT_ID.isBlank()
    ) return null

    return try {
        val app = FirebaseApp.getApps(context).firstOrNull { it.name == "axiom" }
            ?: FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApiKey(BuildConfig.AXIOM_FIREBASE_API_KEY)
                    .setApplicationId(BuildConfig.AXIOM_FIREBASE_APP_ID)
                    .setProjectId(BuildConfig.AXIOM_FIREBASE_PROJECT_ID)
                    .setGcmSenderId(BuildConfig.AXIOM_FIREBASE_SENDER_ID)
                    .build(),
                "axiom"
            )
        FirebaseAuth.getInstance(app)
    } catch (_: Exception) {
        null
    }
}

internal fun syncAxiomProfile(
    auth: FirebaseAuth?,
    xp: Int,
    lessonsDone: Int,
    language: String,
    streak: Int,
    skillState: String = "",
    displayName: String = "",
    avatarId: String = "alex",
    educationFields: Map<String, Any> = emptyMap()
): Task<Void>? {
    val user = auth?.currentUser?.takeIf { !it.isAnonymous } ?: return null
    val profile = mutableMapOf<String, Any>(
        "xp" to xp,
        "lessonsDone" to lessonsDone,
        "language" to language,
        "streak" to streak,
        "skillState" to skillState,
        "updatedAt" to FieldValue.serverTimestamp(),
        "avatarId" to if (avatarId == "rina") "rina" else "alex"
    )
    displayName.trim().take(24).takeIf { it.isNotBlank() }?.let {
        profile["displayName"] = it
    }
    educationFields.filterKeys {
        it in setOf("educationCountry", "institutionType", "institutionName", "classLevel", "studyProgram", "studyLanguage", "examGoal")
    }.forEach { (key, value) -> profile[key] = value }
    return FirebaseFirestore.getInstance(auth.app)
        .collection("users")
        .document(user.uid)
        .set(profile, SetOptions.merge())
}

internal fun linkAxiomGuestToEmail(auth: FirebaseAuth, email: String, password: String) =
    auth.currentUser?.takeIf { it.isAnonymous }
        ?.linkWithCredential(EmailAuthProvider.getCredential(email, password))
        ?: auth.createUserWithEmailAndPassword(email, password)
