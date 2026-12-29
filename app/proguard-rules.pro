# Raqeem (رقيم) Production R8 / ProGuard Optimization Rules
# Strips unused Material extended icons & dead code while preserving all runtime components.

# Keep Application, Receivers, and Android Home Screen Widgets
-keep class com.example.RaqeemApplication { *; }
-keep class com.example.service.AdhanReceiver { *; }
-keep class com.example.service.AdhanBootReceiver { *; }
-keep class com.example.widget.** { *; }

# Keep Moshi DTOs and KSP-generated JsonAdapters
-keep @com.squareup.moshi.JsonClass class com.example.data.remote.** { *; }
-keep class com.example.data.remote.**JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}

# Keep Retrofit service interfaces and method signatures
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Keep Room Database, DAOs, and Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class com.example.data.local.** { *; }
-keep @androidx.room.Dao interface com.example.data.local.** { *; }

# Suppress harmless optional reflection warnings from OkHttp/Conscrypt/BouncyCastle
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn okhttp3.internal.platform.**

# Strip verbose/debug logging calls in release builds for smaller DEX & lower runtime overhead
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
