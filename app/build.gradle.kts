import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("androidx.baselineprofile")
    id("org.jlleitschuh.gradle.ktlint")
    id("io.gitlab.arturbosch.detekt")
}

// Baseline Profile / Macrobenchmark tasks test every app variant, including
// release. When the private upload keystore is unavailable (local dev, CI)
// use the debug key for those invocations only; normal release builds are
// unchanged and still require the real keystore.
val isMeasurementInvocation =
    gradle.startParameter.taskNames.any { name ->
        name.contains("Benchmark", ignoreCase = true) ||
            name.contains("BaselineProfile", ignoreCase = true)
    }
val hasReleaseKeystore = rootProject.file("keystore.properties").exists()

android {
    namespace = "com.littlebridge.turn"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.littlebridge.turn"
        minSdk = 26
        targetSdk = 36

        // Versioning scheme (task 4.10):
        // versionCode: monotonically increasing integer, bumped with each
        //   versionName release (1.0.6 → 7, 1.0.7 → 8). Published codes cannot
        //   be reused, so Play staged rollout can gate on it.
        // versionName: semantic version "major.minor.patch" for display.
        //
        // To release: bump versionCode and versionName together.
        // Play staged rollout: 10% → 50% → 100%, crash-free gate at each stage.
        versionCode = 8
        versionName = "1.0.7"

        // On-device androidTest smoke tests (audit P1-15) need the AndroidX
        // JUnit4 runner; the platform default is the legacy runner.
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
            signingConfig =
                if (isMeasurementInvocation && !hasReleaseKeystore) {
                    signingConfigs.getByName("debug")
                } else {
                    signingConfigs.getByName("release")
                }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3483434340240364~2118600675"
            // Enable Crashlytics in release builds
            ext.set("firebaseCrashlyticsCollectionEnabled", true)
        }
        // Release-like build for Macrobenchmark and baseline-profile generation.
        // Debug-signed so it works without the private upload keystore.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isProfileable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // Baseline Profile producer (audit P1-7).
    baselineProfile(project(":benchmark"))

    // Compose BOM (task 4.9: updated from 2024.12.01 → 2025.08.01)
    val composeBom = platform("androidx.compose:compose-bom:2025.08.01")
    implementation(composeBom)

    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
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

    // Image loading — Google profile photos (avatar on home + profile)
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Ads — Google Mobile Ads SDK, Firebase Remote Config, UMP consent (ADS_SPEC_PLAN Task 1)
    implementation("com.google.android.gms:play-services-ads:23.3.0")
    implementation("com.google.firebase:firebase-config")
    implementation("com.google.android.ump:user-messaging-platform:3.0.0")

    // In-App Updates (PRD: Remote-Controlled App Update System)
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:app-update-ktx:2.1.0")

    // Google Play Billing (Premium User Flow)
    implementation("com.android.billingclient:billing-ktx:8.0.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.test:runner:1.6.2")
    // Compose UI testing (task 4.2): Robolectric-backed createComposeRule
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // On-device notification smoke (audit P1-15). Test-only; no runtime deps.
    androidTestImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}

// Package the generated Baseline Profile in src/main so all build types
// get the AOT hot-path hints (audit P1-7).
baselineProfile {
    mergeIntoMain = true
    saveInSrc = true
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    parallel = true
    baseline = file("detekt-baseline.xml")
}

ktlint {
    // Code style is pinned to ktlint_official in .editorconfig
    // (ktlint_code_style). The android.set(true) flag is ignored by
    // ktlint >= 0.49 and was removed as misleading.
    outputColorName.set("RED")
}
