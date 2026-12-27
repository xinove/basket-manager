package es.patio.basket.pixel

import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.CRC32
import java.util.zip.Deflater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelArtTest {
    @Test
    fun el_mismo_id_genera_el_mismo_retrato() {
        val team = TeamPalettes.of("patio-sur")
        val first = playerPortrait("patio-sur-base-0", team)
        val second = playerPortrait("patio-sur-base-0", team)
        assertTrue(first.pixels.contentEquals(second.pixels))
        assertEquals(64, first.width)
        assertEquals(64, first.height)
    }

    @Test
    fun otro_jugador_cambia_el_retrato() {
        val team = TeamPalettes.of("patio-sur")
        val one = playerPortrait("patio-sur-base-0", team)
        val other = playerPortrait("patio-sur-pivot-1", team)
        assertFalse(one.pixels.contentEquals(other.pixels))
    }

    @Test
    fun la_camiseta_del_club_esta_en_el_retrato() {
        val team = TeamPalettes.of("c-0-3")
        val portrait = playerPortrait("c-0-3-alero-0", team)
        val jerseyPixels = portrait.pixels.count { it == team.jersey }
        assertTrue("pixeles de camiseta=$jerseyPixels", jerseyPixels >= 140)
        val opaque = portrait.pixels.count { (it ushr 24) != 0 }
        assertTrue(opaque in 700..3800)
    }

    @Test
    fun el_escudo_depende_del_club_y_usa_sus_colores() {
        val crest = clubCrest("patio-sur")
        assertTrue(crest.pixels.contentEquals(clubCrest("patio-sur").pixels))
        assertFalse(crest.pixels.contentEquals(clubCrest("c-1-2").pixels))
        val team = TeamPalettes.of("patio-sur")
        assertTrue(crest.pixels.any { it == team.jersey })
        assertTrue(crest.pixels.any { it == team.trim })
    }

    @Test
    fun los_iconos_de_navegacion_son_cuadrados() {
        listOf(navInicio(), navPlantilla(), navLiga(), navMercado()).forEach { icon ->
            assertEquals(16, icon.width)
            assertEquals(16, icon.height)
            assertTrue(icon.pixels.any { it == PIXEL_MARK || it == PIXEL_ACCENT })
        }
    }

    @Test
    fun exporta_muestrario_y_el_icono_del_lanzador() {
        val directory = File("build/sprites").apply { mkdirs() }
        val portraits = listOf(
            "patio-sur-base-0",
            "patio-sur-base-1",
            "patio-sur-escolta-0",
            "patio-sur-alero-0",
            "patio-sur-ala_pivot-0",
            "patio-sur-pivot-0",
            "c-0-1-base-0",
            "c-1-4-pivot-1",
        ).map { id ->
            val clubId = id.substringBeforeLast("-").substringBeforeLast("-")
            playerPortrait(id, TeamPalettes.of(clubId))
        }
        val sheet = spriteSheet(portraits, 8)
        writePng(File(directory, "plantilla.png"), sheet)
        val crests = listOf("patio-sur", "c-0-0", "c-0-3", "c-1-1", "c-2-4", "c-2-6").map { clubCrest(it) }
        writePng(File(directory, "escudos.png"), spriteSheet(crests, 6))
        writePng(File(directory, "balon.png"), scaleNearest(pixelBasketball(), 8))
        writePng(File(directory, "puesto.png"), scaleNearest(closedShop(), 4))
        val icons = listOf(navInicio(), navPlantilla(), navLiga(), navMercado()).map { icon ->
            icon.tintMarks(argb(244, 231, 200), argb(255, 138, 31))
        }
        writePng(File(directory, "iconos.png"), spriteSheet(icons, 12))
        val facilities = listOf("pabellon", "vestuarios", "gimnasio", "cantera", "medico", "tienda", "ojeadores").map { facilityIcon(it) }
        facilities.forEach { icon -> assertTrue(icon.pixels.any { pixel -> pixel != 0 }) }
        writePng(File(directory, "instalaciones.png"), spriteSheet(facilities, 10))
        val icon = centered(scaleNearest(launcherHoop(), 6), 432, 432)
        writePng(File(directory, "ic_launcher_foreground.png"), icon)
        assertTrue(icon.pixels.any { (it ushr 24) != 0 })
    }
}

