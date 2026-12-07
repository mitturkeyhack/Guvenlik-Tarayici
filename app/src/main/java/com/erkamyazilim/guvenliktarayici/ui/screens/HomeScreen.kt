package com.erkamyazilim.guvenliktarayici.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erkamyazilim.guvenliktarayici.analyzer.Verdict
import com.erkamyazilim.guvenliktarayici.data.ScanEntity
import com.erkamyazilim.guvenliktarayici.ui.components.verdictColor
import com.erkamyazilim.guvenliktarayici.ui.components.verdictLabel
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayici.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayici.ui.theme.BorderDarkStrong
import com.erkamyazilim.guvenliktarayici.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayici.ui.theme.SurfaceDarkAlt
import com.erkamyazilim.guvenliktarayici.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    recentHistory: List<ScanEntity>,
    onFilePicked: (Uri, String) -> Unit,
    onOpenHistoryItem: (Long) -> Unit,
) {
    val context = LocalContext.current
    var pendingUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pendingUri = uri
    }

    LaunchedEffect(pendingUri) {
        val uri = pendingUri ?: return@LaunchedEffect
        val name = queryDisplayName(uri, context) ?: "secili_dosya.apk"
        onFilePicked(uri, name)
        pendingUri = null
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "APK Güvenlik Tarayıcı",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Text(
                "Kendi uygulamalarını tara, güçlendir",
                style = MaterialTheme.typography.bodyMedium,
                color = TextTertiary,
                modifier = Modifier.padding(start = 36.dp, top = 2.dp),
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.5.dp, BorderDarkStrong, RoundedCornerShape(16.dp))
                    .clickable {
                        launcher.launch(
                            arrayOf(
                                "application/vnd.android.package-archive",
                                "application/octet-stream",
                                "*/*",
                            )
                        )
                    }
                    .padding(vertical = 36.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AccentTealSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.UploadFile,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "APK veya AAB dosyasını seç",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        "Dosyayı seçmek için dokun",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                    )
                }
                Text(
                    "Dosya Seç",
                    color = MaterialTheme.colorScheme.background,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                        .padding(horizontal = 20.dp, vertical = 9.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "SON TARAMALAR",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextTertiary,
                )
                if (recentHistory.isEmpty()) {
                    Text(
                        "Henüz bir tarama yapılmadı.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                    )
                }
                recentHistory.take(5).forEach { entity ->
                    RecentScanRow(entity, onClick = { onOpenHistoryItem(entity.id) })
                }
            }
        }
    }
}

@Composable
private fun RecentScanRow(entity: ScanEntity, onClick: () -> Unit) {
    val verdict = runCatching { Verdict.valueOf(entity.verdict) }.getOrDefault(Verdict.DIKKAT)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceDarkAlt),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Description, contentDescription = null, tint = TextTertiary)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                entity.fileName,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            val dateText = remember(entity.scannedAtEpochMillis) {
                SimpleDateFormat("d MMMM, HH:mm", Locale("tr")).format(Date(entity.scannedAtEpochMillis))
            }
            Text(
                "$dateText · ${entity.adSdkCount} reklam SDK'sı bulundu",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
                maxLines = 1,
            )
        }
        Text(
            verdictLabel(verdict),
            style = MaterialTheme.typography.labelMedium,
            color = verdictColor(verdict),
        )
    }
}

private fun queryDisplayName(uri: Uri, context: android.content.Context): String? {
    return runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else null
        }
    }.getOrNull()
}
