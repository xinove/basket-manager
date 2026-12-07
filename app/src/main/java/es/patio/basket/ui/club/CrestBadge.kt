package es.patio.basket.ui.club

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club.ClubLevel
import es.patio.basket.game.club.Crest
import es.patio.basket.game.club.CrestSymbol
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ClubCrest(crest: Crest, modifier: Modifier = Modifier) {
    val field = Color(crest.primary)
    val ink = Color(crest.secondary)
    Canvas(modifier) {
        val path = shieldPath(size)
        clipPath(path) {
            drawRect(field)
            drawOval(
                color = Color.White.copy(alpha = 0.16f),
                topLeft = Offset(size.width * 0.22f, size.height * 0.07f),
                size = Size(size.width * 0.56f, size.height * 0.16f),
            )
            drawSymbol(crest.symbol, ink, field)
        }
        drawPath(path, ink, style = Stroke(width = size.minDimension * 0.04f))
    }
}

@Composable
fun ClubLevelBar(xp: Int, modifier: Modifier = Modifier) {
    val level = ClubLevel.of(xp)
    val next = ClubLevel.nextStart(xp)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Nivel $level · ${ClubLevel.rank(level)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (next == null) "Al máximo" else "$xp / $next",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { ClubLevel.fraction(xp) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(99.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

private fun shieldPath(size: Size): Path {
    val width = size.width
    val height = size.height
    return Path().apply {
        moveTo(width * 0.50f, height * 0.96f)
        cubicTo(
            width * 0.16f,
            height * 0.78f,
            width * 0.08f,
            height * 0.62f,
            width * 0.08f,
            height * 0.40f,
        )
        lineTo(width * 0.08f, height * 0.18f)
        quadraticTo(width * 0.08f, height * 0.05f, width * 0.24f, height * 0.05f)
        lineTo(width * 0.76f, height * 0.05f)
        quadraticTo(width * 0.92f, height * 0.05f, width * 0.92f, height * 0.18f)
        lineTo(width * 0.92f, height * 0.40f)
        cubicTo(
            width * 0.92f,
            height * 0.62f,
            width * 0.84f,
            height * 0.78f,
            width * 0.50f,
            height * 0.96f,
        )
        close()
    }
}

private fun DrawScope.drawSymbol(symbol: CrestSymbol, ink: Color, field: Color) {
    when (symbol) {
        CrestSymbol.SUN -> drawSun(ink)
        CrestSymbol.TOWER -> drawTower(ink, field)
        CrestSymbol.WAVE -> drawWave(ink)
        CrestSymbol.LION -> drawLion(ink, field)
        CrestSymbol.OAK -> drawOak(ink)
        CrestSymbol.STAR -> drawStarMark(ink)
        CrestSymbol.BALL -> drawBall(ink, field)
        CrestSymbol.CROWN -> drawCrown(ink)
    }
}

private fun DrawScope.markCenter(): Offset = Offset(size.width * 0.5f, size.height * 0.40f)

private fun DrawScope.markRadius(): Float = min(size.width, size.height) * 0.20f

private fun DrawScope.drawSun(ink: Color) {
    val center = markCenter()
    val radius = markRadius()
    val stroke = radius * 0.16f
    drawCircle(ink, radius = radius * 0.48f, center = center)
    for (index in 0 until 8) {
        val angle = (index * PI / 4).toFloat()
        val inner = radius * 0.72f
        val outer = radius * 1.25f
        drawLine(
            color = ink,
            start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
            end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
            strokeWidth = stroke,
        )
    }
}

private fun DrawScope.drawTower(ink: Color, field: Color) {
    val center = markCenter()
    val radius = markRadius()
    val left = center.x - radius * 0.7f
    val top = center.y - radius * 1.15f
    val width = radius * 1.4f
    val height = radius * 2.1f
    drawRect(ink, topLeft = Offset(left, top + radius * 0.28f), size = Size(width, height - radius * 0.28f))
    val merlon = width / 5f
    for (index in 0 until 3) {
        drawRect(
            color = ink,
            topLeft = Offset(left + index * merlon * 1.6f, top),
            size = Size(merlon, radius * 0.38f),
        )
    }
    drawRect(
        color = field,
        topLeft = Offset(center.x - radius * 0.22f, center.y + radius * 0.15f),
        size = Size(radius * 0.44f, radius * 0.7f),
    )
}

private fun DrawScope.drawWave(ink: Color) {
    val center = markCenter()
    val radius = markRadius()
    val stroke = Stroke(width = radius * 0.22f)
    val upper = Path().apply {
        moveTo(center.x - radius * 1.3f, center.y - radius * 0.15f)
        cubicTo(
            center.x - radius * 0.6f,
            center.y - radius * 0.95f,
            center.x - radius * 0.1f,
            center.y - radius * 0.95f,
            center.x + radius * 0.15f,
            center.y - radius * 0.15f,
        )
        cubicTo(
            center.x + radius * 0.45f,
            center.y + radius * 0.55f,
            center.x + radius * 0.9f,
            center.y + radius * 0.55f,
            center.x + radius * 1.3f,
            center.y - radius * 0.15f,
        )
    }
    val lower = Path().apply {
        moveTo(center.x - radius * 1.3f, center.y + radius * 0.55f)
        cubicTo(
            center.x - radius * 0.6f,
            center.y - radius * 0.25f,
            center.x - radius * 0.1f,
            center.y - radius * 0.25f,
            center.x + radius * 0.15f,
            center.y + radius * 0.55f,
        )
        cubicTo(
            center.x + radius * 0.45f,
            center.y + radius * 1.25f,
            center.x + radius * 0.9f,
            center.y + radius * 1.25f,
            center.x + radius * 1.3f,
            center.y + radius * 0.55f,
        )
    }
    drawPath(upper, ink, style = stroke)
    drawPath(lower, ink, style = stroke)
}

private fun DrawScope.drawLion(ink: Color, field: Color) {
    val center = markCenter()
    val radius = markRadius()
    drawCircle(ink, radius = radius * 1.2f, center = center)
    drawCircle(field, radius = radius * 0.72f, center = Offset(center.x, center.y + radius * 0.08f))
    drawCircle(ink, radius = radius * 0.12f, center = Offset(center.x - radius * 0.24f, center.y))
    drawCircle(ink, radius = radius * 0.12f, center = Offset(center.x + radius * 0.24f, center.y))
    drawCircle(ink, radius = radius * 0.1f, center = Offset(center.x, center.y + radius * 0.28f))
}

private fun DrawScope.drawOak(ink: Color) {
    val center = markCenter()
    val radius = markRadius()
    drawCircle(ink, radius = radius * 0.72f, center = Offset(center.x, center.y - radius * 0.35f))
    drawCircle(ink, radius = radius * 0.55f, center = Offset(center.x - radius * 0.55f, center.y - radius * 0.05f))
    drawCircle(ink, radius = radius * 0.55f, center = Offset(center.x + radius * 0.55f, center.y - radius * 0.05f))
    drawRoundRect(
        color = ink,
        topLeft = Offset(center.x - radius * 0.16f, center.y + radius * 0.15f),
        size = Size(radius * 0.32f, radius * 0.95f),
        cornerRadius = CornerRadius(radius * 0.08f),
    )
}

private fun DrawScope.drawStarMark(ink: Color) {
    drawPath(starPath(markCenter(), markRadius() * 1.25f, markRadius() * 0.52f), ink)
}

private fun DrawScope.drawBall(ink: Color, field: Color) {
    val center = markCenter()
    val radius = markRadius() * 1.05f
    drawCircle(ink, radius = radius, center = center)
    val stroke = radius * 0.09f
    drawLine(
        field,
        Offset(center.x - radius, center.y),
        Offset(center.x + radius, center.y),
        strokeWidth = stroke,
    )
    drawLine(
        field,
        Offset(center.x, center.y - radius),
        Offset(center.x, center.y + radius),
        strokeWidth = stroke,
    )
    drawArc(
        color = field,
        startAngle = -60f,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.85f, center.y - radius),
        size = Size(radius * 1.2f, radius * 2f),
        style = Stroke(width = stroke),
    )
}

private fun DrawScope.drawCrown(ink: Color) {
    val center = markCenter()
    val radius = markRadius()
    val path = Path().apply {
        moveTo(center.x - radius * 1.15f, center.y + radius * 0.55f)
        lineTo(center.x - radius * 1.15f, center.y - radius * 0.15f)
        lineTo(center.x - radius * 0.55f, center.y + radius * 0.25f)
        lineTo(center.x, center.y - radius * 0.95f)
        lineTo(center.x + radius * 0.55f, center.y + radius * 0.25f)
        lineTo(center.x + radius * 1.15f, center.y - radius * 0.15f)
        lineTo(center.x + radius * 1.15f, center.y + radius * 0.55f)
        close()
    }
    drawPath(path, ink)
    drawCircle(ink, radius = radius * 0.14f, center = Offset(center.x, center.y - radius * 1.05f))
    drawCircle(ink, radius = radius * 0.12f, center = Offset(center.x - radius * 1.15f, center.y - radius * 0.32f))
    drawCircle(ink, radius = radius * 0.12f, center = Offset(center.x + radius * 1.15f, center.y - radius * 0.32f))
}

private fun starPath(center: Offset, outer: Float, inner: Float): Path {
    val path = Path()
    for (index in 0 until 10) {
        val angle = (-PI / 2.0 + index * PI / 5.0).toFloat()
        val radius = if (index % 2 == 0) outer else inner
        val x = center.x + cos(angle) * radius
        val y = center.y + sin(angle) * radius
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
