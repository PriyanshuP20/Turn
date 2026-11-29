import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.test")
    id("org.jetbrains.kotlin.android")
    id("androidx.baselineprofile")
}

android {
    namespace = "com.littlebridge.turn.benchmark"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        targetSdk = 36
        // benchmark-junit4 (AndroidBenchmarkRunner) is NOT on the resolved
        // runtime classpath of benchmark-macro-junit4 1.3.4; its POM/.module
        // only constrain its version. The standard runner is brought in
        // transitively and works with MacrobenchmarkRule.
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":app"
    experimentalProperties["android.experimental.self-instrumenting"] = true

    buildTypes {
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // benchmark-macro-junit4 only *constrains* benchmark-junit4 to 1.3.4 in
    // its Gradle metadata; it does not put benchmark-junit4 (or its
    // AndroidBenchmarkRunner) on this module's runtime classpath. The runner
    // configured above is AndroidJUnitRunner from the transitively available
    // androidx.test:runner, which works with MacrobenchmarkRule.
    // Kept in lockstep with the `androidx.baselineprofile` plugin (1.3.4).
    implementation("androidx.benchmark:benchmark-macro-junit4:1.3.4")
    // Match the app module's instrumentation versions so the benchmark APK
    // and target APK resolve one runner/test stack (FX-93 batch).
    implementation("androidx.test.ext:junit:1.3.0")
    implementation("androidx.test.espresso:espresso-core:3.7.0")
    implementation("androidx.test.uiautomator:uiautomator:2.4.1")
}
