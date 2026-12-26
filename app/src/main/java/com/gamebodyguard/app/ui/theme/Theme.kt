package com.gamebodyguard.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.robinpcrd.cupertino.theme.CupertinoTheme

val IosBlue = Color(0xFF0A84FF)
val IosMint = Color(0xFF30D158)
val IosGreen = IosMint
val IosCyan = Color(0xFF64D2FF)
val IosOrange = Color(0xFFFF9F0A)
val IosRed = Color(0xFFFF453A)
val IosBackground = Color(0xFF0B0D12)
val IosCard = Color(0xFF1C1F27)
val IosCardHover = Color(0xFF252A34)
val IosSeparator = Color(0xFF2C313C)
val IosLabel = Color(0xFFF5F5F7)
val IosSecondary = Color(0xFF8E8E93)

val IosCardShape = RoundedCornerShape(16.dp)
val IosPillShape = RoundedCornerShape(50)
val IosIslandExpandedShape = RoundedCornerShape(28.dp)
val IosIslandCompactShape = RoundedCornerShape(50)

private val DarkIosScheme = darkColorScheme(
    primary = IosBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1C3A5E),
    secondary = IosCyan,
    tertiary = IosMint,
    background = IosBackground,
    surface = IosCard,
    surfaceContainerLow = IosCard,
    surfaceContainer = IosCardHover,
    surfaceVariant = IosCardHover,
    onSurface = IosLabel,
    onSurfaceVariant = IosSecondary,
    outline = IosSeparator,
    error = IosRed,
)

private val LightIosScheme = lightColorScheme(
    primary = IosBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEFF),
    secondary = Color(0xFF007AFF),
    tertiary = Color(0xFF34C759),
    background = Color(0xFFF2F2F7),
    surface = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFE5E5EA),
    surfaceVariant = Color(0xFFE5E5EA),
    onSurface = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFFD1D1D6),
    error = IosRed,
)

@Composable
fun GameBodyguardTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) DarkIosScheme else LightIosScheme
    MaterialTheme(colorScheme = scheme) {
        CupertinoTheme {
            content()
        }
    }
}
