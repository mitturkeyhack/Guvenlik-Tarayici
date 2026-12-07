# Güvenlik Tarayıcı

Kendi Android uygulamalarınızın `.apk` / `.aab` dosyalarını cihazda analiz eden,
reklam SDK'larını ve riskli izinleri listeleyen, sağlamlaştırma önerileri sunan
bir Android uygulaması.

## Neler yapar

- Seçilen dosyayı **yalnızca cihaz üzerinde** analiz eder; hiçbir şey internete gönderilmez.
- İstenen izinleri okur ve riskli olanları ("Kişilere erişim", "SMS okuma", "Erişilebilirlik
  servisi" gibi) açık Türkçe açıklamalarla işaretler.
- Dex dosyaları içinde bilinen reklam/analitik SDK'larının (AdMob, Meta Audience Network,
  Unity Ads, AppLovin, ironSource, Firebase Analytics vb.) izlerini arar.
- Uygulamanın `debuggable` / `allowBackup` bayraklarına ve imza durumuna bakar.
- Bulgulara göre **Güvenli / Dikkat / Tehlikeli** şeklinde bir özet verir ve
  somut sağlamlaştırma önerileri (kod gizleme, imza doğrulama, Play Integrity API) sunar.

Bu bir antivirüs motoru **değildir**: zararlı yazılım imza veritabanı kullanmaz.
Gözlemlenebilir, somut sinyallere (izin kombinasyonları, eksik imza, açık debug bayrağı)
dayanır ve bunu olduğu gibi gösterir.

## Derleme

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Testler

```bash
./gradlew testDebugUnitTest          # saf Kotlin mantığı (karar algoritması, izin kataloğu)
./gradlew connectedDebugAndroidTest  # emülatör/cihazda ana ekranın açıldığını doğrular
```

## CI/CD

`.github/workflows/android-release.yml`, her `main` push'unda sırasıyla:

1. Birim testlerini çalıştırır,
2. Debug APK'yı derler,
3. **Bir Android emülatöründe uygulamayı gerçekten açıp** ana ekranın göründüğünü doğrular,
4. Yalnızca bunların hepsi geçerse APK'yı **GitHub Releases**'e yükler.

Releases sekmesinden doğrudan indirilebilir bir `.apk` linki elde edilir.
