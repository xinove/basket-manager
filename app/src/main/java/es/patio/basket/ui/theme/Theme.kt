package es.patio.basket.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

private val Court = Color(0xFF10211C)
private val CourtRaised = Color(0xFF173028)
private val CourtHigh = Color(0xFF21443A)
private val Cream = Color(0xFFF3EDE2)
private val CreamMuted = Color(0xFFC9D5CE)
private val Amber = Color(0xFFF5A524)
private val Ink = Color(0xFF2A1800)
private val Orange = Color(0xFFE86A17)
private val Line = Color(0xFF3E5C52)

private val PatioColors = darkColorScheme(
    primary = Amber,
    onPrimary = Ink,
    primaryContainer = Color(0xFF5C3B08),
    onPrimaryContainer = Color(0xFFFFE3B0),
    secondary = Orange,
    onSecondary = Ink,
    background = Court,
    onBackground = Cream,
    surface = CourtRaised,
    onSurface = Cream,
    surfaceVariant = CourtHigh,
    onSurfaceVariant = CreamMuted,
    outline = Line,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val PatioTypography: Typography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Black),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun PatioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PatioColors,
        typography = PatioTypography,
        content = content,
    )
}
