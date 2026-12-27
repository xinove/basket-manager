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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Orange = Color(0xFFFF8A1F)
private val Ink = Color(0xFF1A1208)

private val PatioColors = darkColorScheme(
    primary = Orange,
    onPrimary = Ink,
    primaryContainer = Color(0xFF5A2E08),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFC4894F),
    onSecondary = Ink,
    secondaryContainer = Color(0xFF16304F),
    onSecondaryContainer = Color.White,
    background = Color(0xFF0E1A33),
    onBackground = Color.White,
    surface = Color(0xFF16304F),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E3A5F),
    onSurfaceVariant = Color(0xFFE8EEF7),
    outline = Color(0xFF8AA0C2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val PatioTypography: Typography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = Color.White),
        headlineMedium = base.headlineMedium.copy(fontSize = 22.sp, lineHeight = 28.sp, color = Color.White),
        titleLarge = base.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp, color = Color.White),
        titleMedium = base.titleMedium.copy(fontSize = 16.sp, lineHeight = 22.sp, color = Color.White),
        titleSmall = base.titleSmall.copy(fontSize = 14.sp, lineHeight = 18.sp, color = Color.White),
        bodyLarge = base.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp, color = Color.White),
        bodyMedium = base.bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp, color = Color.White),
        bodySmall = base.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp, color = Color(0xFFE8EEF7)),
        labelLarge = base.labelLarge.copy(fontSize = 14.sp, lineHeight = 18.sp, color = Color.White),
        labelSmall = base.labelSmall.copy(fontSize = 12.sp, lineHeight = 16.sp, color = Color.White),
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
    val outer = RoundedCornerShape(12.dp)
    return this
        .shadow(6.dp, outer, ambientColor = Color(0x66000000), spotColor = Color(0x88000000))
        .clip(outer)
        .background(Color(0xFF16304F))
        .border(1.dp, Color(0xFF8AA0C2), outer)
}
