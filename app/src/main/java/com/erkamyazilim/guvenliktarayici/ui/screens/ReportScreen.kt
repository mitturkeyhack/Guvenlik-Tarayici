package com.erkamyazilim.guvenliktarayici.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erkamyazilim.guvenliktarayici.analyzer.DetectedSdk
import com.erkamyazilim.guvenliktarayici.analyzer.PermissionInfo
import com.erkamyazilim.guvenliktarayici.analyzer.ScanFindings
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayici.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayici.ui.theme.DangerRed
import com.erkamyazilim.guvenliktarayici.ui.theme.DangerRedSoft
import com.erkamyazilim.guvenliktarayici.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayici.ui.theme.TextTertiary

private enum class ReportTab(val label: String) {
    REKLAM_SDK("Reklam SDK"),
    IZINLER("İzinler"),
    ONERILER("Öneriler"),
}

@Composable
fun ReportScreen(findings: ScanFindings, onBack: () -> Unit) {
    var tab by remember { mutableStateOf(ReportTab.REKLAM_SDK) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(start = 8.dp, top = 16.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Geri", tint = TextTertiary)
            }
            Text("Detaylı Rapor", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ReportTab.entries.forEach { t ->
                val selected = t == tab
                Text(
                    t.label,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (selected) MaterialTheme.colorScheme.background else TextTertiary,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else SurfaceDark)
                        .clickable { tab = t }
                        .padding(vertical = 9.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (tab) {
                ReportTab.REKLAM_SDK -> {
                    if (findings.detectedSdks.isEmpty()) {
                        item { EmptyNote("Reklam veya analitik SDK'sı bulunamadı.") }
                    } else {
                        items(findings.detectedSdks) { sdk -> SdkCard(sdk) }
                    }
                }
                ReportTab.IZINLER -> {
                    if (findings.permissions.isEmpty()) {
                        item { EmptyNote("İzin bilgisi bulunamadı.") }
                    } else {
                        items(findings.permissions.sortedByDescending { it.isDangerous }) { perm -> PermissionCard(perm) }
                    }
                }
                ReportTab.ONERILER -> {
                    item {
                        RecommendationCard(
                            title = "Önerilen sağlamlaştırma",
                            body = buildString {
                                if (findings.isDebuggable) appendLine("• debuggable=false yapın (şu an açık).")
                                if (findings.allowsBackup) appendLine("• android:allowBackup=\"false\" ekleyin (şu an izinli).")
                                if (!findings.hasValidSignature) appendLine("• İmza doğrulaması ekleyin; mevcut imza doğrulanamadı.")
                                appendLine("• Kod gizleme (R8/ProGuard) ve Play Integrity API eklemek, kodun sökülüp değiştirilmesini zorlaştırır.")
                                if (findings.adSdkCount >= 2) appendLine("• Reklam kontrolünü sunucu tarafına taşımak, istemci tarafı değişiklikleri etkisiz kılar.")
                            }.trim(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = TextTertiary, modifier = Modifier.padding(vertical = 20.dp))
}

@Composable
private fun SdkCard(sdk: DetectedSdk) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AccentTealSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(sdk.signature.displayName.first().toString(), color = AccentTeal, fontWeight = FontWeight.Black)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(sdk.signature.displayName, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                Text(sdk.signature.packagePath, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            }
            Text(
                sdk.signature.category.name,
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                modifier = Modifier
                    .background(SurfaceDark, RoundedCornerShape(999.dp))
                    .border(1.dp, BorderDark, RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            )
        }
        androidx.compose.material3.HorizontalDivider(color = BorderDark)
        Text(
            "${sdk.signature.dataCollected} ${sdk.signature.serverHost} sunucusuna veri gönderir.",
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
        )
    }
}

@Composable
private fun PermissionCard(perm: PermissionInfo) {
    val color = if (perm.isDangerous) DangerRed else AccentTeal
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(perm.displayName, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (perm.isDangerous) {
                Text(
                    "RİSKLİ",
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    modifier = Modifier
                        .background(DangerRedSoft, RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        Text(perm.reason, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
    }
}

@Composable
private fun RecommendationCard(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, AccentTeal.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Security, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = AccentTeal, fontWeight = FontWeight.Bold)
        }
        Text(body, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
    }
}
