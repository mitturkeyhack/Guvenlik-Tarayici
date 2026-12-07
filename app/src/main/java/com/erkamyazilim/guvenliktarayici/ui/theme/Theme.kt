package com.erkamyazilim.guvenliktarayici.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = AccentTeal,
    onPrimary = BackgroundDark,
    secondary = AccentBlue,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceDarkAlt,
    onSurfaceVariant = TextSecondary,
    error = DangerRed,
    outline = BorderDark,
)

@Composable
fun GuvenlikTarayiciTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Uygulama her zaman koyu temayla tasarlandı (güvenlik aracı hissiyatı için).
    MaterialTheme(
        colorScheme = DarkColors,
        typography = GuvenlikTarayiciTypography,
        content = content
    )
}
