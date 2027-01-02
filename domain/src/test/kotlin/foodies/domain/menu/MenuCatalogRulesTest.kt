package foodies.domain.menu

import foodies.domain.diary.MealSlot
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuCatalogRulesTest {
    private fun problems(vararg menus: Menu) = menuCatalogProblems(menus.toList()).map { it.second }

    private fun withOil(grams: Double, vararg slots: MealSlot) =
        sampleMenu(slots = slots.toSet(), ingredients = listOf(ingredient(sampleOil, grams)))

    @Test
    fun `accepts a complete menu`() {
        assertEquals(emptyList(), problems(sampleMenu("a"), sampleMenu("b")))
    }

    @Test
    fun `AC-30-2 rejects an ingredient without amount`() {
        val menu = sampleMenu(ingredients = listOf(ingredient(sampleGrain, 100.0), ingredient(sampleOil, 0.0)))
        assertEquals(listOf(MenuCatalogProblem.MISSING_AMOUNT), problems(menu))
    }

    @Test
    fun `rejects repeated, unplaced and unexplained menus`() {
        val repeated = problems(sampleMenu("a", "Rice"), sampleMenu("b", "rice"))
        assertEquals(List(2) { MenuCatalogProblem.DUPLICATE }, repeated)
        assertEquals(listOf(MenuCatalogProblem.MISSING_STEPS), problems(sampleMenu(steps = emptyList())))
        assertEquals(listOf(MenuCatalogProblem.MISSING_SLOT), problems(sampleMenu(slots = emptySet())))
    }

    @Test
    fun `AC-30-2 rejects unlikely calories`() {
        val unlikely = listOf(MenuCatalogProblem.UNLIKELY_ENERGY)
        assertEquals(emptyList(), problems(withOil(10.0, MealSlot.SNACK, MealSlot.BREAKFAST)))
        assertEquals(unlikely, problems(withOil(8.0, MealSlot.SNACK)))
        assertEquals(unlikely, problems(withOil(10.0, MealSlot.SNACK, MealSlot.DINNER)))
        assertEquals(unlikely, problems(withOil(73.0, MealSlot.BREAKFAST)))
        assertEquals(emptyList(), problems(withOil(73.0, MealSlot.LUNCH)))
    }
}
