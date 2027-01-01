package foodies.app

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import foodies.domain.profile.AppMode
import kotlin.test.BeforeTest
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp-xhdpi")
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @BeforeTest
    fun start() = AppRobot(compose).run {
        startWith(sampleProfile)
        sees("Hoy")
    }

    private fun tab(name: String) = compose.onNode(hasText(name) and isSelectable())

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

    @Test
    fun `AC-01-3 only meals hides the diary and the progress`() {
        tab("Perfil").performClickAndCheck()
        val app = AppRobot(compose)
        app.tap("Solo comidas")
        app.doesNotSee("Progreso")
        app.doesNotSee("Hoy")
        app.doesNotSee("Objetivo")
        app.tap("Dieta y comidas")
        app.sees("Progreso")
    }

    @Test
    fun `AC-48-1 changes the theme`() {
        tab("Perfil").performClickAndCheck()
        val app = AppRobot(compose)
        listOf("Claro", "El del móvil", "Oscuro").forEach { theme ->
            app.tap(theme)
            compose.waitUntil { runCatching { compose.onNode(hasText(theme)).assertIsSelected() }.isSuccess }
        }
    }

    private fun SemanticsNodeInteraction.performClickAndCheck() {
        performClick()
        assertIsSelected()
    }
}
