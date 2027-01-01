package foodies.app.profile

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import kotlin.test.BeforeTest
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp-xhdpi")
class FoodsJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)

    @BeforeTest
    fun start() = app.startWith(sampleProfile)

    private fun openFoods() {
        app.tap("Perfil")
        app.tap("Alimentos y precios")
    }

    private fun fillNutrition() {
        app.write("Calorías", "120")
        app.write("Proteínas", "4")
        app.write("Hidratos", "20,5")
        app.write("Grasas", "2")
    }

    @Test
    fun `AC-15-3 creates the food that the search did not find`() {
        app.tap("Añadir a Cena")
        app.write("Buscar alimento", "Quinoto de prueba")
        app.tap("Crear «Quinoto de prueba»")
        fillNutrition()
        app.tap("Guardar")
        app.tap("Por 100 g", substring = true)
        app.tap("Guardar")
        app.doesNotSee("Añadir alimento")
        app.sees("Quinoto de prueba")
    }

    @Test
    fun `AC-28-1 AC-28-2 points at the wrong fields`() {
        openFoods()
        app.tap("Crear alimento")
        app.tap("Guardar")
        app.sees("Falta este dato.")
        app.write("Nombre", "Pan de casa")
        fillNutrition()
        app.write("Hidratos", "99")
        app.sees("no pueden sumar más de 100 g", substring = true)
        app.write("Hidratos", "x")
        app.sees("Escribe un número válido.")
    }

    @Test
    fun `AC-28-3 creates edits and deletes an own food without price`() {
        openFoods()
        app.tap("Crear alimento")
        app.write("Nombre", "Zumo de casa")
        app.tap("Por 100 ml")
        fillNutrition()
        app.tap("Bebidas")
        app.tap("Nevera")
        app.tap("Guardar")
        app.tap("Solo los míos")
        app.sees("Propio · Sin precio")
        app.tap("Zumo de casa")
        app.sees("Editar alimento")
        app.tap("Borrar alimento")
        app.sees("¿Borrar Zumo de casa?")
        app.tap("Cerrar")
        app.tap("Borrar alimento")
        app.tap("Borrar")
        app.sees("Alimentos y precios")
        app.doesNotSee("Zumo de casa")
    }

    @Test
    fun `AC-29-1 changes a price and restores the reference`() {
        openFoods()
        app.write("Buscar alimento", "Arroz redondo")
        app.tap("Arroz redondo")
        app.write("Precio", "x")
        app.sees("Escribe un precio válido.")
        app.write("Precio", "9,87")
        app.tap("Guardar")
        app.sees("9,87 €/kg")
        app.tap("9,87 €/kg")
        app.tap("Restablecer")
        app.doesNotSee("9,87 €/kg")
        app.tap("Volver")
        app.sees("Crea alimentos propios", substring = true)
    }

    @Test
    fun `keeps an own food while a menu uses it`() {
        openFoods()
        app.tap("Crear alimento")
        app.write("Nombre", "Pan de casa")
        fillNutrition()
        app.tap("Guardar")
        app.sees("Alimentos y precios")
        app.tap("Menús")
        app.tap("Crear menú")
        app.write("Nombre", "Tostada de casa")
        app.tap("Añadir ingrediente")
        app.write("Buscar alimento", "Pan de casa")
        app.tap("Pan de casa")
        app.write("Pan de casa", "50")
        app.tap("Guardar")
        app.sees("Por ración")
        openFoods()
        app.write("Buscar alimento", "Pan de casa")
        app.tap("Pan de casa")
        app.tap("Borrar alimento")
        app.tap("Borrar")
        app.sees("Este alimento está en un menú tuyo", substring = true)
    }
}
