package es.patio.basket.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun CourtFloor(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val plank = 18f
        var y = 0f
        var band = 0
        while (y < size.height) {
            drawRect(
                color = if (band % 2 == 0) Color(0xFF4A2E1C) else Color(0xFF5A3824),
                topLeft = Offset(0f, y),
                size = Size(size.width, plank),
            )
            y += plank
            band += 1
        }
        val line = Color(0x66F4E7C8)
        drawLine(line, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 3f)
        drawCircle(
            color = line,
            radius = size.minDimension * 0.18f,
            center = Offset(size.width / 2f, size.height * 0.72f),
            style = Stroke(3f),
        )
    }
}
