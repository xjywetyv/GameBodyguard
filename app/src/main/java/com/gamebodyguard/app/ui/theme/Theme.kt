package com.gamebodyguard.app.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val Accent = Color(0xFF38E8C6)
val AccentDeep = Color(0xFF00B89C)
val AccentGlow = Color(0xFF7CF7DF)
val Danger = Color(0xFFFF6B7A)
val Warning = Color(0xFFFFC857)

val CardShape = RoundedCornerShape(20.dp)
val TileShape = RoundedCornerShape(14.dp)
val PillShape = RoundedCornerShape(50)

private val DarkScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF04241F),
    primaryContainer = Color(0xFF0F3D36),
    onPrimaryContainer = AccentGlow,
    secondary = AccentDeep,
    secondaryContainer = Color(0xFF13312E),
    tertiary = Warning,
    background = Color(0xFF0A0F12),
    surface = Color(0xFF111A1E),
    surfaceContainerLow = Color(0xFF152126),
    surfaceContainer = Color(0xFF1A282E),
    surfaceVariant = Color(0xFF1E2D33),
    error = Danger,
)

private val LightScheme = lightColorScheme(
    primary = AccentDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC6F7EC),
    onPrimaryContainer = Color(0xFF003A31),
    secondary = Color(0xFF00796B),
    background = Color(0xFFF4F8F8),
    surface = Color.White,
    surfaceContainerLow = Color(0xFFEDF4F3),
    surfaceContainer = Color(0xFFE5F0EE),
    surfaceVariant = Color(0xFFDCEAE7),
    error = Danger,
)

@Composable
fun GameBodyguardTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkScheme
        else -> LightScheme
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
