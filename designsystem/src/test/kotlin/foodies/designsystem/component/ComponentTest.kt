package foodies.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import foodies.designsystem.icon.FoodiesIcon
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
class ComponentTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<String>()

    private fun show(isDark: Boolean = true, fontScale: Float = 1f, content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                FoodiesTheme(isDark) { FoodiesBackground { content() } }
            }
        }
    }

    @Composable
    private fun Gallery() = Column(Modifier.verticalScroll(rememberScrollState())) {
        FoodiesCard {
            ProgressRing(0.6f, "845", "kcal left")
            ProgressRing(1.4f, "55", "kcal over", isExceeded = true)
            MacroBar("Protein", "60 of 120 g", 0.5f, FoodiesTheme.colors.accent)
        }
        ButtonStyle.entries.forEach { style -> FoodiesButton(style.name, { events += style.name }, style = style) }
        FoodiesButton("disabled", {}, enabled = false)
        FoodiesChip("chip", selected = true, onClick = { events += "chip" })
        FoodiesListItem("item", { events += "item" }, detail = "detail", value = "300 kcal")
        FoodiesListItem("bare item", {})
        FoodiesIconButton(FoodiesIcon.ADD, "add", { events += "add" })
    }

    private val galleryTexts = listOf(
        "845", "kcal left", "55", "kcal over", "Protein", "60 of 120 g",
        "PRIMARY", "SECONDARY", "DANGER", "disabled", "chip", "item", "detail", "300 kcal", "bare item",
    )

    @Test
    fun `AC-49-2 every text stays reachable with the font at 200 percent`() {
        show(isDark = false, fontScale = 2f) { Gallery() }
        galleryTexts.forEach { compose.onNodeWithText(it, useUnmergedTree = true).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun `AC-49-1 controls are at least 48 dp high`() {
        show { Gallery() }
        listOf("PRIMARY", "SECONDARY", "DANGER", "chip", "item").forEach {
            compose.onNodeWithText(it).performScrollTo().assertHeightIsAtLeast(48.dp)
        }
        compose.onNodeWithContentDescription("add").performScrollTo().assertTouchHeightIsEqualTo(48.dp)
    }

    @Test
    fun `AC-49-3 controls are found by their label and respond`() {
        show { Gallery() }
        listOf("PRIMARY", "SECONDARY", "DANGER", "chip", "item").forEach {
            compose.onNodeWithText(it).performScrollTo().performClick()
        }
        compose.onNodeWithContentDescription("add").performScrollTo().performClick()
        assertEquals(listOf("PRIMARY", "SECONDARY", "DANGER", "chip", "item", "add"), events)
        compose.onNodeWithText("chip").assertIsSelected()
        compose.onNodeWithText("disabled").assertIsNotEnabled()
    }

    @Test
    fun `text field shows its label, suffix and error`() {
        show {
            Column {
                FoodiesTextField("", { events += it }, "Name")
                FoodiesTextField("12", {}, "Weight", isNumeric = true, suffix = "kg", error = "too low")
            }
        }
        compose.onNodeWithText("Name").performTextInput("rice")
        assertEquals(listOf("rice"), events)
        compose.onNodeWithText("Weight").assertTextContains("12").assertTextContains("too low")
        compose.onNodeWithText("kg", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `sheet shows its content and closes`() {
        show { FoodiesSheet("Title", "Close", { events += "closed" }) { Text("content") } }
        compose.onNodeWithText("Title").assertIsDisplayed()
        compose.onNodeWithText("content").assertIsDisplayed()
        compose.onNodeWithContentDescription("Close").performClick()
        assertEquals(listOf("closed"), events)
    }

    @Test
    fun `header names the screen and goes back`() {
        show { ScreenHeader("Title", "Back", { events += "back" }) }
        compose.onNodeWithText("Title").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("back"), events)
    }

    @Test
    fun `AC-13-2 date picker does not offer future days`() {
        val latest = LocalDate.of(2026, 3, 10)
        val earliest = LocalDate.of(2026, 3, 5)
        show {
            FoodiesDatePicker(latest, earliest..latest, "OK", "Cancel", { events += it.toString() }, { events += "cancelled" })
        }
        compose.onNode(hasText("March 11", substring = true)).assertIsNotEnabled()
        compose.onNode(hasText("March 4", substring = true)).assertIsNotEnabled()
        compose.onNode(hasText("March 9", substring = true)).performClick()
        compose.onNodeWithText("OK").performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(listOf("2026-03-09", "cancelled"), events)
    }
}
