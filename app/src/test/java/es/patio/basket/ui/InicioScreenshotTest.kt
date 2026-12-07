package es.patio.basket.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Quinteto", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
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
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Quinteto", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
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
        rule.waitUntil(timeoutMillis = 8_000) {
            rule.onAllNodesWithText("Plantilla").fetchSemanticsNodes().isNotEmpty()
        }
        rule.capturePlantilla("plantilla-720x1280")
    }
}

private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.capturePlantilla(name: String) {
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

private fun write(name: String, bitmap: Bitmap) {
    listOf(File("/opt/cursor/artifacts"), File("build/screenshots")).forEach { directory ->
        directory.mkdirs()
        File(directory, "$name.png").outputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }
}
