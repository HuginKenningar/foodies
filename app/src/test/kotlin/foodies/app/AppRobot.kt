package foodies.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionCollection
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import foodies.domain.goal.Goal
import foodies.domain.profile.Activity
import foodies.domain.profile.AppMode
import foodies.domain.profile.Body
import foodies.domain.profile.Profile
import foodies.domain.profile.Sex
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import java.time.LocalDate
import kotlinx.coroutines.runBlocking

private const val TIMEOUT_MILLIS = 15_000L

val sampleProfile = Profile(
    AppMode.DIET,
    Body(Sex.FEMALE, LocalDate.now().minusYears(40), heightCm = 165, Activity.LIGHT),
)
val sampleWeight = WeightEntry(LocalDate.now(), Weight(70_000))

@OptIn(ExperimentalTestApi::class)
class AppRobot(private val compose: ComposeTestRule) {
    var taps = 0
        private set

    fun tap(text: String, substring: Boolean = false) = tapOne(text, substring) { onFirst() }

    fun tapInSheet(text: String) = tapOne(text, substring = false) { onLast() }

    fun tapBelow(title: String, text: String) {
        sees(title)
        fun tops(matcher: SemanticsMatcher) =
            compose.onAllNodes(matcher).fetchSemanticsNodes().map { it.boundsInRoot.top }
        val limit = tops(hasText(title) and hasClickAction().not()).min()
        val button = hasText(text, substring = true) and hasClickAction()
        compose.onAllNodes(button)[tops(button).indexOfFirst { it > limit }].performClick()
    }

    private fun tapOne(
        text: String,
        substring: Boolean,
        choose: SemanticsNodeInteractionCollection.() -> SemanticsNodeInteraction,
    ) {
        val button = (hasText(text, substring) or hasContentDescription(text, substring)) and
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

    fun startWith(profile: Profile, weight: WeightEntry? = null, goal: Goal? = null) = runBlocking {
        val container = ApplicationProvider.getApplicationContext<FoodiesApplication>().container
        weight?.let { container.weights.save(it) }
        goal?.let { container.goals.save(it) }
        container.profile.save(profile)
    }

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
