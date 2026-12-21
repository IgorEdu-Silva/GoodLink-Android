# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
#-keepattributes Signature
#-keepattributes *Annotation*
#-keep class com.google.** { *; }
#-keep class com.firebase.** { *; }
#-dontwarn com.google.**

# ---------- GoodLink (roadmap R5 / S3) ----------

# Classes que o Firestore converte por reflexão (toObject / set de POJO): manter nomes,
# construtores vazios e getters/setters.
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod
-keep class com.example.goodlink.infrastructure.firebase.**.dto.** { *; }
-keep class com.example.goodlink.core.domain.model.** { *; }

# S3 / SEC-16: no release, logs de debug/verbose/info são removidos do código.
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# R4/R5: com o R8 em modo completo (AGP 9) os registradores do Firebase perdiam o construtor sem
# argumentos, que o Firebase chama por reflexão; o app de release fechava ao abrir.
-keep class * implements com.google.firebase.components.ComponentRegistrar { public <init>(); }
