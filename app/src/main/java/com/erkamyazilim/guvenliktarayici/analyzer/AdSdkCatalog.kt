package com.erkamyazilim.guvenliktarayici.analyzer

/** Bir reklam veya analitik SDK'sının kataloğumuzdaki tanımı. */
data class SdkSignature(
    /** Dex içindeki paket yolu, nokta yerine "/" ile (ör. "com/google/android/gms/ads"). */
    val packagePath: String,
    val displayName: String,
    val category: SdkCategory,
    val dataCollected: String,
    val serverHost: String,
)

enum class SdkCategory { REKLAM, ANALITIK }

/**
 * Bilinen, yaygın reklam ve analitik SDK'larının imza kataloğu.
 * Burada "imza" dex dosyaları içinde aranan paket yolu anlamına gelir; bu,
 * tam bir statik analiz motoru değil, hızlı ve pratik bir tespit yöntemidir.
 */
object AdSdkCatalog {
    val knownSdks: List<SdkSignature> = listOf(
        SdkSignature(
            "com/google/android/gms/ads",
            "Google AdMob",
            SdkCategory.REKLAM,
            "Reklam kimliği ve yaklaşık konum okur.",
            "pagead2.googlesyndication.com",
        ),
        SdkSignature(
            "com/facebook/ads",
            "Meta Audience Network",
            SdkCategory.REKLAM,
            "Cihaz bilgisi ve uygulama kullanım verisi toplar.",
            "graph.facebook.com",
        ),
        SdkSignature(
            "com/unity3d/ads",
            "Unity Ads",
            SdkCategory.REKLAM,
            "Video reklam oynatımı için ağ durumunu okur.",
            "config.unityads.unity3d.com",
        ),
        SdkSignature(
            "com/applovin",
            "AppLovin",
            SdkCategory.REKLAM,
            "Reklam hedeflemesi için kullanım geçmişini okur.",
            "d.applovin.com",
        ),
        SdkSignature(
            "com/mopub",
            "MoPub",
            SdkCategory.REKLAM,
            "Reklam isteği için cihaz tanımlayıcıları gönderir.",
            "ads.mopub.com",
        ),
        SdkSignature(
            "com/ironsource",
            "ironSource",
            SdkCategory.REKLAM,
            "Reklam doluluk oranı için cihaz ve ağ bilgisi toplar.",
            "config.ironsrc.com",
        ),
        SdkSignature(
            "com/chartboost",
            "Chartboost",
            SdkCategory.REKLAM,
            "Oyun içi reklam gösterimi için cihaz verisi toplar.",
            "live.chartboost.com",
        ),
        SdkSignature(
            "com/vungle",
            "Vungle",
            SdkCategory.REKLAM,
            "Video reklam için cihaz ve kullanım verisi toplar.",
            "ads.api.vungle.com",
        ),
        SdkSignature(
            "com/adcolony",
            "AdColony",
            SdkCategory.REKLAM,
            "Reklam hedeflemesi için cihaz bilgisi toplar.",
            "ads30.adcolony.com",
        ),
        SdkSignature(
            "com/startapp",
            "StartApp",
            SdkCategory.REKLAM,
            "Geniş izin kullanan reklam ve veri toplama SDK'sı.",
            "api.startapp.com",
        ),
        SdkSignature(
            "com/inmobi",
            "InMobi",
            SdkCategory.REKLAM,
            "Reklam hedeflemesi için cihaz ve konum verisi toplar.",
            "api.w.inmobi.com",
        ),
        SdkSignature(
            "com/google/firebase/analytics",
            "Firebase Analytics",
            SdkCategory.ANALITIK,
            "Uygulama içi kullanım olaylarını kaydeder (reklam değildir).",
            "firebase-settings.crashlytics.com",
        ),
        SdkSignature(
            "com/google/firebase/crashlytics",
            "Firebase Crashlytics",
            SdkCategory.ANALITIK,
            "Çökme (crash) raporlarını toplar (reklam değildir).",
            "firebase-settings.crashlytics.com",
        ),
    )
}