private fun spriteSheet(grids: List<PixelGrid>, scale: Int): PixelGrid {
    val cell = grids.maxOf { it.width } * scale + 8
    val columns = minOf(4, grids.size)
    val rows = (grids.size + columns - 1) / columns
    val canvas = PixelCanvas(columns * cell, rows * cell)
    val wood = argb(22, 48, 32)
    canvas.fill(0, 0, canvas.width, canvas.height, wood)
    grids.forEachIndexed { index, grid ->
        val scaled = scaleNearest(grid, scale)
        val column = index % columns
        val row = index / columns
        blit(canvas, scaled, column * cell + 4, row * cell + 4)
    }
    return canvas.toGrid()
}

private fun scaleNearest(grid: PixelGrid, scale: Int): PixelGrid {
    val canvas = PixelCanvas(grid.width * scale, grid.height * scale)
    for (y in 0 until grid.height) {
        for (x in 0 until grid.width) {
            canvas.fill(x * scale, y * scale, scale, scale, grid.at(x, y))
        }
    }
    return canvas.toGrid()
}

private fun centered(grid: PixelGrid, width: Int, height: Int): PixelGrid {
    val canvas = PixelCanvas(width, height)
    blit(canvas, grid, (width - grid.width) / 2, (height - grid.height) / 2)
    return canvas.toGrid()
}

private fun blit(destination: PixelCanvas, source: PixelGrid, left: Int, top: Int) {
    for (y in 0 until source.height) {
        for (x in 0 until source.width) {
            val color = source.at(x, y)
            if ((color ushr 24) != 0) destination.plot(left + x, top + y, color)
        }
    }
}

private fun writePng(file: File, grid: PixelGrid) {
    val width = grid.width
    val height = grid.height
    val raw = ByteArray((width * 4 + 1) * height)
    var offset = 0
    for (y in 0 until height) {
        raw[offset++] = 0
        for (x in 0 until width) {
            val color = grid.at(x, y)
            raw[offset++] = ((color ushr 16) and 0xFF).toByte()
            raw[offset++] = ((color ushr 8) and 0xFF).toByte()
            raw[offset++] = (color and 0xFF).toByte()
            raw[offset++] = ((color ushr 24) and 0xFF).toByte()
        }
    }
    val compressed = ByteArrayOutputStream()
    val deflater = Deflater(Deflater.BEST_SPEED)
    deflater.setInput(raw)
    deflater.finish()
    val buffer = ByteArray(8192)
    while (!deflater.finished()) {
        val count = deflater.deflate(buffer)
        compressed.write(buffer, 0, count)
    }
    deflater.end()
    val pngData = compressed.toByteArray()
    file.parentFile?.mkdirs()
    file.outputStream().use { output ->
        output.write(byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10))
        writeChunk(output, "IHDR", byteArrayOf(
            (width shr 24).toByte(), (width shr 16).toByte(), (width shr 8).toByte(), width.toByte(),
            (height shr 24).toByte(), (height shr 16).toByte(), (height shr 8).toByte(), height.toByte(),
            8, 6, 0, 0, 0,
        ))
        writeChunk(output, "IDAT", pngData)
        writeChunk(output, "IEND", byteArrayOf())
    }
}

private fun writeChunk(output: java.io.OutputStream, type: String, data: ByteArray) {
    val length = data.size
    output.write(byteArrayOf((length shr 24).toByte(), (length shr 16).toByte(), (length shr 8).toByte(), length.toByte()))
    val typeBytes = type.toByteArray(Charsets.US_ASCII)
    output.write(typeBytes)
    output.write(data)
    val crc = CRC32()
    crc.update(typeBytes)
    crc.update(data)
    val value = crc.value.toInt()
    output.write(byteArrayOf((value shr 24).toByte(), (value shr 16).toByte(), (value shr 8).toByte(), value.toByte()))
}
