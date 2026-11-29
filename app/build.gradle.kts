import org.gradle.api.GradleException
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

// Release signing is fail-closed. There is deliberately NO task-name based
// fallback: a task name such as "Benchmark" or "BaselineProfile" must never
// cause the release variant to be debug-signed.
//
// Keyless measurement is an explicit opt-in, not a heuristic:
//   ./gradlew :app:generateBaselineProfile -Pturn.measurementSigning=true
// The dedicated `benchmark` build type below is always debug-signed by design
// and is the preferred path for Macrobenchmark / baseline-profile work.
// `validateReleaseSigning` rejects this property for any release artifact task.
val hasReleaseKeystore = rootProject.file("keystore.properties").isFile
val measurementSigning =
    providers.gradleProperty("turn.measurementSigning").orNull?.toBoolean() ?: false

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
            if (keystorePropertiesFile.isFile) {
                val keystoreProperties = Properties()
                FileInputStream(keystorePropertiesFile).use { keystoreProperties.load(it) }
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
            // No `else`: never register an empty/fallback release signing
            // config. Missing keystore is handled by validateReleaseSigning.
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
            // No task-name heuristic. Keyless debug signing is only available
            // through the explicit `turn.measurementSigning` opt-in, and is
            // rejected for assembleRelease/bundleRelease by the task below.
            signingConfig =
                signingConfigs.getByName(
                    if (!hasReleaseKeystore && measurementSigning) "debug" else "release",
                )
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

// Fail-closed gate for release artifacts. AGP can emit an unsigned AAB/APK
// when a release signing config has no keystore, so we validate explicitly
// before either release artifact task is allowed to run.
val validateReleaseSigning =
    tasks.register("validateReleaseSigning") {
        group = "verification"
        description = "Fails unless a complete upload keystore is configured for release artifacts."
        doLast {
            if (!hasReleaseKeystore) {
                throw GradleException(
                    "keystore.properties is missing: release artifacts must be signed with the " +
                        "upload keystore. For keystore-less measurement use the 'benchmark' build " +
                        "type or -Pturn.measurementSigning=true (never for release artifacts).",
                )
            }
            if (measurementSigning) {
                throw GradleException(
                    "-Pturn.measurementSigning=true is not permitted for release artifacts; " +
                        "remove it and supply the real upload keystore.",
                )
            }
            val config = android.signingConfigs.getByName("release")
            if (config.storeFile?.isFile != true ||
                config.storePassword.isNullOrEmpty() ||
                config.keyAlias.isNullOrEmpty() ||
                config.keyPassword.isNullOrEmpty()
            ) {
                throw GradleException(
                    "Release signing config is incomplete: check storeFile/storePassword/" +
                        "keyAlias/keyPassword in keystore.properties.",
                )
            }
        }
    }
tasks
    .matching { it.name == "assembleRelease" || it.name == "bundleRelease" }
    .configureEach { dependsOn(validateReleaseSigning) }

dependencies {
    // Reviewed upgrade batch (FX-93, 2026-11-29). Pins are kept direct (not a
    // version catalog) so the whole change stays reviewable and no Gradle run
    // is needed to migrate accessors. Shared families use one `val` below so
    // the pins cannot drift from each other.
    val composeBomVersion = "2025.08.01"
    val lifecycleVersion = "2.9.2"
    val coroutinesVersion = "1.11.0"
    val androidxTestVersion = "1.6.1"
    val credentialsVersion = "1.6.0"
    val appUpdateVersion = "2.1.0" // latest stable published on Google Maven

    // Baseline Profile producer (audit P1-7).
    baselineProfile(project(":benchmark"))

    // Compose BOM (2025.08.01 → 2026.09.00)
    val composeBom = platform("androidx.compose:compose-bom:$composeBomVersion")
    implementation(composeBom)

    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")

    // AppCompat — required for AppCompatDelegate.setApplicationLocales()
    // which provides backward-compatible per-app language switching on
    // API < 33 (LocaleManager only exists on API 33+).
    implementation("androidx.appcompat:appcompat:1.7.0")

    // Activity & Lifecycle
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleVersion")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.9.2")

    // Serialization (runtime must track the Kotlin 2.4.21 serialization plugin)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Accounts & cloud sync (BACKEND_TRACKER §7): Firebase Auth + Firestore,
    // Credential Manager Google Sign-In. All calls are guarded — the app
    // stays fully offline-first when the backend is unavailable.
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("androidx.credentials:credentials:$credentialsVersion")
    implementation("androidx.credentials:credentials-play-services-auth:$credentialsVersion")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.2.1")
    implementation("androidx.lifecycle:lifecycle-process:$lifecycleVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:$coroutinesVersion")

    // Core
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // WorkManager — daily reminder notifications (task 5.1)
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // Image loading — Google profile photos (avatar on home + profile).
    // Stayed on the 2.x line; Coil 3.x is a breaking migration.
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Ads — Google Mobile Ads SDK (legacy line), Firebase Remote Config, UMP consent.
    // UMP 4.0.0 only adds setConsentSyncId + raises minSdk to 23 (we are 26);
    // the existing consent call sites are source-compatible.
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    implementation("com.google.firebase:firebase-config")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")

    // In-App Updates (PRD: Remote-Controlled App Update System)
    implementation("com.google.android.play:app-update:$appUpdateVersion")
    implementation("com.google.android.play:app-update-ktx:$appUpdateVersion")

    // Google Play Billing (Premium User Flow). Kept on 8.x: 9.x is a major
    // migration that needs caller review outside this build/CI scope.
    implementation("com.android.billingclient:billing-ktx:8.0.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutinesVersion")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.test:core:$androidxTestVersion")
    testImplementation("androidx.test:runner:1.6.2")
    // Firestore 27.x exposes protobuf-lite types through its snapshot model;
    // the browse test builds real snapshots via that model and needs the
    // protobuf runtime on the compile classpath (Firestore pulls it in at
    // runtime only).
    testImplementation("com.google.protobuf:protobuf-javalite:4.36.1")
    // Compose UI testing (task 4.2): Robolectric-backed createComposeRule
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // On-device notification smoke (audit P1-15). Test-only; no runtime deps.
    androidTestImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:$androidxTestVersion")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}

// FX-72: generation no longer mutates source. The AOT profile is a committed
// input, not a generated side effect: AGP packages
// `app/src/main/baseline-prof.txt` into every build when that file exists.
// Generating a real profile requires a physical device (BaselineProfileRule
// rejects SM-X115's pm dump-profiles output), so it is an external action;
// the result must be reviewed and committed before it becomes active.
baselineProfile {
    mergeIntoMain = true
    // The plugin requires at least one of saveInSrc / automaticGenerationDuringBuild.
    // Keep src immutable; generation writes into build outputs only.
    saveInSrc = false
    automaticGenerationDuringBuild = true
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    parallel = true
    baseline = file("detekt-baseline.xml")
}

ktlint {
    // Kotlin 2.4.21 produces K2 metadata; ktlint 1.8.0 is the stable line
    // that declares languageVersion KOTLIN_2_0. The Gradle plugin's own
    // default would otherwise drift independently of the compiler.
    version.set("1.8.0")
    // Code style is pinned to ktlint_official in .editorconfig
    // (ktlint_code_style). The android.set(true) flag is ignored by
    // ktlint >= 0.49 and was removed as misleading.
    outputColorName.set("RED")
}
