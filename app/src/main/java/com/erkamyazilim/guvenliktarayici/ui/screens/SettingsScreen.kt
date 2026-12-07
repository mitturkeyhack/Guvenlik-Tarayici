package com.erkamyazilim.guvenliktarayici.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.erkamyazilim.guvenliktarayici.BuildConfig
import com.erkamyazilim.guvenliktarayici.ui.theme.TextTertiary

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            "Ayarlar",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "Güvenlik Tarayıcı · sürüm ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextTertiary,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            "Bu uygulama, seçtiğiniz APK/AAB dosyalarını yalnızca cihazınızda analiz eder; " +
                "hiçbir dosya internete gönderilmez.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextTertiary,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
