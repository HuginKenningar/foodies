package foodies.app.progress

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.FoodiesApplication
import foodies.app.MainActivity
import foodies.app.sampleProfile
import foodies.app.sampleWeight
import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.food.Amount
import foodies.domain.food.FoodId
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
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
@Config(qualifiers = "w400dp-h2000dp-xhdpi")
class ProgressJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)
    private val today = LocalDate.now()
    private val maintenance = Goal(today.minusDays(27), GoalChoice.Maintenance, 1_987, Macros(100, 200, 50))

    private fun recordMonth(grams: Double) = runBlocking {
        val container = (compose.activity.application as FoodiesApplication).container
        val rice = container.foods.foods.mapNotNull { foods -> foods.find { it.id == FoodId("arroz-largo") } }.first()
        repeat(28) { day ->
            val date = today.minusDays(day.toLong())
            container.weights.save(WeightEntry(date, Weight(70_000 + 50 * day)))
            container.diary.save(rice.toEntry(Amount.ofGrams(grams), date, MealSlot.LUNCH))
            if (day > 0) container.diary.markComplete(date, isComplete = true)
        }
    }

    @Test
    fun `FOOD-S-05 AC-11-3 AC-13-1 AC-19-1 AC-22-1 AC-23-1 adjusts the goal with weeks of records`() {
        app.startWith(sampleProfile, goal = maintenance)
        recordMonth(grams = 500.0)
        app.tap("Día completo")
        app.tap("Progreso")
        app.sees("Tendencia")
        app.sees("Previsto")
        app.tap("1 año")
        app.tap("Ver lista")
        app.sees("70,0 kg")
        app.tap("Cerrar")
        app.sees("28 días con registro")
        app.sees("Según tus registros", substring = true)
        app.tap("Cambiar mi objetivo")
        app.sees("Tu objetivo se ajusta bien a tus datos.")
        app.tap("Hoy")
        app.tap("Día anterior")
        app.sees("1.987", substring = true)
    }

    @Test
    fun `AC-11-1 AC-22-3 explains which data is missing`() {
        app.startWith(sampleProfile, sampleWeight, maintenance)
        app.tap("Progreso")
        app.sees("hacen falta al menos dos pesos", substring = true)
        app.sees("Días completos: 0 de 21")
        app.sees("Pesos: 1 de 10")
        app.sees("Aún no hay comidas apuntadas.")
    }

    @Test
    fun `AC-22-4 lists the weights without a goal`() {
        app.startWith(sampleProfile)
        recordMonth(grams = 500.0)
        app.tap("Progreso")
        app.tap("Ver lista")
        app.sees("Tendencia: 70,2 kg")
        app.doesNotSee("Ajuste con tus datos")
    }

    @Test
    fun `AC-11-3 warns when the goal is no longer safe`() {
        val choice = GoalChoice.TargetWeight(GoalType.DEFICIT, Weight(64_000), today.plusDays(60))
        app.startWith(sampleProfile, goal = maintenance.copy(choice = choice, kcal = 1_500))
        recordMonth(grams = 300.0)
        app.tap("Progreso")
        app.sees("ya no es seguro", substring = true)
    }
}
