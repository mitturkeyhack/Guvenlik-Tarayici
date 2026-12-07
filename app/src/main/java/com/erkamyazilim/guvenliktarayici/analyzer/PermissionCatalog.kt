package com.erkamyazilim.guvenliktarayici.analyzer

/** Bir Android izninin kullanıcıya gösterilecek açıklaması ve risk durumu. */
data class PermissionInfo(
    val name: String,
    val displayName: String,
    val isDangerous: Boolean,
    val reason: String,
)

/**
 * Yaygın "tehlikeli" veya hassas izinlerin kataloğu. Burada olmayan izinler
 * normal (düşük riskli) kabul edilir ve "isDangerous=false" ile listelenir.
 */
object PermissionCatalog {
    private val riskyPermissions: Map<String, Pair<String, String>> = mapOf(
        "android.permission.READ_CONTACTS" to ("Kişilere erişim" to "Rehberdeki tüm kişileri okuyabilir."),
        "android.permission.WRITE_CONTACTS" to ("Kişileri değiştirme" to "Rehberdeki kişileri değiştirebilir veya silebilir."),
        "android.permission.READ_SMS" to ("SMS okuma" to "Gelen kutusundaki tüm SMS mesajlarını okuyabilir."),
        "android.permission.SEND_SMS" to ("SMS gönderme" to "Kullanıcı adına ücretli SMS gönderebilir."),
        "android.permission.RECEIVE_SMS" to ("SMS alma" to "Gelen SMS mesajlarını arka planda yakalayabilir."),
        "android.permission.READ_CALL_LOG" to ("Arama geçmişi" to "Kimi aradığınızı ve ne zaman aradığınızı görebilir."),
        "android.permission.WRITE_CALL_LOG" to ("Arama geçmişini değiştirme" to "Arama kayıtlarını değiştirebilir."),
        "android.permission.PROCESS_OUTGOING_CALLS" to ("Giden aramaları izleme" to "Aradığınız numaraları görebilir."),
        "android.permission.ACCESS_FINE_LOCATION" to ("Hassas konum" to "Tam GPS konumunuzu sürekli okuyabilir."),
        "android.permission.ACCESS_BACKGROUND_LOCATION" to ("Arka planda konum" to "Uygulama kapalıyken bile konumunuzu takip edebilir."),
        "android.permission.CAMERA" to ("Kamera" to "Kamerayı açıp fotoğraf/video alabilir."),
        "android.permission.RECORD_AUDIO" to ("Mikrofon" to "Ses kaydı yapabilir."),
        "android.permission.SYSTEM_ALERT_WINDOW" to ("Diğer uygulamaların üzerinde görünme" to "Ekranın üzerine sahte pencere veya buton koyabilir."),
        "android.permission.BIND_ACCESSIBILITY_SERVICE" to ("Erişilebilirlik servisi" to "Ekranda gösterilen her şeyi okuyabilir ve sizin adınıza dokunabilir."),
        "android.permission.REQUEST_INSTALL_PACKAGES" to ("Başka uygulama kurma" to "Cihaza başka APK kurulmasını başlatabilir."),
        "android.permission.MANAGE_EXTERNAL_STORAGE" to ("Tüm depolamayı yönetme" to "Cihazdaki tüm dosyalara sınırsız erişebilir."),
        "android.permission.QUERY_ALL_PACKAGES" to ("Yüklü uygulamaları görme" to "Cihazda kurulu tüm uygulamaların listesini görebilir."),
        "android.permission.READ_PHONE_STATE" to ("Telefon durumu" to "Cihaz kimliği ve telefon durumu bilgilerini okuyabilir."),
        "android.permission.GET_ACCOUNTS" to ("Hesapları görme" to "Cihazdaki Google/e-posta hesaplarının listesini görebilir."),
    )

    fun describe(permissionName: String): PermissionInfo {
        val risky = riskyPermissions[permissionName]
        return if (risky != null) {
            PermissionInfo(permissionName, risky.first, true, risky.second)
        } else {
            val shortName = permissionName.substringAfterLast('.')
                .replace('_', ' ')
                .lowercase()
                .replaceFirstChar { it.uppercase() }
            PermissionInfo(permissionName, shortName, false, "Yaygın, düşük riskli izin.")
        }
    }
}
