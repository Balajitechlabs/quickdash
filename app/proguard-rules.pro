# QuickDash ProGuard / R8 Release Optimization Rules

# Keep line numbers for readable CrashLogStore stack traces
-keepattributes SourceFile,LineNumberTable,*Annotation*
-renamesourcefileattribute SourceFile

# Keep data models & kotlinx.serialization serializers
-keepclassmembers class com.balajitechlabs.quickdash.data.** { *; }
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.balajitechlabs.quickdash.**$$serializer { *; }
-keepclassmembers class com.balajitechlabs.quickdash.** { *** Companion; }
-keepclasseswithmembers class com.balajitechlabs.quickdash.** { kotlinx.serialization.KSerializer serializer(...); }

# Keep Android entrypoints invoked via reflection / JobScheduler
-keep class com.balajitechlabs.quickdash.services.UpdateCheckJobService { *; }

# Strip verbose/debug logs in release while keeping Log.w / Log.e / Log.getStackTraceString
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Suppress benign third-party warnings
-dontwarn com.google.zxing.**
-dontwarn androidx.camera.**
-dontwarn org.slf4j.**
