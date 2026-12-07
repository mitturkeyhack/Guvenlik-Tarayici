# Güvenlik Tarayıcı - ProGuard / R8 kuralları
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Room
-keep class androidx.room.** { *; }

# Uygulamanın kendi veri sınıfları (Room entity'leri) alan adlarını korusun
-keepclassmembers class com.erkamyazilim.guvenliktarayici.data.** {
    <fields>;
}
