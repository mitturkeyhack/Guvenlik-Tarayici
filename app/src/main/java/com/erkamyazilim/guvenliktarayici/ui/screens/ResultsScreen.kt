package com.erkamyazilim.guvenliktarayici.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erkamyazilim.guvenliktarayici.analyzer.ScanFindings
import com.erkamyazilim.guvenliktarayici.analyzer.Verdict
import com.erkamyazilim.guvenliktarayici.ui.components.verdictColor
import com.erkamyazilim.guvenliktarayici.ui.components.verdictLabel
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayici.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayici.ui.theme.DangerRed
import com.erkamyazilim.guvenliktarayici.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayici.ui.theme.TextTertiary
import com.erkamyazilim.guvenliktarayici.ui.theme.WarningAmber

@Composable
fun ResultsScreen(
    findings: ScanFindings,
    onBack: () -> Unit,
    onViewReport: () -> Unit,
) {
    val accent = verdictColor(findings.verdict)

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(start = 8.dp, top = 16.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Geri", tint = TextTertiary)
            }
            Text(findings.fileName, style = MaterialTheme.typography.bodyMedium, color = TextTertiary)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SurfaceDark)
                        .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                        .padding(vertical = 28.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = accent, modifier = Modifier.size(44.dp))
                    Text(
                        verdictLabel(findings.verdict),
                        style = MaterialTheme.typography.headlineSmall,
                        color = accent,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        verdictSummary(findings),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextTertiary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatCard(
                        value = if (findings.hasValidSignature) "0" else "1",
                        label = "İmza Sorunu",
                        color = if (findings.hasValidSignature) AccentTeal else DangerRed,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        value = findings.adSdkCount.toString(),
                        label = "Reklam SDK",
                        color = WarningAmber,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        value = findings.dangerousPermissionCount.toString(),
                        label = "Riskli İzin",
                        color = DangerRed,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Text(
                    "ÖZET",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextTertiary,
                )
            }

            item {
                SummaryRow(
                    title = "Reklam SDK'ları",
                    subtitle = if (findings.detectedSdks.isEmpty()) {
                        "Reklam SDK'sı bulunamadı"
                    } else {
                        findings.detectedSdks.joinToString(", ") { it.signature.displayName }
                    },
                    onClick = onViewReport,
                )
            }
            item {
                SummaryRow(
                    title = "İzinler",
                    subtitle = if (findings.dangerousPermissionCount == 0) {
                        "Riskli izin bulunamadı"
                    } else {
                        "${findings.dangerousPermissionCount} riskli izin tespit edildi"
                    },
                    onClick = onViewReport,
                )
            }
            item {
                SummaryRow(
                    title = "İmza ve kod bütünlüğü",
                    subtitle = if (findings.hasValidSignature) {
                        "İmza doğrulandı"
                    } else {
                        "İmza doğrulanamadı — eklenebilir"
                    },
                    onClick = onViewReport,
                )
            }
            if (findings.manifestInfoLimited) {
                item {
                    Text(
                        "Not: AAB dosyalarında izin ve imza bilgisi sınırlıdır; en doğru sonuç için APK ile tarama yapın.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                "Detaylı Raporu Gör",
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = MaterialTheme.colorScheme.background,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onViewReport)
                    .padding(14.dp),
            )
        }
    }
}

private fun verdictSummary(findings: ScanFindings): String = when (findings.verdict) {
    Verdict.GUVENLI -> "Belirgin bir risk sinyali bulunamadı."
    Verdict.DIKKAT -> "Virüs bulunamadı, ancak reklam SDK'ları ve/veya geniş izinler tespit edildi."
    Verdict.TEHLIKELI -> "Yüksek riskli izin kombinasyonu veya imza sorunu tespit edildi."
}

@Composable
private fun StatCard(value: String, label: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextTertiary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun SummaryRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextTertiary, maxLines = 2)
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextTertiary)
    }
}
