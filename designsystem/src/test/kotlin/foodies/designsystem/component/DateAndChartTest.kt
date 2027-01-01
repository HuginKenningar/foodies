package foodies.designsystem.component

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import foodies.designsystem.theme.FoodiesTheme
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DateAndChartTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `date field opens the calendar and returns the day`() {
        val today = LocalDate.of(2026, 3, 10)
        val picked = mutableListOf<LocalDate>()
        compose.setContent {
            FoodiesTheme {
                FoodiesDateField("10 March", today, today..today, texts("Wrong day")) { picked += it }
                FoodiesDateField(null, today, today..today, texts().copy(label = "End")) { picked += it }
            }
        }
        compose.onNodeWithText("Wrong day").assertIsDisplayed()
        compose.onNodeWithText("End").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("End").performClick()
        compose.onNodeWithText("OK").performClick()
        compose.onNodeWithText("OK").assertDoesNotExist()
        assertEquals(listOf(today), picked)
    }

    @Test
    fun `chart describes and draws its lines`() {
        val points = listOf(ChartPoint(0f, 70f), ChartPoint(1f, 64f))
        compose.setContent {
            FoodiesTheme {
                LineChart(listOf(ChartLine(points, Color.Blue), ChartLine(points, Color.Red, isDashed = true)), "Weight")
            }
        }
        compose.onNodeWithContentDescription("Weight").assertIsDisplayed().captureToImage()
    }

    @Test
    fun `chart places the points inside its margins`() {
        val scale = ChartScale(listOf(ChartPoint(0f, 70f), ChartPoint(10f, 60f)), Size(120f, 70f), margin = 10f)
        assertEquals(Offset(10f, 10f), scale.place(ChartPoint(0f, 70f)))
        assertEquals(Offset(110f, 60f), scale.place(ChartPoint(10f, 60f)))
        assertEquals(Offset(60f, 35f), scale.place(ChartPoint(5f, 65f)))
    }

    @Test
    fun `chart keeps a flat line finite`() {
        val scale = ChartScale(listOf(ChartPoint(3f, 70f)), Size(120f, 70f), margin = 10f)
        assertEquals(Offset(10f, 60f), scale.place(ChartPoint(3f, 70f)))
    }

    private fun texts(error: String? = null) = DateFieldTexts("Start", "OK", "Cancel", error)
}
