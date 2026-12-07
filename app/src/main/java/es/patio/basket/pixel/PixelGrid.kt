package es.patio.basket.pixel

class PixelGrid(
    val width: Int,
    val height: Int,
    val pixels: IntArray,
) {
    init {
        require(pixels.size == width * height)
    }

    fun at(x: Int, y: Int): Int = pixels[y * width + x]
}

fun argb(red: Int, green: Int, blue: Int, alpha: Int = 255): Int {
    return (alpha shl 24) or (red shl 16) or (green shl 8) or blue
}

fun shade(color: Int, delta: Int): Int {
    fun channel(shift: Int): Int {
        return ((color ushr shift) and 0xFF).plus(delta).coerceIn(0, 255)
    }
    val alpha = (color ushr 24) and 0xFF
    return (alpha shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}

fun pixelSeed(id: String): Long {
    var hash = -3750763034362895579L
    for (char in id) {
        hash = hash xor char.code.toLong()
        hash *= 1099511628211L
    }
    return hash
}

fun Long.positiveMod(bound: Int): Int {
    val remainder = (this % bound).toInt()
    return if (remainder < 0) remainder + bound else remainder
}

class PixelRng(seed: Long) {
    private var state: Long = seed xor 0x9E3779B97F4A7C15UL.toLong()

    fun next(bound: Int): Int {
        require(bound > 0)
        state = state * 6364136223846793005L + 1442695040888963407L
        val bits = (state ushr 33).toInt() and Int.MAX_VALUE
        return bits % bound
    }
}

class PixelCanvas(val width: Int, val height: Int) {
    private val pixels = IntArray(width * height)

    fun plot(x: Int, y: Int, color: Int) {
        if (color == 0 || x !in 0 until width || y !in 0 until height) return
        pixels[y * width + x] = color
    }

    fun fill(x: Int, y: Int, w: Int, h: Int, color: Int) {
        for (yy in y until y + h) {
            for (xx in x until x + w) {
                plot(xx, yy, color)
            }
        }
    }

    fun at(x: Int, y: Int): Int {
        if (x !in 0 until width || y !in 0 until height) return 0
        return pixels[y * width + x]
    }

    fun glyph(rows: IntArray, x: Int, y: Int, color: Int) {
        rows.forEachIndexed { row, bits ->
            for (column in 0 until 3) {
                val on = (bits shr (2 - column)) and 1 == 1
                if (on) plot(x + column, y + row, color)
            }
        }
    }

    fun outline(color: Int) {
        val source = pixels.copyOf()
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (source[y * width + x] != 0) continue
                val touches = (x > 0 && source[y * width + x - 1] != 0) ||
                    (x + 1 < width && source[y * width + x + 1] != 0) ||
                    (y > 0 && source[(y - 1) * width + x] != 0) ||
                    (y + 1 < height && source[(y + 1) * width + x] != 0)
                if (touches) pixels[y * width + x] = color
            }
        }
    }

    fun toGrid(): PixelGrid = PixelGrid(width, height, pixels.copyOf())
}

internal val digitGlyphs: Array<IntArray> = arrayOf(
    intArrayOf(0b111, 0b101, 0b101, 0b101, 0b111),
    intArrayOf(0b010, 0b110, 0b010, 0b010, 0b111),
    intArrayOf(0b111, 0b001, 0b111, 0b100, 0b111),
    intArrayOf(0b111, 0b001, 0b111, 0b001, 0b111),
    intArrayOf(0b101, 0b101, 0b111, 0b001, 0b001),
    intArrayOf(0b111, 0b100, 0b111, 0b001, 0b111),
    intArrayOf(0b111, 0b100, 0b111, 0b101, 0b111),
    intArrayOf(0b111, 0b001, 0b010, 0b010, 0b010),
    intArrayOf(0b111, 0b101, 0b111, 0b101, 0b111),
    intArrayOf(0b111, 0b101, 0b111, 0b001, 0b111),
)
