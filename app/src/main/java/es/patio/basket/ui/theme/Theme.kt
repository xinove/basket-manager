package es.patio.basket.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.R

private val Navy = Color(0xFF0B1220)
private val NavyRaised = Color(0xFF162033)
private val NavyHigh = Color(0xFF243044)
private val Hardwood = Color(0xFFC4894F)
private val Cream = Color(0xFFF4E7C8)
private val CreamMuted = Color(0xFFC9BBA6)
private val Orange = Color(0xFFFF8A1F)
private val Ink = Color(0xFF1A1208)
private val Line = Color(0xFF3D4C66)

private val PatioColors = darkColorScheme(
    primary = Orange,
    onPrimary = Ink,
    primaryContainer = Color(0xFF5A2E08),
    onPrimaryContainer = Color(0xFFFFE3B8),
    secondary = Hardwood,
    onSecondary = Ink,
    secondaryContainer = Color(0xFF4A3018),
    onSecondaryContainer = Cream,
    background = Navy,
    onBackground = Cream,
    surface = NavyRaised,
    onSurface = Cream,
    surfaceVariant = NavyHigh,
    onSurfaceVariant = CreamMuted,
    outline = Line,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))

private val PatioTypography: Typography = Typography().let { base ->
    base.copy(
        headlineLarge = TextStyle(fontFamily = Pixel, fontSize = 22.sp, lineHeight = 30.sp),
        headlineMedium = TextStyle(fontFamily = Pixel, fontSize = 16.sp, lineHeight = 24.sp),
        titleLarge = TextStyle(fontFamily = Pixel, fontSize = 14.sp, lineHeight = 20.sp),
        titleMedium = base.titleMedium,
        bodyLarge = base.bodyLarge,
        bodyMedium = base.bodyMedium,
        labelLarge = base.labelLarge,
    )
}

private val PatioShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun PatioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PatioColors,
        typography = PatioTypography,
        shapes = PatioShapes,
        content = content,
    )
}

@Composable
fun Modifier.arcadeCard(): Modifier {
    val shape = RoundedCornerShape(14.dp)
    return this
        .shadow(10.dp, shape, ambientColor = Color(0x99000000), spotColor = Color(0xCC000000))
        .clip(shape)
        .background(MaterialTheme.colorScheme.surface)
        .border(2.dp, MaterialTheme.colorScheme.outline, shape)
}
