package es.patio.basket.pixel

fun titleArena(): PixelGrid {
    val canvas = PixelCanvas(96, 72)
    canvas.fill(0, 0, 96, 72, argb(14, 26, 48))
    canvas.fill(0, 0, 96, 18, argb(22, 40, 68))
    for (x in 4 until 92 step 6) {
        canvas.fill(x, 4, 4, 8, argb(232, 196, 120))
        canvas.plot(x + 1, 6, argb(255, 236, 190))
    }
    canvas.fill(0, 18, 96, 6, argb(48, 32, 24))
    for (y in 24 until 72) {
        val tone = if ((y / 3) % 2 == 0) argb(176, 112, 62) else argb(156, 96, 52)
        canvas.fill(0, y, 96, 1, tone)
    }
    canvas.fill(8, 30, 80, 2, argb(244, 236, 214))
    canvas.fill(8, 30, 2, 36, argb(244, 236, 214))
    canvas.fill(86, 30, 2, 36, argb(244, 236, 214))
    canvas.fill(36, 30, 24, 16, argb(28, 52, 96))
    canvas.fill(42, 28, 12, 3, argb(244, 236, 214))
    canvas.fill(46, 22, 4, 8, argb(220, 220, 224))
    canvas.fill(40, 20, 16, 2, argb(232, 92, 42))
    drawFigure(canvas, 22, 40, argb(204, 78, 22), argb(244, 228, 196), argb(242, 198, 156))
    drawFigure(canvas, 62, 38, argb(22, 48, 112), argb(242, 193, 78), argb(140, 90, 62))
    canvas.fill(44, 48, 8, 8, argb(232, 112, 36))
    canvas.fill(46, 50, 4, 4, argb(255, 168, 72))
    canvas.outline(argb(8, 12, 22))
    return canvas.toGrid()
}

private fun drawFigure(canvas: PixelCanvas, x: Int, y: Int, jersey: Int, trim: Int, skin: Int) {
    canvas.fill(x + 4, y, 8, 8, skin)
    canvas.fill(x + 4, y, 8, 3, argb(42, 28, 22))
    canvas.plot(x + 6, y + 4, argb(20, 14, 10))
    canvas.plot(x + 9, y + 4, argb(20, 14, 10))
    canvas.fill(x + 2, y + 8, 12, 12, jersey)
    canvas.fill(x + 2, y + 8, 2, 12, trim)
    canvas.fill(x + 12, y + 8, 2, 12, trim)
    canvas.fill(x + 3, y + 20, 4, 8, skin)
    canvas.fill(x + 9, y + 20, 4, 8, skin)
    canvas.fill(x + 2, y + 27, 5, 2, argb(24, 24, 28))
    canvas.fill(x + 9, y + 27, 5, 2, argb(24, 24, 28))
}
