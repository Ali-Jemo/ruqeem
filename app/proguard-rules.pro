# ==============================================================================
# Raqeem (رقيم) Production R8 Full-Mode Optimization Rules (AGP 9.1+)
# - Full-mode shrinking, inlining, class merging, default repackaging,
#   and optimized strict resource shrinking.
# - Surgical entry-point keep rules so R8 aggressively shrinks & inlines
#   internal helpers (including desktop widget renderers & audio services).
# ==============================================================================

# Optimize Kotlin runtime null-check overhead (removes verbose parameter name strings in DEX)
-processkotlinnullchecks remove_message

# Surgical entry-point keeps for Manifest-declared components (allows R8 to inline helpers)
-keep class com.example.RaqeemApplication {
    public <init>();
}
-keep class com.example.MainActivity {
    public <init>();
}
-keep class com.example.service.AdhanReceiver {
    public <init>();
}
-keep class com.example.service.AdhanBootReceiver {
    public <init>();
}
-keep class com.example.service.AdhanPlaybackService {
    public <init>();
}
-keep class com.example.service.RaqeemMediaService {
    public <init>();
}
-keep class * extends android.appwidget.AppWidgetProvider {
    public <init>();
}

# Moshi KSP-generated JsonAdapters & DTOs (Full-Mode safe without broad wildcard retention)
-keepclassmembers,allowobfuscation @com.squareup.moshi.JsonClass class com.example.data.remote.** {
    <init>(...);
}
-keep class com.example.data.remote.**JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}

# Retrofit suspend & generic return type metadata for R8 Full Mode
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Room Database, KSP-generated _Impl, DAOs, and Entities (R8 Full Mode)
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class com.example.data.local.RaqeemDatabase_Impl {
    <init>();
}
-keep,allowobfuscation @androidx.room.Entity class com.example.data.local.** {
    <init>(...);
}
-keep,allowobfuscation @androidx.room.Dao interface com.example.data.local.** { *; }

# Keep Media3 / OkHttp optional platform warnings clean
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn okhttp3.internal.platform.**
-dontwarn javax.annotation.**

# Strip Compose debug source/trace metadata & Android debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
-assumenosideeffects class androidx.compose.runtime.ComposerKt {
    public static void sourceInformation(androidx.compose.runtime.Composer, java.lang.String);
    public static void sourceInformationMarkerStart(androidx.compose.runtime.Composer, int, java.lang.String);
    public static void sourceInformationMarkerEnd(androidx.compose.runtime.Composer);
    public static boolean isTraceInProgress();
    public static void traceEventStart(int, int, int, java.lang.String);
    public static void traceEventEnd();
}

# Preserve clean retracing metadata for Play Console crash symbolication
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
