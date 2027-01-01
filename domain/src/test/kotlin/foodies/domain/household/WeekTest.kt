package foodies.domain.household

import foodies.domain.food.FoodOrigin
import foodies.domain.food.sampleFood
import foodies.domain.menu.Diet
import foodies.domain.menu.MenuId
import foodies.domain.menu.ingredient
import foodies.domain.menu.sampleMenu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeekTest {
    private val fish = sampleMenu("fish", ingredients = listOf(ingredient(sampleFood(origin = FoodOrigin.FISH), 90.0)))
    private val vegan = Member(MemberId("eva"), "Eva", Diet.VEGAN)
    private val pescatarian = Member(MemberId("pau"), "Pau", Diet.FISH)

    private fun mondayLunch(household: Household, plan: PlannedMeal) =
        weekFrom(sampleMonday, household, listOf(plan), listOf(fish)).first().meals.first()

    @Test
    fun `shows lunch and dinner for seven days`() {
        val week = weekFrom(sampleMonday, household(), emptyList(), emptyList())
        assertEquals(List(7) { sampleMonday.plusDays(it.toLong()) }, week.map { it.date })
        assertTrue(week.all { day -> day.meals.map { it.moment.meal } == HomeMeal.entries })
        val meal = week.last().meals.last()
        assertEquals(0, meal.people)
        assertEquals(1, meal.servings)
        assertNull(meal.dish)
        assertEquals(PlannedMeal(meal.moment), meal.plan)
    }

    @Test
    fun `AC-40-2 cooks for three members and two guests`() {
        val meal = mondayLunch(household("one", ana, leo, vegan), PlannedMeal(mondayLunch, fish.id, guests = 2))
        assertEquals(5, meal.servings)
        assertEquals(450.0, meal.dish?.ingredients?.single()?.amount?.grams)
        assertEquals(PlannedMeal(mondayLunch, fish.id, guests = 2), meal.plan)
    }

    @Test
    fun `AC-40-3 names who cannot eat the dish`() {
        val home = household("one", leo, vegan, pescatarian)
        assertEquals(listOf(vegan), mondayLunch(home, PlannedMeal(mondayLunch, fish.id)).unsuited)
        val away = home.setHome(vegan.id, mondayLunch, isHome = false)
        assertEquals(emptyList(), mondayLunch(away, PlannedMeal(mondayLunch, fish.id)).unsuited)
        assertEquals(emptyList(), mondayLunch(home, PlannedMeal(mondayLunch)).unsuited)
    }

    @Test
    fun `forgets a dish that no longer exists`() {
        val meal = mondayLunch(household(), PlannedMeal(mondayLunch, MenuId("gone"), isCooked = true))
        assertNull(meal.menu)
        assertTrue(meal.isCooked)
    }
}
