-dontwarn javax.annotation.**

# Keep domain models (serialized via kotlinx.serialization)
-keep class com.littlebridge.turn.domain.model.** { *; }

# ============================================================================
# Google Mobile Ads SDK (ADS_SPEC_PLAN B.24.3)
# ============================================================================
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.common.GooglePlayServicesUtil { *; }
-dontwarn com.google.android.gms.ads.**

# User Messaging Platform (UMP) consent SDK
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**

# ============================================================================
# Google Play services — tasks / common (used by Firebase & coroutines-play-services)
# ============================================================================
-keep class com.google.android.gms.tasks.** { *; }
-keep class com.google.android.gms.common.** { *; }
-dontwarn com.google.android.gms.tasks.**

# ============================================================================
# Firebase
# ============================================================================
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.remoteconfig.** { *; }
-keep class com.google.firebase.analytics.** { *; }
-keep class com.google.firebase.crashlytics.** { *; }

# ============================================================================
# Credential Manager (Google Sign-In)
# ============================================================================
-keep class androidx.credentials.** { *; }
-dontwarn androidx.credentials.**
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.android.libraries.identity.googleid.**

# ============================================================================
# Google Play Billing
# ============================================================================
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# ============================================================================
# Google Play In-App Updates
# ============================================================================
-keep class com.google.android.play.core.appupdate.** { *; }
-keep class com.google.android.play.core.install.model.** { *; }
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**

# ============================================================================
# WorkManager — CoroutineWorker subclasses are instantiated via reflection
# ============================================================================
-keep class * extends androidx.work.ListenableWorker { *; }
-keep public class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.CoroutineWorker { *; }

# ============================================================================
# kotlinx.serialization — official rules
# ============================================================================
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod, Exceptions
-dontnote kotlinx.serialization.AnnotationsKt
-dontwarn kotlinx.serialization.internal.ClassValueReferences
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    static ** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class **$$serializer {
    private ** descriptor;
}

# Keep data classes used with serialization
-keep class com.littlebridge.turn.data.** { *; }

# ============================================================================
# Compose — keep lambdas and state
# ============================================================================
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Keep model classes that might be accessed via reflection
-keepattributes Signature
-keepattributes EnclosingMethod

# ============================================================================
# App package — payload persisted/looked up by enum name across process death
# ============================================================================
-keep enum com.littlebridge.turn.app.Challenge { *; }
-keep class com.littlebridge.turn.app.PendingGameSnapshot { *; }
-keep class com.littlebridge.turn.app.PendingGame { *; }
