package com.erkamyazilim.guvenliktarayici.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erkamyazilim.guvenliktarayici.analyzer.Verdict
import com.erkamyazilim.guvenliktarayici.data.ScanEntity
import com.erkamyazilim.guvenliktarayici.ui.components.verdictColor
import com.erkamyazilim.guvenliktarayici.ui.components.verdictLabel
import com.erkamyazilim.guvenliktarayici.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayici.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayici.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(history: List<ScanEntity>, onOpenItem: (Long) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Geçmiş",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(24.dp),
        )
        if (history.isEmpty()) {
            Text(
                "Henüz bir tarama yapılmadı.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextTertiary,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(history) { entity -> HistoryRow(entity, onClick = { onOpenItem(entity.id) }) }
            }
        }
    }
}

@Composable
private fun HistoryRow(entity: ScanEntity, onClick: () -> Unit) {
    val verdict = runCatching { Verdict.valueOf(entity.verdict) }.getOrDefault(Verdict.DIKKAT)
    val dateText = remember(entity.scannedAtEpochMillis) {
        SimpleDateFormat("d MMMM yyyy, HH:mm", Locale("tr")).format(Date(entity.scannedAtEpochMillis))
    }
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
            Text(entity.fileName, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
            Text(dateText, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
        }
        Text(verdictLabel(verdict), style = MaterialTheme.typography.labelMedium, color = verdictColor(verdict))
    }
}
