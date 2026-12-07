package com.erkamyazilim.guvenliktarayici.analyzer

import org.junit.Assert.assertEquals
import org.junit.Test

class VerdictCalculatorTest {

    private fun baseFindings(
        permissions: List<PermissionInfo> = emptyList(),
        detectedSdks: List<DetectedSdk> = emptyList(),
        isDebuggable: Boolean = false,
        allowsBackup: Boolean = false,
        hasValidSignature: Boolean = true,
    ) = ScanFindings(
        fileName = "test.apk",
        isAab = false,
        appLabel = "Test",
        packageName = "com.test.app",
        versionName = "1.0",
        detectedSdks = detectedSdks,
        permissions = permissions,
        isDebuggable = isDebuggable,
        allowsBackup = allowsBackup,
        hasValidSignature = hasValidSignature,
        signatureDigestSha256 = "deadbeef",
        fileSha256 = "cafebabe",
        fileSizeBytes = 1024L,
        manifestInfoLimited = false,
    )

    @Test
    fun `no risk signals is guvenli`() {
        val findings = baseFindings()
        assertEquals(Verdict.GUVENLI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `debuggable flag alone is dikkat`() {
        val findings = baseFindings(isDebuggable = true)
        assertEquals(Verdict.DIKKAT, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `two or more ad sdks is dikkat`() {
        val sdks = listOf(
            DetectedSdk(AdSdkCatalog.knownSdks.first { it.category == SdkCategory.REKLAM }),
            DetectedSdk(AdSdkCatalog.knownSdks.filter { it.category == SdkCategory.REKLAM }[1]),
        )
        val findings = baseFindings(detectedSdks = sdks)
        assertEquals(Verdict.DIKKAT, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `invalid signature is tehlikeli`() {
        val findings = baseFindings(hasValidSignature = false)
        assertEquals(Verdict.TEHLIKELI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `overlay plus accessibility permission combo is tehlikeli`() {
        val permissions = listOf(
            PermissionCatalog.describe("android.permission.SYSTEM_ALERT_WINDOW"),
            PermissionCatalog.describe("android.permission.BIND_ACCESSIBILITY_SERVICE"),
        )
        val findings = baseFindings(permissions = permissions)
        assertEquals(Verdict.TEHLIKELI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `sms plus contacts permission combo is tehlikeli`() {
        val permissions = listOf(
            PermissionCatalog.describe("android.permission.READ_SMS"),
            PermissionCatalog.describe("android.permission.READ_CONTACTS"),
        )
        val findings = baseFindings(permissions = permissions)
        assertEquals(Verdict.TEHLIKELI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `three dangerous permissions without special combo is dikkat`() {
        val permissions = listOf(
            PermissionCatalog.describe("android.permission.CAMERA"),
            PermissionCatalog.describe("android.permission.RECORD_AUDIO"),
            PermissionCatalog.describe("android.permission.ACCESS_FINE_LOCATION"),
        )
        val findings = baseFindings(permissions = permissions)
        assertEquals(Verdict.DIKKAT, VerdictCalculator.calculate(findings))
    }
}
