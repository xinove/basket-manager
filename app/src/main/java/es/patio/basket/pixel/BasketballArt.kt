package es.patio.basket.pixel

import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class BallLook(
    val base: Int,
    val shade: Int,
    val light: Int,
    val seam: Int,
    val pebble: Int,
    val wear: Double = 0.0,
    val shine: Double = 0.4,
    val rubber: Double = 0.0,
    val accent: Int? = null,
    val glow: Int? = null,
)

fun basketball(look: BallLook, size: Int = 192): PixelGrid {
    val canvas = PixelCanvas(size, size)
    val cx = size / 2.0
    val cy = size / 2.0
    val radius = size * 0.42
    val light = normalize(-0.38, -0.52, 0.76)
    val half = normalize(light[0], light[1], light[2] + 1.0)
    for (y in 0 until size) {
        for (x in 0 until size) {
            val nx = (x + 0.5 - cx) / radius
            val ny = (y + 0.5 - cy) / radius
            val rr = nx * nx + ny * ny
            val shadow = contactShadow(x, y, cx, cy, radius)
            if (rr > 1.04) {
                canvas.plot(x, y, outside(look, rr, shadow, y > cy))
                continue
            }
            val edge = sqrt(rr)
            val cover = if (edge <= 0.985) 1.0 else max(0.0, (1.02 - edge) / 0.035)
            if (cover <= 0.0) {
                canvas.plot(x, y, outside(look, rr, shadow, y > cy))
                continue
            }
            val nz = sqrt(max(0.0, 1.0 - min(rr, 1.0)))
            val color = shadeBall(look, nx, ny, nz, edge, light, half)
            val alpha = (255 * cover).toInt().coerceIn(0, 255)
            canvas.plot(x, y, overShadow(color, alpha, shadow, y > cy))
        }
    }
    return canvas.toGrid()
}

private fun shadeBall(
    look: BallLook,
    nx: Double,
    ny: Double,
    nz: Double,
    edge: Double,
    light: DoubleArray,
    half: DoubleArray,
): Int {
    val ndotl = max(0.0, nx * light[0] + ny * light[1] + nz * light[2])
    val ndoth = max(0.0, nx * half[0] + ny * half[1] + nz * half[2])
    val fresnel = (1.0 - nz) * (1.0 - nz)
    val lon = atan2(nx, nz)
    val lat = asin(ny.coerceIn(-1.0, 1.0))
    val pebble = fbm(lon * 18.0 + 3.1, lat * 18.0 + 1.7)
    val grain = fbm(lon * 46.0, lat * 46.0)
    val bump = (pebble - 0.5) * 0.55 + (grain - 0.5) * 0.25

    var tone = mix(look.shade, look.base, 0.35 + ndotl * 0.75)
    tone = mix(tone, look.light, max(0.0, ndotl - 0.62) * 1.4)
    tone = mix(tone, look.pebble, 0.18 + bump * 0.35)
    if (pebble < 0.42) tone = shade(tone, -18)

    if (look.wear > 0.0) {
        val dirt = fbm(lon * 7.0 + 9.0, lat * 7.0)
        if (dirt > 0.62) tone = mix(tone, argb(92, 74, 52), (dirt - 0.62) * look.wear * 1.6)
        val scuff = fbm(lon * 22.0 + 4.0, lat * 9.0)
        if (scuff > 0.72) tone = mix(tone, look.light, (scuff - 0.72) * look.wear)
    }
    if (look.rubber > 0.4) {
        tone = mix(tone, look.base, 0.12)
    }

    val dist = seamDistance(nx, ny, nz)
    val seamW = 0.030
    if (dist < seamW) {
        val lip = dist / seamW
        tone = if (lip > 0.62) {
            mix(tone, shade(look.seam, 36), (lip - 0.62) / 0.38 * 0.35)
        } else {
            mix(look.seam, shade(look.seam, -18), 1.0 - lip / 0.62)
        }
    } else if (look.accent != null && dist < seamW * 1.7) {
        tone = mix(tone, look.accent, 0.16)
    }

    val specPow = if (look.rubber > 0.5) 16.0 else 46.0
    val spec = Math.pow(ndoth, specPow) * look.shine
    tone = lift(tone, spec)
    tone = mix(tone, look.shade, fresnel * 0.42)
    if (edge > 0.9) tone = shade(tone, -((edge - 0.9) * 80).toInt())
    return tone or (0xFF shl 24)
}

