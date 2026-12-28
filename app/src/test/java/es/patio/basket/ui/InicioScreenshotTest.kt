package es.patio.basket.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import es.patio.basket.MainActivity
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w411dp-h914dp-420dpi")
class InicioTallScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun inicio() = shoot("inicio-1080x2400")

    @Test
    fun plantilla() = rule.capturePlantilla("plantilla-1080x2400")

    private fun shoot(name: String) {
        freshGame(rule)
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty() ||
                rule.onAllNodesWithText("Quinteto", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        if (rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty()) {
            rule.onNodeWithText("Saltar").performClick()
        }
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Quinteto", substring = true).fetchSemanticsNodes().isNotEmpty() &&
                rule.onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isEmpty()
        }
        rule.dismissBallNotice()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        write(name, bitmap)
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class InicioSmallScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun inicio() {
        freshGame(rule)
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty() ||
                rule.onAllNodesWithText("Quinteto", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        if (rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty()) {
            rule.onNodeWithText("Saltar").performClick()
        }
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Quinteto", substring = true).fetchSemanticsNodes().isNotEmpty() &&
                rule.onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isEmpty()
        }
        rule.dismissBallNotice()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        write("inicio-720x1280", bitmap)
        rule.onNodeWithText("JUGAR JORNADA", substring = true).performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isNotEmpty()
        }
        write("resultado-720x1280", rule.onRoot().captureToImage().asAndroidBitmap())
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class PlantillaSmallScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun plantilla() {
        rule.capturePlantilla("plantilla-720x1280")
    }
}

