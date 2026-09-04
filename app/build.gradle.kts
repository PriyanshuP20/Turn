import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("org.jlleitschuh.gradle.ktlint")
    id("io.gitlab.arturbosch.detekt")
}

android {
    namespace = "com.littlebridge.turn"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.littlebridge.turn"
        minSdk = 26
        targetSdk = 36

        // Versioning scheme (task 4.10):
        // versionCode: monotonic integer = major * 10000 + minor * 100 + patch
        //   - Each release bumps this so Play staged rollout can gate on it.
        //   - Allows up to 100 patch releases per minor, 100 minor per major.
        // versionName: semantic version "major.minor.patch" for display.
        //
        // To release: bump versionCode and versionName together.
        // Play staged rollout: 10% → 50% → 100%, crash-free gate at each stage.
        versionCode = 5
        versionName = "1.0.4"
    }

    androidResources {
        // Pin the locales the app ships so resource shrinking keeps the
        // values-es / values-de string tables required by LocaleManager.
        localeFilters += setOf("en", "es", "de")
    }

    signingConfigs {
        create("release") {
            val keystorePropertiesFile = rootProject.file("keystore.properties")
            if (keystorePropertiesFile.exists()) {
                val keystoreProperties = Properties()
                keystoreProperties.load(FileInputStream(keystorePropertiesFile))
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            // Disable Crashlytics in debug builds
            configure<com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension> {
                mappingFileUploadEnabled = false
            }
            ext.set("firebaseCrashlyticsCollectionEnabled", false)
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3483434340240364~2118600675"
            // Enable Crashlytics in release builds
            ext.set("firebaseCrashlyticsCollectionEnabled", true)
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
            // Robolectric/Compose UI tests only run on debug builds.
            // Release unit tests are limited to pure JVM tests.
            all { it.testLogging { events("passed", "skipped", "failed") } }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Compose BOM (task 4.9: updated from 2024.12.01 → 2025.08.01)
    val composeBom = platform("androidx.compose:compose-bom:2025.08.01")
    implementation(composeBom)

    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // AppCompat — required for AppCompatDelegate.setApplicationLocales()
    // which provides backward-compatible per-app language switching on
    // API < 33 (LocaleManager only exists on API 33+).
    implementation("androidx.appcompat:appcompat:1.7.0")

    // Activity & Lifecycle (task 4.9: updated)
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.2")

    // Navigation (task 4.9: updated)
    implementation("androidx.navigation:navigation-compose:2.9.2")

    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Accounts & cloud sync (BACKEND_TRACKER §7): Firebase Auth + Firestore,
    // Credential Manager Google Sign-In. All calls are guarded — the app
    // stays fully offline-first when the backend is unavailable.
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("androidx.lifecycle:lifecycle-process:2.9.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    // Core (task 4.9: updated)
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // WorkManager — daily reminder notifications (task 5.1)
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // Ads — Google Mobile Ads SDK, Firebase Remote Config, UMP consent (ADS_SPEC_PLAN Task 1)
    implementation("com.google.android.gms:play-services-ads:23.3.0")
    implementation("com.google.firebase:firebase-config")
    implementation("com.google.android.ump:user-messaging-platform:3.0.0")

    // In-App Updates (PRD: Remote-Controlled App Update System)
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:app-update-ktx:2.1.0")

    // Google Play Billing (Premium User Flow)
    implementation("com.android.billingclient:billing-ktx:8.0.0")

    // HTTP client for Render backend (community levels, leaderboard, dynamic content)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Image loading for backend-served assets (world banners, backgrounds, character sprites)
    implementation("io.coil-kt:coil-compose:2.7.0")

    // SVG decoding for Coil (static world scene SVGs)
    implementation("io.coil-kt:coil-svg:2.7.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("androidx.datastore:datastore-preferences:1.1.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.test:runner:1.6.2")
    // Compose UI testing (task 4.2): Robolectric-backed createComposeRule
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    parallel = true
    baseline = file("detekt-baseline.xml")
}

ktlint {
    android.set(true)
    outputColorName.set("RED")
}
