package foodies.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionCollection
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.rules.ActivityScenarioRule

private const val TIMEOUT_MILLIS = 15_000L

@OptIn(ExperimentalTestApi::class)
class AppRobot(private val compose: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>) {
    var taps = 0
        private set

    fun tap(text: String, substring: Boolean = false) = tapOne(text, substring) { onFirst() }

    fun tapInSheet(text: String) = tapOne(text, substring = false) { onLast() }

    private fun tapOne(
        text: String,
        substring: Boolean,
        choose: SemanticsNodeInteractionCollection.() -> SemanticsNodeInteraction,
    ) {
        val button = (hasText(text, substring) or hasContentDescription(text)) and
            hasClickAction() and hasSetTextAction().not()
        compose.waitUntilAtLeastOneExists(button, TIMEOUT_MILLIS)
        compose.onAllNodes(button).choose().performClick()
        taps++
    }

    fun write(field: String, text: String) {
        val matcher = hasText(field) and hasSetTextAction()
        compose.waitUntilAtLeastOneExists(matcher, TIMEOUT_MILLIS)
        compose.onNode(matcher).performTextReplacement(text)
    }

    fun sees(text: String, substring: Boolean = false) =
        compose.waitUntilAtLeastOneExists(hasText(text, substring), TIMEOUT_MILLIS)

    fun doesNotSee(text: String, substring: Boolean = false) =
        compose.waitUntilDoesNotExist(hasText(text, substring), TIMEOUT_MILLIS)

    fun countTaps(block: () -> Unit): Int {
        taps = 0
        block()
        return taps
    }

    fun addFood(name: String, grams: String, meal: String = "Comida") {
        tap("Añadir a $meal")
        write("Buscar alimento", name)
        tap(name)
        write("Cantidad", grams)
        tap("Guardar")
        doesNotSee("Añadir alimento")
    }
}
