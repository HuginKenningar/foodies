package foodies.app

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun tab(name: String) = compose.onNode(hasText(name) and hasClickAction())

    private fun title(name: String) = compose.onNode(hasText(name) and isHeading())

    @Test
    fun `AC-48-2 opens on today and visits every tab in Spanish`() {
        title("Hoy").assertIsDisplayed()
        listOf("Menús", "Casa", "Progreso", "Perfil", "Hoy").forEach { name ->
            tab(name).performClickAndCheck()
            title(name).assertIsDisplayed()
        }
    }

    @Test
    fun `back returns to today`() {
        tab("Menús").performClickAndCheck()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        title("Hoy").assertIsDisplayed()
    }

    private fun SemanticsNodeInteraction.performClickAndCheck() {
        performClick()
        assertIsSelected()
    }
}
