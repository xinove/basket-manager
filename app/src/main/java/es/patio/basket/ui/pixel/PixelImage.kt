package es.patio.basket.ui.pixel

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import es.patio.basket.pixel.PixelGrid
import kotlin.math.floor
import kotlin.math.min

fun Int.asComposeColor(): Color {
    val alpha = ((this ushr 24) and 0xFF) / 255f
    val red = ((this ushr 16) and 0xFF) / 255f
    val green = ((this ushr 8) and 0xFF) / 255f
    val blue = (this and 0xFF) / 255f
    return Color(red, green, blue, alpha)
}

@Composable
fun PixelImage(
    grid: PixelGrid,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val described = if (contentDescription == null) {
        modifier
    } else {
        modifier.semantics { this.contentDescription = contentDescription }
    }
    Canvas(described) {
        val scale = floor(min(size.width / grid.width, size.height / grid.height)).coerceAtLeast(1f)
        val left = floor((size.width - scale * grid.width) / 2f)
        val top = floor((size.height - scale * grid.height) / 2f)
        for (y in 0 until grid.height) {
            var x = 0
            while (x < grid.width) {
                val color = grid.pixels[y * grid.width + x]
                if ((color ushr 24) == 0) {
                    x += 1
                    continue
                }
                var run = 1
                while (x + run < grid.width && grid.pixels[y * grid.width + x + run] == color) {
                    run += 1
                }
                drawRect(
                    color = color.asComposeColor(),
                    topLeft = Offset(left + x * scale, top + y * scale),
                    size = Size(run * scale, scale),
                )
                x += run
            }
        }
    }
}
