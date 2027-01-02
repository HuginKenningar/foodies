package foodies.app.home

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MINIMUM_MARGIN_DP = 8

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w400dp-h2400dp-xhdpi")
class DishesJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)

    private fun addMember(name: String, diet: String) {
        app.tap("Añadir persona")
        app.write("Nombre", name)
        app.tap(diet)
        app.tap("Lunes, cena")
        app.tap("Guardar")
        app.sees(name)
        app.doesNotSee("Nombre")
    }

    private fun openTodayLunch() {
        app.tap("Semana")
        app.tapBelow("Hoy", "Comida")
        app.sees("Hoy, comida")
    }

    @Test
    fun `FOOD-S-12 AC-59-1 AC-59-3 AC-59-4 AC-59-7 AC-61-1 AC-61-3 cooks two dishes for the same meal`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        app.tap("Familia")
        addMember("Ana", "Come de todo")
        addMember("Eva", "Pescado, sin carne")
        openTodayLunch()
        chooseDish("Elegir plato", "Pollo al horno con patata")
        app.sees("No encaja con la dieta de Eva.")
        chooseDish("Añadir otro plato", "Merluza con acelgas")
        app.doesNotSee("No encaja con la dieta de Eva.")
        app.sees("1 ración")
        app.tap("Un invitado más")
        app.sees("2 raciones")
        app.tap("Un invitado más")
        app.sees("3 raciones")
        app.tap("Un invitado más para Merluza", substring = true)
        app.doesNotSee("3 raciones")
        app.tapInSheet("Ana")
        app.sees("3 raciones")
        app.tap("Más ración para Ana", substring = true)
        app.sees("Ana: 1,25 raciones · ", substring = true)
        app.sees("3,25 raciones")
        app.tap("Menos ración para Cada invitado", substring = true)
        app.sees("Cada invitado: 0,75 raciones · ", substring = true)
        app.tap("Ya está cocinado")
        app.doesNotSee("Más ración para Ana", substring = true)
        app.tap("Añadir mi ración al diario")
        app.sees("Tu ración ya está en el diario.")
        app.tap("Cerrar")
        app.sees(" · Merluza", substring = true)
    }

    private fun chooseDish(button: String, dish: String) {
        app.tap(button)
        app.write("Buscar menú", dish)
        app.tap(dish, substring = true)
        app.doesNotSee("Buscar menú")
    }

    @Test
    fun `AC-59-5 cooks several dishes without a family`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        openTodayLunch()
        chooseDish("Elegir plato", "Pollo al horno con patata")
        chooseDish("Añadir otro plato", "Merluza con acelgas")
        app.doesNotSee("Toca a quien coma este plato.")
        app.sees("1 ración")
    }

    @Test
    fun `AC-49-4 keeps a margin between the sections and their content`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        listOf("Semana", "Compra", "Despensa", "Cocinar", "Familia").forEach { section ->
            app.tap(section)
            compose.waitForIdle()
            val chip = compose.onAllNodes(hasText(section) and hasClickAction()).onFirst().fetchSemanticsNode()
            val content = compose.onAllNodes(hasScrollToIndexAction()).onFirst().fetchSemanticsNode()
            val margin = (content.boundsInRoot.top - chip.boundsInRoot.bottom) / compose.density.density
            assertTrue(margin >= MINIMUM_MARGIN_DP, "$section: $margin")
        }
    }
}
