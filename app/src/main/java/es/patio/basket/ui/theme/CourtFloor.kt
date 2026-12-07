package es.patio.basket.ui.theme

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import es.patio.basket.R

@Composable
fun CourtFloor(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val tile = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.bg_parquet).asImageBitmap()
    }
    Canvas(modifier) {
        val scale = 3
        val tileWidth = tile.width * scale
        val tileHeight = tile.height * scale
        var y = 0
        while (y < size.height) {
            var x = 0
            while (x < size.width) {
                drawImage(
                    image = tile,
                    dstOffset = IntOffset(x, y),
                    dstSize = IntSize(tileWidth, tileHeight),
                    filterQuality = FilterQuality.None,
                )
                x += tileWidth
            }
            y += tileHeight
        }
        val line = Color(0xFFF4E7C8)
        val center = Offset(size.width / 2f, size.height * 0.40f)
        drawCircle(line, radius = size.minDimension * 0.22f, center = center, style = Stroke(4f))
        drawLine(line, Offset(center.x, 0f), Offset(center.x, size.height), strokeWidth = 4f)
        drawLine(line, Offset(0f, center.y), Offset(size.width, center.y), strokeWidth = 4f)
    }
}
