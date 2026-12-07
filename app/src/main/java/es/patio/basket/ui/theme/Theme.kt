package es.patio.basket.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.core.view.WindowCompat
import es.patio.basket.game.club.Crest
import es.patio.basket.game.club.CrestSymbol
import kotlin.math.pow

private val Cream = Color(0xFFF6F1E8)
private val Night = Color(0xFF12110F)

private val PatioTypography: Typography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Black),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun PatioTheme(crest: Crest? = null, content: @Composable () -> Unit) {
    val scheme = if (crest == null) fallbackColors() else colorsFor(crest)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity().window
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = PatioTypography,
        content = content,
    )
}

private fun colorsFor(crest: Crest): ColorScheme {
    val field = Color(crest.primary)
    val metal = Color(crest.secondary)
    val accent = brighter(field, metal).readableOnDark()
    val secondary = dimmer(field, metal).readableOnDark()
    val onAccent = accent.mix(Color.Black, 0.84f)
    val background = backgroundFor(field, metal)
    val surfaceLow = background.mix(Color.White, 0.045f)
    val surface = background.mix(Color.White, 0.08f)
    val surfaceHigh = background.mix(Color.White, 0.12f)
    val surfaceHighest = background.mix(accent, 0.20f)
    val container = accent.mix(background, 0.58f)
    val muted = Cream.mix(background, 0.30f)
    return darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = container,
        onPrimaryContainer = Cream,
        secondary = secondary,
        onSecondary = onAccent,
        secondaryContainer = container,
        onSecondaryContainer = Cream,
        tertiary = secondary,
        onTertiary = onAccent,
        tertiaryContainer = container,
        onTertiaryContainer = Cream,
        background = background,
        onBackground = Cream,
        surface = surface,
        onSurface = Cream,
        surfaceVariant = surfaceHighest,
        onSurfaceVariant = muted,
        outline = background.mix(accent, 0.42f),
        outlineVariant = background.mix(accent, 0.24f),
        surfaceDim = background,
        surfaceBright = surfaceHigh,
        surfaceContainerLowest = background,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        inverseSurface = Cream,
        inverseOnSurface = background,
        inversePrimary = accent,
    )
}

private fun fallbackColors() = colorsFor(
    Crest(
        id = "noche",
        name = "",
        blurb = "",
        primary = Night.toArgb(),
        secondary = Cream.toArgb(),
        symbol = CrestSymbol.BALL,
    ),
)

private fun backgroundFor(field: Color, metal: Color): Color {
    val fieldLight = field.luminance()
    return when {
        fieldLight < 0.04f -> metal.mix(Color.Black, 0.74f)
        fieldLight < 0.18f -> field.mix(Color.Black, 0.40f)
        else -> field.mix(Color.Black, 0.80f)
    }
}

private fun brighter(first: Color, second: Color): Color =
    if (first.luminance() >= second.luminance()) first else second

private fun dimmer(first: Color, second: Color): Color =
    if (first.luminance() < second.luminance()) first else second

private fun Color.readableOnDark(): Color {
    var color = this
    var guard = 0
    while (color.luminance() < 0.42f && guard < 8) {
        color = color.mix(Color.White, 0.18f)
        guard += 1
    }
    return color
}

private fun Color.luminance(): Float {
    fun channel(value: Float): Float {
        return if (value <= 0.04045f) {
            value / 12.92f
        } else {
            ((value + 0.055f) / 1.055f).pow(2.4f)
        }
    }
    return 0.2126f * channel(red) + 0.7152f * channel(green) + 0.0722f * channel(blue)
}

private fun Color.mix(other: Color, otherWeight: Float): Color {
    val weight = otherWeight.coerceIn(0f, 1f)
    val keep = 1f - weight
    return Color(
        red = red * keep + other.red * weight,
        green = green * keep + other.green * weight,
        blue = blue * keep + other.blue * weight,
        alpha = 1f,
    )
}

private fun Context.findActivity(): Activity {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    error("No hay una actividad para pintar las barras del sistema.")
}
