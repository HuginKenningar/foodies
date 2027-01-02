package foodies.app.today

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.diary.DaySummary
import foodies.domain.food.Nutrition
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import java.time.LocalDate
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SummaryCardTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(consumedKcal: Double) {
        val goal = Goal(LocalDate.of(2026, 3, 2), GoalChoice.Maintenance, 1_800, Macros(123, 1_169, 56))
        val consumed = Nutrition(consumedKcal, 100.0, 1_200.0, 50.0, 20.0)
        compose.setContent {
            FoodiesTheme { SummaryCard(DaySummary(consumed, goal, returnedKcal = 245), onCreateGoal = {}) }
        }
    }

    private fun sees(value: String, label: String) =
        compose.onNode(hasText(value) and hasText(label)).assertIsDisplayed()

    @Test
    fun `AC-12-1 shows the remaining calories`() {
        show(consumedKcal = 1_200.0)
        sees("845", "kcal te quedan")
        compose.onNode(hasText("Has tomado 1.200 kcal de 1.800 kcal. El ejercicio te devuelve 245 kcal."))
            .assertIsDisplayed()
        sees("1.200 g de 1.169", "Hidratos")
    }

    @Test
    fun `AC-12-2 explains the excess with words`() {
        show(consumedKcal = 2_100.0)
        sees("55", "kcal de más")
    }
}
