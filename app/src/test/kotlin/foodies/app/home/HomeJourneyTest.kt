package foodies.app.home

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.FoodiesApplication
import foodies.app.MainActivity
import foodies.app.sampleProfile
import foodies.domain.food.Amount
import foodies.domain.food.FoodId
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.profile.AppMode
import foodies.domain.profile.Profile
import java.time.LocalDate
import kotlin.test.Test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w400dp-h2400dp-xhdpi")
class HomeJourneyTest {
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

    private fun addToPantry(food: String, amount: String) {
        app.tap("Añadir a la despensa")
        app.write("Buscar alimento", food)
        app.tap(food)
        app.write("Cantidad", amount)
        app.tap("Guardar")
        app.doesNotSee("Cantidad")
        app.sees(food)
    }

    private fun openTodayLunch() {
        app.tap("Semana")
        app.tap("Comida", substring = true)
        app.sees("Hoy, comida")
    }

    @Test
    fun `FOOD-S-07 AC-37-1 AC-37-3 AC-38-1 AC-42-1 plans cooks and records the own ration`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        app.tap("Familia")
        addMember("Ana", "Come de todo")
        addMember("Eva", "Vegano")
        app.tap("Despensa")
        addToPantry("Arroz redondo", "60")
        openTodayLunch()
        app.tap("Elegir plato")
        app.write("Buscar menú", "pollo")
        app.tap("pollo", substring = true)
        app.sees("No encaja con la dieta de Eva.")
        app.tap("Un invitado más")
        app.sees("3 raciones")
        app.tap("Eva")
        app.doesNotSee("No encaja con la dieta de Eva.")
        app.sees("2 raciones")
        app.tap("Cerrar")
        app.tap("Falta para la semana")
        app.sees("Ocultar lista")
        app.tap("Comida: ", substring = true)
        app.tap("Ya está cocinado")
        app.tap("Añadir mi ración al diario")
        app.sees("Tu ración ya está en el diario.")
        app.tap("Ya está cocinado")
        app.tap("Quitar plato")
        app.tap("Cerrar")
        app.sees("No falta nada para los platos elegidos.")
        app.tap("Hoy")
        app.sees("kcal", substring = true)
    }

    @Test
    fun `AC-35-1 AC-36-1 keeps the pantry and suggests what to cook`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        app.tap("Despensa")
        app.sees("Aquí verás lo que tienes en casa", substring = true)
        addToPantry("Arroz redondo", "500")
        app.tap("Arroz redondo")
        app.tap("Congelador")
        app.tap("Caduca", substring = true)
        app.tap("Elegir")
        app.tap("Guardar")
        app.sees("Caduca hoy · Congelador")
        app.tap("Cocinar")
        app.tap("Una ración más")
        app.sees("2 raciones")
        app.tap("Falta:", substring = true)
        app.tap("Volver")
        app.tap("Despensa")
        app.tap("Arroz redondo")
        app.tap("Borrar")
        app.sees("Aquí verás lo que tienes en casa", substring = true)
    }

    @Test
    fun `AC-35-1 tells when each food expires`() {
        app.startWith(sampleProfile)
        val today = LocalDate.now()
        runBlocking {
            val container = (compose.activity.application as FoodiesApplication).container
            val rice = container.foods.foods.mapNotNull { foods -> foods.find { it.id == FoodId("arroz-largo") } }.first()
            listOf(-1L, 0L, 2L, 30L).forEach {
                container.pantry.save(PantryItem(NEW_ITEM_ID, rice, Amount.ofGrams(10.0), expiresOn = today.plusDays(it)))
            }
            container.pantry.save(PantryItem(NEW_ITEM_ID, rice, Amount(0)))
        }
        app.tap("Casa")
        app.tap("Despensa")
        listOf("Caducó:", "Caduca hoy", "Caduca en 2 días", "Caduca el", "Se ha acabado").forEach {
            app.sees(it, substring = true)
        }
    }

    @Test
    fun `FOOD-S-08 AC-01-2 AC-42-2 uses the house without a diet`() {
        app.startWith(Profile(AppMode.MEALS))
        app.tap("Casa")
        app.tap("Semana siguiente")
        app.tap("Semana anterior")
        openTodayLunch()
        app.tap("Elegir plato")
        app.tap("min", substring = true)
        app.tap("Ya está cocinado")
        app.doesNotSee("Añadir mi ración al diario")
        app.tap("Cerrar")
        app.sees("Cocinado. Nadie come en casa")
        app.tap("Familia")
        addMember("Leo", "Come de todo")
        app.tap("Leo")
        app.tap("Quitar persona")
        app.tap("Borrar")
        app.doesNotSee("Leo")
    }

    @Test
    fun `AC-01-3 hides calories macros and weight in every screen`() {
        app.startWith(Profile(AppMode.MEALS))
        seesNoNutrition()
        app.tap("Filtros")
        app.sees("Dieta")
        seesNoNutrition()
        app.tap("Cerrar")
        app.tap("min", substring = true)
        app.sees("Ingredientes")
        seesNoNutrition()
        app.tap("Crear mi versión")
        app.tap("Añadir ingrediente")
        app.write("Buscar alimento", "Arroz redondo")
        app.tap("Arroz redondo")
        seesNoNutrition()
        app.tap("Perfil")
        seesNoNutrition()
        app.tap("Alimentos y precios")
        app.write("Buscar alimento", "Arroz redondo")
        seesNoNutrition()
        app.tap("Crear alimento")
        app.write("Nombre", "Zumo de casa")
        seesNoNutrition()
        app.tap("Guardar")
        app.write("Buscar alimento", "Zumo de casa")
        app.sees("Propio", substring = true)
    }

    private fun seesNoNutrition() =
        listOf("kcal", "prot.", "Calorías", "Proteínas", "objetivo").forEach { app.doesNotSee(it, substring = true) }
}
