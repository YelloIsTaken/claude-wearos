# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.anthropic.claudewear.**$$serializer { *; }
-keepclassmembers class com.anthropic.claudewear.** {
    *** Companion;
}
-keepclasseswithmembers class com.anthropic.claudewear.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Security Crypto
-keep class androidx.security.crypto.** { *; }
