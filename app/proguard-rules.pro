# ProGuard rules for HistologyApp

# ===== KOTLIN METADATA =====
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# ===== GSON (JSON serialization) =====
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep data classes used in JSON
-keep class com.vet.histology.data.model.** { *; }
-keep class com.vet.histology.quest.model.** { *; }
-keep class com.vet.histology.manager.CraftRecipe { *; }
-keep class com.vet.histology.manager.CombineResult { *; }
-keep class com.vet.histology.manager.EvolutionProgress { *; }
-keep class com.vet.histology.utils.FilwordTerm { *; }
-keep class com.vet.histology.utils.FilwordPlacement { *; }
-keep class com.vet.histology.utils.FilwordPuzzle { *; }

# ===== COMPOSE =====
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# ===== NAVIGATION =====
-keep class com.vet.histology.ui.navigation.Screen** { *; }
-keepclassmembers class com.vet.histology.ui.navigation.Screen** { *; }

# ===== COROUTINES =====
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# ===== DATASTORE =====
-keep class androidx.datastore.** { *; }

# ===== COIL (если используется) =====
-dontwarn coil.**

# ===== ANDROIDX =====
-keep class androidx.** { *; }
-dontwarn androidx.**

# ===== MATERIAL3 =====
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# ===== ENUMS =====
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ===== SERIALIZABLE =====
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ===== PARCELABLE =====
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# ===== R CLASS =====
-keepclassmembers class **.R$* {
    public static <fields>;
}

# ===== NATIVE LIBRARIES =====
-keepclasseswithmembernames class * {
    native <methods>;
}

# ===== VIEW CLASSES =====
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# ===== WEBVIEW =====
-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
    public boolean *(android.webkit.WebView, java.lang.String);
}

# ===== OPTIMIZATION FLAGS =====
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification

# ===== DEBUG INFO =====
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ===== LOGGING (удалить в release) =====
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# ===== ITEXTPDF + BOUNCYCASTLE (опциональные зависимости) =====
-dontwarn com.itextpdf.bouncycastle.**
-dontwarn com.itextpdf.bouncycastlefips.**
-dontwarn org.bouncycastle.**
-dontwarn org.spongycastle.**
-keep class com.itextpdf.** { *; }

# ===== XML FACTORIES (javax.xml.stream) =====
-dontwarn javax.xml.stream.**
-dontwarn org.codehaus.stax2.**

# ===== SHARPEN (legacy mapping) =====
-dontwarn sharpen.**

# ===== R8 MISSING CLASSES SUPPRESSION =====
-ignorewarnings
