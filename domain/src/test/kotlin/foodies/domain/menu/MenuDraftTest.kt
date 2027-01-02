package foodies.domain.menu

import foodies.domain.food.Amount
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MenuDraftTest {
    private val id = MenuId("new")
    private val valid = MenuDraft(name = " Rice ", ingredients = listOf(IngredientDraft(sampleGrain, "62,5")))

    @Test
    fun `AC-32-2 needs a name and ingredients`() {
        assertEquals(setOf(MenuProblem.NAME, MenuProblem.INGREDIENTS), MenuDraft(name = " ").problems)
        assertNull(MenuDraft().toMenu(id))
    }

    @Test
    fun `rejects wrong amounts and minutes`() {
        val wrongAmount = valid.copy(ingredients = valid.ingredients + IngredientDraft(sampleOil, "0"))
        assertEquals(setOf(MenuProblem.AMOUNTS), wrongAmount.problems)
        listOf("0", "601", "x").forEach { assertEquals(setOf(MenuProblem.MINUTES), valid.copy(minutes = it).problems) }
        listOf("1", "600", " ").forEach { assertEquals(emptySet(), valid.copy(minutes = it).problems) }
    }

    @Test
    fun `creates a custom menu`() {
        val menu = valid.copy(minutes = " 15 ", steps = " Boil \n\nServe").toMenu(id)
        val expected = sampleMenu(
            "new", "Rice", emptySet(), 15, listOf(ingredient(sampleGrain, 62.5)), listOf("Boil", "Serve"), isCustom = true,
        )
        assertEquals(expected, menu)
        assertEquals(0, valid.toMenu(id)?.minutes)
    }

    @Test
    fun `AC-32-1 turns a menu into an editable copy`() {
        val menu = sampleMenu(steps = listOf("Boil", "Serve"))
        val draft = menu.toDraft()
        assertEquals(listOf("100", "10"), draft.ingredients.map { it.amount })
        assertEquals("20", draft.minutes)
        assertEquals("Boil\nServe", draft.steps)
        assertEquals(menu.copy(id = id, isCustom = true), draft.toMenu(id))
        assertEquals("", sampleMenu(minutes = 0).toDraft().minutes)
        assertEquals(Amount.ofGrams(10.0), draft.ingredients.last().parsedAmount)
    }
}
