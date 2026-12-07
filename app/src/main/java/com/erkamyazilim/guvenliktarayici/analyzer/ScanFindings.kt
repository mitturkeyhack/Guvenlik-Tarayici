package com.erkamyazilim.guvenliktarayici.analyzer

/** Bir SDK'nın tespit edilmiş hâli (kataloğa + nerede bulunduğuna dair ek bilgi). */
data class DetectedSdk(
    val signature: SdkSignature,
)

enum class Verdict { GUVENLI, DIKKAT, TEHLIKELI }

/** Tek bir tarama sonucunun tüm bulguları. */
data class ScanFindings(
    val fileName: String,
    val isAab: Boolean,
    val appLabel: String?,
    val packageName: String?,
    val versionName: String?,
    val detectedSdks: List<DetectedSdk>,
    val permissions: List<PermissionInfo>,
    val isDebuggable: Boolean,
    val allowsBackup: Boolean,
    val hasValidSignature: Boolean,
    val signatureDigestSha256: String?,
    val fileSha256: String,
    val fileSizeBytes: Long,
    /** PackageManager ile ayrıştırma AAB kısıtı yüzünden yapılamadıysa true. */
    val manifestInfoLimited: Boolean,
) {
    val dangerousPermissionCount: Int get() = permissions.count { it.isDangerous }
    val adSdkCount: Int get() = detectedSdks.count { it.signature.category == SdkCategory.REKLAM }

    val verdict: Verdict get() = VerdictCalculator.calculate(this)
}

object VerdictCalculator {
    fun calculate(f: ScanFindings): Verdict {
        val dangerousPerms = f.permissions.filter { it.isDangerous }
        val dangerousNames = dangerousPerms.map { it.name }.toSet()

        // Yüksek riskli kombinasyonlar: aynı anda hem geniş erişim hem gizli çalışma imkânı.
        val hasOverlayAndAccessibility =
            "android.permission.SYSTEM_ALERT_WINDOW" in dangerousNames &&
                "android.permission.BIND_ACCESSIBILITY_SERVICE" in dangerousNames
        val hasSmsAndContacts =
            ("android.permission.SEND_SMS" in dangerousNames || "android.permission.READ_SMS" in dangerousNames) &&
                "android.permission.READ_CONTACTS" in dangerousNames

        val tehlikeliSinyaller = listOfNotNull(
            hasOverlayAndAccessibility,
            hasSmsAndContacts,
            !f.hasValidSignature,
        ).count { it }

        if (tehlikeliSinyaller > 0) return Verdict.TEHLIKELI

        val dikkatSinyaller = listOfNotNull(
            f.isDebuggable,
            f.allowsBackup,
            dangerousPerms.size >= 3,
            f.adSdkCount >= 2,
        ).count { it }

        return if (dikkatSinyaller > 0) Verdict.DIKKAT else Verdict.GUVENLI
    }
}
