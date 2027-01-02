package foodies.app

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.IntSize
import foodies.data.sync.FakeKeystore
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

private const val MINIMUM_TOUCH_DP = 48

private data class Visit(val tab: String, val section: String? = null, val exit: String? = null)

private class LargeText : ExternalResource() {
    override fun before() = RuntimeEnvironment.setFontScale(2f)
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w360dp-h3000dp-xhdpi")
class AccessibilityTest {
    @get:Rule(order = 0)
    val fontScale: ExternalResource = LargeText()

    @get:Rule(order = 1)
    val keystore = FakeKeystore()

    @get:Rule(order = 2)
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)
    private val problems = mutableListOf<String>()

    private val visits = listOf(
        Visit("Hoy", "Añadir a Comida", exit = "Cerrar"),
        Visit("Hoy", "Apuntar peso", exit = "Cerrar"),
        Visit("Hoy", "Añadir ejercicio", exit = "Cerrar"),
        Visit("Menús", "Crear menú", exit = "Volver"),
        Visit("Menús", "Filtros", exit = "Cerrar"),
        Visit("Casa", "Compra"),
        Visit("Casa", "Despensa"),
        Visit("Casa", "Escanear un producto", exit = "Cerrar"),
        Visit("Casa", "Droguería y perfumería"),
        Visit("Casa", "Cocinar"),
        Visit("Casa", "Familia"),
        Visit("Casa", "Crear familia"),
        Visit("Casa", "Unir otro móvil", exit = "Cerrar"),
        Visit("Progreso"),
        Visit("Perfil", "Crear objetivo", exit = "Volver"),
        Visit("Perfil", "Tus datos", exit = "Volver"),
        Visit("Perfil", "Alimentos y precios", exit = "Volver"),
        Visit("Perfil", "Guardar una copia", exit = "Cerrar"),
    )

    @Before
    fun start() = app.startWith(sampleProfile, sampleWeight)

    private fun review(place: String) {
        compose.waitForIdle()
        compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach { node ->
            val minimum = MINIMUM_TOUCH_DP * compose.density.density - 1
            val touch = node.touchBoundsInRoot
            if (touch.width < minimum || touch.height < minimum) problems += "$place: small ${node.label()}"
            if (node.label().isBlank()) problems += "$place: no label at ${node.boundsInRoot}"
        }
        val texts = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
        compose.onAllNodes(texts, useUnmergedTree = true).fetchSemanticsNodes().filter { it.isCut() }.forEach {
            problems += "$place: cut ${it.label()}"
        }
    }

    private fun SemanticsNode.isCut(): Boolean {
        val layouts = mutableListOf<TextLayoutResult>()
        val hasLayout = config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts) == true
        return hasLayout && layouts.any { it.isCut(size) }
    }

    private fun TextLayoutResult.isCut(space: IntSize): Boolean {
        val lines = 0 until lineCount
        return multiParagraph.height > space.height + 1 || lines.any(::isLineEllipsized) || lines.any { breaksWord(it) } ||
            lines.any { getLineRight(it) - getLineLeft(it) > space.width + 1 }
    }

    private fun TextLayoutResult.breaksWord(line: Int): Boolean {
        val text = layoutInput.text
        val end = getLineEnd(line)
        return end in 1 until text.length && text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()
    }

    private fun SemanticsNode.label(): String =
        config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text } +
            config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()

    @Test
    fun `AC-49-1 AC-49-2 AC-49-3 every screen keeps its texts and controls with large text`() {
        var tab = ""
        visits.forEach { visit ->
            if (visit.tab != tab) {
                tab = visit.tab
                app.tap(tab)
                review(tab)
            }
            visit.section?.let {
                app.tap(it)
                review(it)
            }
            visit.exit?.let { app.tap(it) }
        }
        assertEquals(emptyList(), problems.distinct())
    }
}
