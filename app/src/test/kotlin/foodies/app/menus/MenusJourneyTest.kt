package foodies.app.menus

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import foodies.app.sampleWeight
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import foodies.domain.profile.AppMode
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2400dp-xhdpi")
class MenusJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)

    private fun openMenus() {
        app.startWith(sampleProfile)
        app.tap("Menús")
        app.sees("Todos (290)")
    }

    private fun openMenu(name: String) {
        app.write("Buscar menú", name)
        app.tap(name)
        app.sees("Por ración")
    }

    @Test
    fun `FOOD-S-03 AC-16-1 saves a meal as a menu and uses it again`() {
        app.startWith(sampleProfile)
        app.addFood("Arroz redondo", "100")
        app.doesNotSee("Guardar como menú")
        app.addFood("Aceite de oliva", "10")
        app.tap("Guardar como menú")
        app.write("Nombre", "Arroz de casa")
        app.tap("Guardar")
        app.sees("Por ración")
        app.sees("439 kcal")
        app.tap("Volver")
        app.tap("Míos (1)")
        app.tap("Arroz de casa")
        app.tap("Añadir al diario")
        app.write("Cantidad", "1,5")
        app.sees("658 kcal")
        app.tap("Guardar")
        app.doesNotSee("Otro alimento")
        app.tap("Hoy")
        app.sees("Arroz de casa")
    }

    @Test
    fun `AC-31-1 AC-31-2 AC-34-2 shows a menu for several people`() {
        openMenus()
        openMenu("Macarrones con atún y tomate")
        app.sees("90 g")
        app.sees("La clasificación por dieta no sirve para alergias", substring = true)
        app.tap("Una ración más")
        app.sees("2 raciones")
        app.sees("180 g")
        app.sees("Total")
        app.tap("Una ración menos")
        app.sees("1 ración")
        app.tap("Añadir al diario")
        app.tap("Otro alimento")
        app.write("Buscar alimento", "Quinoto")
        app.tap("Crear «Quinoto»")
        app.sees("Crear alimento")
    }

    @Test
    fun `AC-33-2 AC-33-3 combines the filters`() {
        val goal = Goal(sampleWeight.date, GoalChoice.Maintenance, 200, Macros(10, 20, 5))
        app.startWith(sampleProfile, sampleWeight, goal)
        app.tap("Menús")
        app.tap("Filtros")
        listOf("Desayuno", "Vegetariano", "Hasta 10 min", "Hasta 300").forEach(app::tapInSheet)
        app.tap("Cabe en lo que queda hoy: 200 kcal")
        app.tap("Ver", substring = true)
        app.sees("Filtros (5)")
        app.tap("Filtros (5)")
        app.tap("Hasta 300")
        app.tap("Quitar filtros")
        app.tap("Ver 290 menús")
        app.write("Buscar menú", "zzz")
        app.sees("No hay ningún menú con esos filtros.")
        app.tap("Míos (0)")
        app.sees("Todos (0)")
    }

    @Test
    fun `AC-33-4 AC-33-5 AC-54-3 finds meatless menus for both diets`() {
        openMenus()
        app.tap("Filtros")
        app.sees("«Bajo en FODMAP» es una orientación", substring = true)
        listOf("Sin carne", "Bajo en FODMAP", "Para déficit").forEach(app::tapInSheet)
        app.tap("Ver", substring = true)
        app.sees("Filtros (3)")
        openMenu("Merluza con acelgas y patata")
        app.sees("30 min · Con pescado · Comida · Cena · Bajo en FODMAP · Para déficit")
        app.sees("Esta dieta se sigue con un médico o dietista", substring = true)
    }

    @Test
    fun `AC-32-1 AC-32-2 customizes, edits, duplicates and deletes`() {
        openMenus()
        openMenu("Pollo al limón")
        app.tap("Crear mi versión")
        app.sees("Pechuga de pollo")
        app.write("Nombre", "")
        app.write("Minutos", "0")
        app.tap("Guardar")
        app.sees("Escribe un nombre para el menú.")
        app.write("Nombre", "Pollo de casa")
        app.write("Minutos", "")
        app.tap("Cena")
        app.tap("Quitar Miel")
        app.tap("Añadir ingrediente")
        app.tap("Cerrar")
        app.tap("Añadir ingrediente")
        app.write("Buscar alimento", "Quinoa")
        app.tap("Quinoa")
        app.write("Quinoa", "20")
        app.write("Preparación, un paso por línea", "")
        app.tap("Guardar")
        app.sees("Con carne · Comida")
        app.tap("Editar menú")
        app.tap("Volver")
        app.tap("Duplicar menú")
        app.write("Nombre", "Pollo doble")
        app.tap("Guardar")
        app.sees("Pollo doble")
        app.tap("Borrar menú")
        app.tap("Borrar")
        app.write("Buscar menú", "Pollo de casa")
        app.sees("Todos (1)")
        app.write("Buscar menú", "Pollo doble")
        app.sees("Todos (0)")
    }

    @Test
    fun `FOOD-S-09 AC-18-1 editing an own menu keeps the diary`() {
        openMenus()
        openMenu("Pollo al limón")
        app.tap("Crear mi versión")
        app.write("Nombre", "Pollo de casa")
        app.tap("Guardar")
        app.tap("Añadir al diario")
        app.tapInSheet("Guardar")
        app.doesNotSee("Otro alimento")
        app.tap("Editar menú")
        app.write("Pechuga de pollo", "300")
        app.tap("Guardar")
        app.sees("710 kcal")
        app.tap("Hoy")
        app.sees("518 kcal", substring = true)
        app.doesNotSee("710 kcal", substring = true)
    }

    @Test
    fun `FOOD-S-08 AC-33-6 only meals has menus without a diary`() {
        app.startWith(sampleProfile.copy(mode = AppMode.MEALS))
        app.tap("Filtros")
        app.sees("Bajo en FODMAP")
        app.doesNotSee("Para déficit")
        app.doesNotSee("Para superávit")
        app.tap("Ver 290 menús")
        openMenu("Merluza con acelgas y patata")
        app.doesNotSee("Añadir al diario")
        app.sees("30 min · Con pescado · Comida · Cena · Bajo en FODMAP")
    }
}
