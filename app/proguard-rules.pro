# R8 / ProGuard rules (FX-93, 2026-11-29).
#
# Modern AndroidX, Google Mobile Ads, Firebase, Credentials, Billing and Play
# libraries ship consumer ProGuard rules inside their AARs; AGP applies those
# automatically. Broad "-keep class <sdk>.** { *; }" rules therefore defeat
# shrinking and were removed in favour of the narrow rules below. Only app
# classes reached reflectively, plus the official kotlinx.serialization
# rules, are kept explicitly.

-dontwarn javax.annotation.**

# ============================================================================
# kotlinx.serialization — official rules (keep generated serializers only)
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

# ============================================================================
# App-owned classes reached by name across process death
# (enum name / snapshot type are persisted by PendingGameStore)
# ============================================================================
-keep enum com.littlebridge.turn.app.Challenge { *; }
-keep class com.littlebridge.turn.app.PendingGameSnapshot { *; }
-keep class com.littlebridge.turn.app.PendingGame { *; }

# ============================================================================
# WorkManager — worker classes are instantiated reflectively
# ============================================================================
-keep public class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# ============================================================================
# Optional/transitive packages that may warn without their host SDK present.
# Suppress warnings only; do not keep third-party classes.
# ============================================================================
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.ump.**
-dontwarn com.google.firebase.**
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**
-dontwarn com.android.billingclient.api.**
-dontwarn com.google.android.play.core.**
