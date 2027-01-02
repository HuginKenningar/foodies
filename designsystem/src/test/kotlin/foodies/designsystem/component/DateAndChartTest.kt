package foodies.designsystem.component

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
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
        val axes = ChartAxes(top = "70 kg", bottom = "64 kg", start = "1 March", end = "2 March")
        compose.setContent {
            FoodiesTheme {
                ChartFrame(LineStyle.entries.map { ChartLine(points, Color.Blue, it) }, "Weight", axes)
                ChartLegend(listOf(LegendItem("Trend", Color.Blue)))
            }
        }
        compose.onNodeWithContentDescription("Weight").assertIsDisplayed().captureToImage()
        listOf("70 kg", "64 kg", "1 March", "2 March", "Trend").forEach { compose.onNodeWithText(it).assertExists() }
    }

    @Test
    fun `switch row toggles from its whole surface`() {
        val changes = mutableListOf<Boolean>()
        compose.setContent { FoodiesTheme { FoodiesSwitchRow("Done", "Detail", isOn = false, changes::add) } }
        compose.onNodeWithText("Done").performClick()
        assertEquals(listOf(true), changes)
    }

    @Test
    fun `check row toggles from its surface and keeps its action apart`() {
        val taps = mutableListOf<String>()
        compose.setContent {
            FoodiesTheme {
                Column {
                    FoodiesCheckRow("Milk", isChecked = false, { taps += "milk" }, detail = "1 l") {
                        FoodiesButton("Edit", { taps += "edit" })
                    }
                    FoodiesCheckRow("Bread", isChecked = true, { taps += "bread" })
                }
            }
        }
        listOf("1 l", "Edit", "Bread").forEach { compose.onNodeWithText(it).performClick() }
        assertEquals(listOf("milk", "edit", "bread"), taps)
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
