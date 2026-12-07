package com.erkamyazilim.guvenliktarayici.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.erkamyazilim.guvenliktarayici.analyzer.Verdict
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayici.ui.theme.DangerRed
import com.erkamyazilim.guvenliktarayici.ui.theme.DangerRedSoft
import com.erkamyazilim.guvenliktarayici.ui.theme.TextMuted
import com.erkamyazilim.guvenliktarayici.ui.theme.WarningAmber
import com.erkamyazilim.guvenliktarayici.ui.theme.WarningAmberSoft

enum class BottomTab(val route: String, val label: String) {
    TARA("home", "Tara"),
    GECMIS("history", "Geçmiş"),
    AYARLAR("settings", "Ayarlar"),
}

@Composable
fun BottomNavBar(current: BottomTab, onSelect: (BottomTab) -> Unit) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 10.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        BottomTab.entries.forEach { tab ->
            val selected = tab == current
            val tint = if (selected) AccentTeal else TextMuted
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val icon = when (tab) {
                        BottomTab.TARA -> Icons.Filled.Security
                        BottomTab.GECMIS -> Icons.Filled.History
                        BottomTab.AYARLAR -> Icons.Filled.Settings
                    }
                    androidx.compose.material3.IconButton(onClick = { onSelect(tab) }) {
                        Icon(icon, contentDescription = tab.label, tint = tint)
                    }
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = tint,
                    )
                }
            }
        }
    }
}

@Composable
fun VerdictBadge(verdict: Verdict) {
    val (text, color, soft) = when (verdict) {
        Verdict.GUVENLI -> Triple("GÜVENLİ", AccentTeal, AccentTealSoft)
        Verdict.DIKKAT -> Triple("DİKKAT", WarningAmber, WarningAmberSoft)
        Verdict.TEHLIKELI -> Triple("TEHLİKELİ", DangerRed, DangerRedSoft)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = Modifier
            .background(soft, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

fun verdictColor(verdict: Verdict): Color = when (verdict) {
    Verdict.GUVENLI -> AccentTeal
    Verdict.DIKKAT -> WarningAmber
    Verdict.TEHLIKELI -> DangerRed
}

fun verdictLabel(verdict: Verdict): String = when (verdict) {
    Verdict.GUVENLI -> "GÜVENLİ"
    Verdict.DIKKAT -> "DİKKAT"
    Verdict.TEHLIKELI -> "TEHLİKELİ"
}
