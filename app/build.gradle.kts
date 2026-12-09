plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val firebaseApiKey = System.getenv("AXIOM_FIREBASE_API_KEY") ?: ""
val firebaseAppId = System.getenv("AXIOM_FIREBASE_APP_ID") ?: ""
val firebaseProjectId = System.getenv("AXIOM_FIREBASE_PROJECT_ID") ?: ""
val firebaseSenderId = System.getenv("AXIOM_FIREBASE_SENDER_ID") ?: ""


android {
    namespace = "com.axiom.learn"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.axiom.learn"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0"
        buildConfigField("String", "AXIOM_FIREBASE_API_KEY", "\"$firebaseApiKey\"")
        buildConfigField("String", "AXIOM_FIREBASE_APP_ID", "\"$firebaseAppId\"")
        buildConfigField("String", "AXIOM_FIREBASE_PROJECT_ID", "\"$firebaseProjectId\"")
        buildConfigField("String", "AXIOM_FIREBASE_SENDER_ID", "\"$firebaseSenderId\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.1.3")
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
