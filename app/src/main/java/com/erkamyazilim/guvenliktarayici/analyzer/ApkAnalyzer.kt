package com.erkamyazilim.guvenliktarayici.analyzer

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/**
 * Seçilen bir APK veya AAB dosyasını analiz eder:
 *  - PackageManager üzerinden uygulama adı, paket adı, izinler, imza ve
 *    bayrakları (debuggable, allowBackup) okur. (AAB dosyalarında bu
 *    kurulabilir bir paket olmadığı için sınırlıdır.)
 *  - Zip içindeki .dex dosyalarını tarayarak bilinen reklam/analitik
 *    SDK'larının paket yollarını arar.
 *  - Dosyanın SHA-256 özetini hesaplar.
 *
 * Bu bir antivirüs motoru değildir: gerçek zararlı yazılım imza veritabanı
 * kullanmaz. Riskli izin kombinasyonları ve sağlamlaştırma eksiklikleri gibi
 * *gözlemlenebilir* sinyallere dayanır.
 */
class ApkAnalyzer(private val context: Context) {

    sealed class Progress {
        data object ZararliYazilimTaramasi : Progress()
        data object IzinKontrolu : Progress()
        data object ReklamSdkAnalizi : Progress()
        data object ImzaKontrolu : Progress()
    }

    suspend fun analyze(
        uri: Uri,
        displayName: String,
        onProgress: suspend (Progress) -> Unit = {},
    ): ScanFindings = withContext(Dispatchers.IO) {
        val isAab = displayName.endsWith(".aab", ignoreCase = true)
        val workFile = copyToCache(uri, isAab)

        try {
            onProgress(Progress.ZararliYazilimTaramasi)
            val fileSha256 = sha256Of(workFile)

            onProgress(Progress.IzinKontrolu)
            val pmInfo = if (!isAab) readPackageInfo(workFile) else null

            onProgress(Progress.ReklamSdkAnalizi)
            val detectedSdks = scanForSdks(workFile)

            onProgress(Progress.ImzaKontrolu)
            val hasValidSignature = pmInfo?.hasValidSignature ?: hasEmbeddedSignatureFiles(workFile)

            ScanFindings(
                fileName = displayName,
                isAab = isAab,
                appLabel = pmInfo?.label,
                packageName = pmInfo?.packageName,
                versionName = pmInfo?.versionName,
                detectedSdks = detectedSdks,
                permissions = pmInfo?.permissions ?: emptyList(),
                isDebuggable = pmInfo?.isDebuggable ?: false,
                allowsBackup = pmInfo?.allowsBackup ?: false,
                hasValidSignature = hasValidSignature,
                signatureDigestSha256 = pmInfo?.signatureDigestSha256,
                fileSha256 = fileSha256,
                fileSizeBytes = workFile.length(),
                manifestInfoLimited = isAab,
            )
        } finally {
            workFile.delete()
        }
    }

    private fun copyToCache(uri: Uri, isAab: Boolean): File {
        val extension = if (isAab) "aab" else "apk"
        val outFile = File.createTempFile("scan_", ".$extension", context.cacheDir)
        context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Dosya açılamadı")
        return outFile
    }

    private fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private data class PmInfo(
        val label: String?,
        val packageName: String?,
        val versionName: String?,
        val permissions: List<PermissionInfo>,
        val isDebuggable: Boolean,
        val allowsBackup: Boolean,
        val hasValidSignature: Boolean,
        val signatureDigestSha256: String?,
    )

    @Suppress("DEPRECATION")
    private fun readPackageInfo(apkFile: File): PmInfo? {
        val pm = context.packageManager
        val flags = PackageManager.GET_PERMISSIONS or PackageManager.GET_SIGNATURES

        val packageInfo = try {
            pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        } catch (e: Exception) {
            null
        } ?: return null

        packageInfo.applicationInfo?.sourceDir = apkFile.absolutePath
        packageInfo.applicationInfo?.publicSourceDir = apkFile.absolutePath

        val label = try {
            packageInfo.applicationInfo?.let { pm.getApplicationLabel(it).toString() }
        } catch (e: Exception) {
            null
        }

        val requestedPermissions = packageInfo.requestedPermissions?.toList() ?: emptyList()
        val permissionInfos = requestedPermissions.map { PermissionCatalog.describe(it) }

        val appInfo: ApplicationInfo? = packageInfo.applicationInfo
        val isDebuggable = appInfo?.let { it.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 } ?: false
        val allowsBackup = appInfo?.let { it.flags and ApplicationInfo.FLAG_ALLOW_BACKUP != 0 } ?: false

        val signatureDigest = try {
            val signatures = packageInfo.signatures
            if (signatures.isNullOrEmpty()) {
                null
            } else {
                val md = MessageDigest.getInstance("SHA-256")
                md.update(signatures[0].toByteArray())
                md.digest().joinToString("") { "%02x".format(it) }
            }
        } catch (e: Exception) {
            null
        }

        return PmInfo(
            label = label,
            packageName = packageInfo.packageName,
            versionName = packageInfo.versionName,
            permissions = permissionInfos,
            isDebuggable = isDebuggable,
            allowsBackup = allowsBackup,
            hasValidSignature = signatureDigest != null,
            signatureDigestSha256 = signatureDigest,
        )
    }

    /** AAB gibi PackageManager ile açılamayan dosyalarda, en azından imza dosyalarının varlığına bakar. */
    private fun hasEmbeddedSignatureFiles(file: File): Boolean {
        return try {
            ZipFile(file).use { zip ->
                zip.entries().asSequence().any { entry ->
                    val name = entry.name
                    name.startsWith("META-INF/") &&
                        (name.endsWith(".RSA") || name.endsWith(".DSA") || name.endsWith(".EC"))
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun scanForSdks(file: File): List<DetectedSdk> {
        val markers = AdSdkCatalog.knownSdks.associateWith { it.packagePath.toByteArray(Charsets.US_ASCII) }
        val found = mutableSetOf<SdkSignature>()

        try {
            ZipFile(file).use { zip ->
                val dexEntries = zip.entries().asSequence().filter { it.name.endsWith(".dex") }
                for (entry in dexEntries) {
                    if (markers.keys.all { it in found }) break
                    val bytes = zip.getInputStream(entry).use { it.readBytes() }
                    for ((signature, markerBytes) in markers) {
                        if (signature in found) continue
                        if (containsSubarray(bytes, markerBytes)) {
                            found += signature
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Bozuk veya okunamayan zip: sessizce boş sonuç döndür.
        }

        return found.sortedBy { it.displayName }.map { DetectedSdk(it) }
    }

    private fun containsSubarray(haystack: ByteArray, needle: ByteArray): Boolean {
        if (needle.isEmpty() || haystack.size < needle.size) return false
        val first = needle[0]
        val lastIndex = haystack.size - needle.size
        outer@ for (i in 0..lastIndex) {
            if (haystack[i] != first) continue
            for (j in 1 until needle.size) {
                if (haystack[i + j] != needle[j]) continue@outer
            }
            return true
        }
        return false
    }
}
