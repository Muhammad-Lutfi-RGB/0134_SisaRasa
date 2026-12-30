package com.sisarasa.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val HerbGreen = Color(0xFF2E6F40)
val HerbGreenDark = Color(0xFF1E4D2B)
val HerbGreenContainer = Color(0xFFD5F0DA)
val WarmAmber = Color(0xFFD97706)
val WarmAmberContainer = Color(0xFFFEF3C7)
val CreamBackground = Color(0xFFF7F9F5)
val CardWhite = Color(0xFFFFFFFF)
val SoftOutline = Color(0xFFD6E0D6)
val DangerRed = Color(0xFFBA1A1A)
val DangerContainer = Color(0xFFFFDAD6)
val PendingBlue = Color(0xFF1D4ED8)
val PendingContainer = Color(0xFFDBEAFE)
val SlateText = Color(0xFF1F2933)
val MutedText = Color(0xFF5F6C68)

private val SisaRasaColorScheme = lightColorScheme(
    primary = HerbGreen,
    onPrimary = Color.White,
    primaryContainer = HerbGreenContainer,
    onPrimaryContainer = HerbGreenDark,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = Color(0xFF78350F),
    background = CreamBackground,
    onBackground = SlateText,
    surface = CardWhite,
    onSurface = SlateText,
    surfaceVariant = Color(0xFFEEF3EE),
    onSurfaceVariant = MutedText,
    outline = SoftOutline,
    error = DangerRed,
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun SisaRasaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SisaRasaColorScheme,
        content = content
    )
}