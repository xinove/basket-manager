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
        val plankWidth = 14f
        val colors = listOf(
            Color(0xFF8A5A32),
            Color(0xFF7A4E2C),
            Color(0xFF94643A),
            Color(0xFF6E4628),
        )
        var x = 0f
        var index = 0
        while (x < size.width) {
            var y = 0f
            val offset = if (index % 2 == 0) 0f else 22f
            y -= offset
            var row = 0
            while (y < size.height) {
                val length = 36f + ((index * 3 + row) % 4) * 10f
                drawRect(
                    color = colors[(index + row) % colors.size],
                    topLeft = Offset(x, y),
                    size = Size(plankWidth - 1f, length - 1f),
                )
                y += length
                row += 1
            }
            x += plankWidth
            index += 1
        }
        val line = Color(0xE6F7F1E4)
        val center = Offset(size.width / 2f, size.height * 0.46f)
        val radius = size.minDimension * 0.16f
        drawCircle(line, radius = radius, center = center, style = Stroke(3f))
        drawCircle(line.copy(alpha = 0.9f), radius = 4f, center = center)
        drawLine(line, Offset(center.x, 0f), Offset(center.x, size.height), strokeWidth = 3f)
        drawLine(line, Offset(0f, center.y), Offset(size.width, center.y), strokeWidth = 3f)
        val keyTop = center.y - radius * 1.35f
        drawRect(
            color = line,
            topLeft = Offset(center.x - radius * 0.7f, keyTop),
            size = Size(radius * 1.4f, radius * 1.15f),
            style = Stroke(3f),
        )
    }
}