private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.capturePlantilla(name: String) {
    enterGame(this)
    waitUntil(timeoutMillis = 8_000) {
        onAllNodesWithText("Plantilla").fetchSemanticsNodes().isNotEmpty() ||
            onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isNotEmpty()
    }
    if (onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithText("CONTINUAR").performClick()
    }
    waitUntil(timeoutMillis = 8_000) {
        onAllNodesWithText("Plantilla").fetchSemanticsNodes().isNotEmpty()
    }
    onNodeWithText("Plantilla").performClick()
    waitUntil(timeoutMillis = 8_000) {
        onAllNodesWithText("BASES").fetchSemanticsNodes().isNotEmpty()
    }
    dismissBallNotice()
    write(name, onRoot().captureToImage().asAndroidBitmap())
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w411dp-h914dp-420dpi")
class ResultadoScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun resultado() {
        enterGame(rule)
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("JUGAR JORNADA", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("JUGAR JORNADA", substring = true).performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isNotEmpty()
        }
        write("resultado-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class ShellSmallScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun comienzo() {
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("PATIO BASKET").fetchSemanticsNodes().isNotEmpty()
        }
        write("comienzo-720x1280", rule.onRoot().captureToImage().asAndroidBitmap())
    }

    @Test
    fun balones() {
        freshGame(rule)
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty() ||
                rule.onAllNodesWithText("Balones").fetchSemanticsNodes().isNotEmpty()
        }
        if (rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty()) {
            rule.onNodeWithText("Saltar").performClick()
        }
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Balones").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Balones").performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Balón con parche").fetchSemanticsNodes().isNotEmpty()
        }
        write("balones-720x1280", rule.onRoot().captureToImage().asAndroidBitmap())
        rule.onNodeWithText("Ligas").performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Liga Autonómica").fetchSemanticsNodes().isNotEmpty() &&
                rule.onAllNodesWithText("Balón con parche").fetchSemanticsNodes().isEmpty()
        }
        write("balones-ligas-720x1280", rule.onRoot().captureToImage().asAndroidBitmap())
        rule.onNodeWithText("Todos").performClick()
        rule.onNodeWithContentDescription("Fin de la colección").performScrollTo()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Llega a la Liga Magna").fetchSemanticsNodes().isNotEmpty()
        }
        write("balones-liga-720x1280", rule.onRoot().captureToImage().asAndroidBitmap())
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w411dp-h914dp-420dpi")
class ShellScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun balones() {
        freshGame(rule)
        rule.onNodeWithText("Saltar").performClick()
        rule.onNodeWithText("Balones").performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Balón con parche").fetchSemanticsNodes().isNotEmpty()
        }
        write("balones-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
        rule.onNodeWithText("Ligas").performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Liga Autonómica").fetchSemanticsNodes().isNotEmpty() &&
                rule.onAllNodesWithText("Balón con parche").fetchSemanticsNodes().isEmpty()
        }
        write("balones-ligas-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
        rule.onNodeWithText("Todos").performClick()
        rule.onNodeWithContentDescription("Fin de la colección").performScrollTo()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Llega a la Liga Magna").fetchSemanticsNodes().isNotEmpty()
        }
        write("balones-liga-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
    }

    @Test
    fun comienzo() {
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("PATIO BASKET").fetchSemanticsNodes().isNotEmpty()
        }
        write("comienzo-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
    }

    @Test
    fun tutorial() {
        freshGame(rule)
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Siguiente").fetchSemanticsNodes().isNotEmpty()
        }
        write("tutorial-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
    }

    @Test
    fun candado() {
        freshGame(rule)
        rule.onNodeWithText("Saltar").performClick()
        rule.onNodeWithText("Mercado").performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Nivel 3").fetchSemanticsNodes().isNotEmpty()
        }
        write("candado-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
    }

    @Test
    fun desbloqueo() {
        freshGame(rule)
        rule.onNodeWithText("Saltar").performClick()
        rule.onNodeWithText("JUGAR JORNADA", substring = true).performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("CONTINUAR").performClick()
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Nuevo:", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        write("desbloqueo-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
    }

    @Test
    fun evento() {
        freshGame(rule)
        rule.onNodeWithText("Saltar").performClick()
        repeat(6) {
            if (rule.onAllNodesWithText("Aviso:", substring = true).fetchSemanticsNodes().isNotEmpty()) return@repeat
            rule.waitUntil(timeoutMillis = 8_000) {
                rule.onAllNodesWithText("JUGAR JORNADA", substring = true).fetchSemanticsNodes().isNotEmpty() ||
                    rule.onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isNotEmpty() ||
                    rule.onAllNodesWithText("Aviso:", substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            if (rule.onAllNodesWithText("Aviso:", substring = true).fetchSemanticsNodes().isNotEmpty()) return@repeat
            if (rule.onAllNodesWithText("JUGAR JORNADA", substring = true).fetchSemanticsNodes().isNotEmpty()) {
                rule.onNodeWithText("JUGAR JORNADA", substring = true).performClick()
            }
            rule.waitUntil(timeoutMillis = 8_000) {
                rule.onAllNodesWithText("CONTINUAR").fetchSemanticsNodes().isNotEmpty()
            }
            rule.onNodeWithText("CONTINUAR").performClick()
            rule.waitUntil(timeoutMillis = 8_000) {
                rule.onAllNodesWithText("Aviso:", substring = true).fetchSemanticsNodes().isNotEmpty() ||
                    rule.onAllNodesWithText("Nuevo:", substring = true).fetchSemanticsNodes().isNotEmpty() ||
                    rule.onAllNodesWithText("JUGAR JORNADA", substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            if (rule.onAllNodesWithText("Nuevo:", substring = true).fetchSemanticsNodes().isNotEmpty()) {
                rule.onNodeWithText("Ahora no").performClick()
            }
        }
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Aviso:", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        write("evento-1080x2400", rule.onRoot().captureToImage().asAndroidBitmap())
    }
}

private fun freshGame(rule: androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>) {
    rule.waitUntil(timeoutMillis = 8_000) {
        rule.onAllNodesWithText("Nueva partida").fetchSemanticsNodes().isNotEmpty()
    }
    rule.onNodeWithText("Nueva partida").performClick()
    rule.waitUntil(timeoutMillis = 8_000) {
        rule.onAllNodesWithText("Sí").fetchSemanticsNodes().isNotEmpty()
    }
    rule.onNodeWithText("Sí").performClick()
    rule.waitUntil(timeoutMillis = 8_000) {
        rule.onAllNodesWithText("Empezar").fetchSemanticsNodes().isNotEmpty()
    }
    rule.onNodeWithText("Empezar").performScrollTo().performClick()
}

private fun enterGame(rule: androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>) {
    rule.waitUntil(timeoutMillis = 8_000) {
        rule.onAllNodesWithText("Continuar").fetchSemanticsNodes().isNotEmpty()
    }
    rule.onNodeWithText("Continuar").performClick()
    rule.waitUntil(timeoutMillis = 8_000) {
        rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty() ||
            rule.onAllNodesWithText("Quinteto", substring = true).fetchSemanticsNodes().isNotEmpty()
    }
    if (rule.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty()) {
        rule.onNodeWithText("Saltar").performClick()
    }
}

private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.dismissBallNotice() {
    val grouped = onAllNodesWithText("Nuevos balones").fetchSemanticsNodes().isNotEmpty()
    val single = onAllNodesWithText("Nuevo balón", substring = true).fetchSemanticsNodes().isNotEmpty()
    if (!grouped && !single) return
    if (onAllNodesWithText("Seguir").fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithText("Seguir").performClick()
    } else if (onAllNodesWithText("Seguir con el actual").fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithText("Seguir con el actual").performClick()
    }
}

private fun write(name: String, bitmap: Bitmap) {
    listOf(File("/opt/cursor/artifacts"), File("build/screenshots")).forEach { directory ->
        directory.mkdirs()
        File(directory, "$name.png").outputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }
}
