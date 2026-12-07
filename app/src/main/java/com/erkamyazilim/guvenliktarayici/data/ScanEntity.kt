package com.erkamyazilim.guvenliktarayici.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.erkamyazilim.guvenliktarayici.analyzer.AdSdkCatalog
import com.erkamyazilim.guvenliktarayici.analyzer.DetectedSdk
import com.erkamyazilim.guvenliktarayici.analyzer.PermissionCatalog
import com.erkamyazilim.guvenliktarayici.analyzer.ScanFindings

/**
 * Geçmişte yapılmış bir taramanın veritabanı kaydı. Alanlar basit (String/Int/Boolean)
 * tutulur ve karmaşık listeler (SDK, izin) "|" ile ayrılmış metin olarak saklanır;
 * bu küçük, tek kullanıcılı bir geçmiş listesi için yeterlidir ve ekstra Room
 * ilişkisel tablo karmaşığını önler.
 */
@Entity(tableName = "scan_results")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val isAab: Boolean,
    val appLabel: String?,
    val packageName: String?,
    val versionName: String?,
    val verdict: String,
    val adSdkCount: Int,
    val dangerousPermissionCount: Int,
    val isDebuggable: Boolean,
    val allowsBackup: Boolean,
    val hasValidSignature: Boolean,
    val fileSha256: String,
    val fileSizeBytes: Long,
    val manifestInfoLimited: Boolean,
    val sdkNamesSerialized: String,
    val permissionsSerialized: String,
    val scannedAtEpochMillis: Long,
)

fun ScanFindings.toEntity(): ScanEntity = ScanEntity(
    fileName = fileName,
    isAab = isAab,
    appLabel = appLabel,
    packageName = packageName,
    versionName = versionName,
    verdict = verdict.name,
    adSdkCount = adSdkCount,
    dangerousPermissionCount = dangerousPermissionCount,
    isDebuggable = isDebuggable,
    allowsBackup = allowsBackup,
    hasValidSignature = hasValidSignature,
    fileSha256 = fileSha256,
    fileSizeBytes = fileSizeBytes,
    manifestInfoLimited = manifestInfoLimited,
    sdkNamesSerialized = detectedSdks.joinToString("|") { it.signature.packagePath },
    permissionsSerialized = permissions.joinToString("|") { it.name },
    scannedAtEpochMillis = System.currentTimeMillis(),
)

/** Veritabanından okunan bir kaydı tekrar ekranlarda kullanılan modele çevirir. */
fun ScanEntity.toFindings(): ScanFindings {
    val sdkByPath = AdSdkCatalog.knownSdks.associateBy { it.packagePath }
    val sdks = sdkNamesSerialized.split("|").filter { it.isNotBlank() }
        .mapNotNull { sdkByPath[it] }
        .map { DetectedSdk(it) }

    val permissions = permissionsSerialized.split("|").filter { it.isNotBlank() }
        .map { PermissionCatalog.describe(it) }

    return ScanFindings(
        fileName = fileName,
        isAab = isAab,
        appLabel = appLabel,
        packageName = packageName,
        versionName = versionName,
        detectedSdks = sdks,
        permissions = permissions,
        isDebuggable = isDebuggable,
        allowsBackup = allowsBackup,
        hasValidSignature = hasValidSignature,
        signatureDigestSha256 = null,
        fileSha256 = fileSha256,
        fileSizeBytes = fileSizeBytes,
        manifestInfoLimited = manifestInfoLimited,
    )
}
