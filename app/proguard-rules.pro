-dontwarn javax.annotation.**
-keep class com.littlebridge.turn.domain.model.** { *; }

# Google Mobile Ads SDK (ADS_SPEC_PLAN B.24.3)
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.common.GooglePlayServicesUtil { *; }
-dontwarn com.google.android.gms.ads.**

# User Messaging Platform (UMP) consent SDK
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**
