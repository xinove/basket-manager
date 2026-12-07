package es.patio.basket.ui.pixel

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.patio.basket.pixel.argb
import es.patio.basket.pixel.tintMarks
import es.patio.basket.pixel.uiGlyph

@Composable
fun GlyphImage(
    kind: String,
    modifier: Modifier = Modifier.size(20.dp),
    mark: Int = argb(255, 243, 222),
    accent: Int = argb(255, 138, 31),
    contentDescription: String? = null,
) {
    val grid = remember(kind, mark, accent) { uiGlyph(kind).tintMarks(mark, accent) }
    PixelImage(grid, modifier, contentDescription)
}

@Composable
fun Glyph(kind: String, size: Dp, danger: Boolean = false) {
    GlyphImage(
        kind = kind,
        modifier = Modifier.size(size),
        mark = if (danger) argb(90, 16, 16) else argb(255, 243, 222),
        accent = if (danger) argb(226, 64, 48) else argb(255, 138, 31),
        contentDescription = kind,
    )
}