private fun seamDistance(nx: Double, ny: Double, nz: Double): Double {
    val tilt = Math.toRadians(38.0)
    val c = cos(tilt)
    val s = sin(tilt)
    return min(abs(ny), min(abs(nx), min(abs(nx * c + nz * s), abs(nx * c - nz * s))))
}

private fun contactShadow(x: Int, y: Int, cx: Double, cy: Double, radius: Double): Double {
    val sx = (x + 0.5 - cx) / (radius * 0.92)
    val sy = (y + 0.5 - (cy + radius * 0.78)) / (radius * 0.22)
    return exp(-(sx * sx + sy * sy) * 1.6)
}

private fun outside(look: BallLook, rr: Double, shadow: Double, below: Boolean): Int {
    val glow = look.glow
    if (glow != null && rr < 1.22) {
        val g = max(0.0, 1.0 - (sqrt(rr) - 1.0) / 0.22)
        val alpha = (48 * g * g).toInt().coerceIn(0, 48)
        if (alpha > 0) return (alpha shl 24) or (glow and 0x00FFFFFF)
    }
    if (below && shadow > 0.05) {
        val alpha = (78 * shadow).toInt().coerceIn(0, 78)
        return (alpha shl 24) or (18 shl 16) or (12 shl 8) or 8
    }
    return 0
}

private fun overShadow(color: Int, alpha: Int, shadow: Double, below: Boolean): Int {
    if (!below || shadow <= 0.05 || alpha >= 255) {
        return (alpha shl 24) or (color and 0x00FFFFFF)
    }
    val shadowA = 78 * shadow
    val outA = alpha + shadowA * (1.0 - alpha / 255.0)
    if (outA <= 0.0) return 0
    fun channel(shift: Int, shadowChannel: Int): Int {
        val ball = (color ushr shift) and 0xFF
        return ((ball * alpha + shadowChannel * shadowA * (1.0 - alpha / 255.0)) / outA).toInt().coerceIn(0, 255)
    }
    return (outA.toInt().coerceIn(0, 255) shl 24) or (channel(16, 18) shl 16) or (channel(8, 12) shl 8) or channel(0, 8)
}

private fun normalize(x: Double, y: Double, z: Double): DoubleArray {
    val length = sqrt(x * x + y * y + z * z)
    return doubleArrayOf(x / length, y / length, z / length)
}

private fun mix(a: Int, b: Int, t: Double): Int {
    val amount = t.coerceIn(0.0, 1.0)
    fun channel(shift: Int): Int {
        val from = (a ushr shift) and 0xFF
        val to = (b ushr shift) and 0xFF
        return (from + ((to - from) * amount)).toInt().coerceIn(0, 255)
    }
    return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}

private fun lift(color: Int, amount: Double): Int {
    fun channel(shift: Int): Int {
        val value = (color ushr shift) and 0xFF
        return (value + amount * 255).toInt().coerceIn(0, 255)
    }
    return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}

private fun hash2(x: Int, y: Int): Double {
    var n = (x * 374761393 + y * 668265263)
    n = (n xor (n ushr 13)) * 1274126177
    n = n xor (n ushr 16)
    return (n.toLong() and 0xFFFFFFFFL) / 4294967295.0
}

private fun noise(x: Double, y: Double): Double {
    val x0 = floor(x).toInt()
    val y0 = floor(y).toInt()
    var fx = x - x0
    var fy = y - y0
    fx = fx * fx * (3 - 2 * fx)
    fy = fy * fy * (3 - 2 * fy)
    val a = hash2(x0, y0)
    val b = hash2(x0 + 1, y0)
    val c = hash2(x0, y0 + 1)
    val d = hash2(x0 + 1, y0 + 1)
    return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy
}

private fun fbm(x: Double, y: Double): Double {
    var value = 0.0
    var amp = 0.5
    var freq = 1.0
    repeat(4) {
        value += amp * noise(x * freq, y * freq)
        freq *= 2.03
        amp *= 0.5
    }
    return value
}
