plugins {
    id("com.android.application") version "8.13.2" apply false
    id("androidx.baselineprofile") version "1.3.4" apply false
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
    id("com.google.firebase.crashlytics") version "3.0.2" apply false
    // Lint tooling is pinned to releases that understand Kotlin 2.x metadata.
    // detekt 2.x is still pre-release as of 2026-11-29, so 1.23.8 (built against
    // Kotlin 2.0.21) is the newest stable line that can analyse Kotlin 2.4.21.
    // ktlint-gradle 14.2.0 drives ktlint 1.8.0, which emits KOTLIN_2_0 metadata.
    id("org.jlleitschuh.gradle.ktlint") version "14.2.0" apply false
    id("io.gitlab.arturbosch.detekt") version "1.23.8" apply false
}
