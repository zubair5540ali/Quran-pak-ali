# R8 / ProGuard hardening rules for Noor-ul-Hadayah release builds.

# Strip verbose/debug/info/warning Android logs from release APKs to prevent leakage.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}

# Hide original source file names in stack traces while keeping crash debugging usable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Moshi generated adapters & Kotlin metadata used by Retrofit API models.
-keep class com.example.data.network.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep class * extends com.squareup.moshi.JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault,Signature

# Preserve Room database & entities cleanly under R8.
-keep class com.example.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Preserve Android broadcast receivers referenced by AndroidManifest.xml.
-keep class com.example.alarm.PrayerAlarmReceiver { *; }
-keep class com.example.alarm.PrayerBootReceiver { *; }

# Keep OkHttp / Retrofit optional platform annotations from emitting warnings.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn retrofit2.Platform$Java8
-dontwarn retrofit2.KotlinExtensions
