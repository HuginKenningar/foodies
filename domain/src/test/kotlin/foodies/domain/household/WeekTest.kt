package foodies.domain.household

import foodies.domain.food.FoodOrigin
import foodies.domain.food.sampleFood
import foodies.domain.menu.Diet
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.ingredient
import foodies.domain.menu.sampleMenu
import kotlin.test.Test
import kotlin.test.assertEquals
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
        assertEquals(emptyList(), meal.eaters)
        assertEquals(emptyList(), meal.dishes)
        assertEquals(PlannedMeal(meal.moment), meal.plan)
    }

    @Test
    fun `AC-40-4 every week starts on monday`() {
        List(7) { sampleMonday.plusDays(it.toLong()) }.forEach { assertEquals(sampleMonday, mondayOf(it)) }
        assertEquals(sampleMonday.plusDays(7), mondayOf(sampleMonday.plusDays(7)))
    }

    @Test
    fun `AC-40-2 cooks for three members and two guests`() {
        val meal = mondayLunch(household("one", ana, leo, vegan), planOf(fish, guests = 2))
        assertEquals(5.0, meal.dishes.single().servings.value)
        assertEquals(450.0, meal.ingredients.single().amount.grams)
        assertEquals(planOf(fish, guests = 2), meal.plan)
    }

    @Test
    fun `AC-40-3 names who cannot eat the dish`() {
        val home = household("one", leo, vegan, pescatarian)
        assertEquals(listOf(vegan), mondayLunch(home, planOf(fish)).unsuited)
        val away = home.setHome(vegan.id, mondayLunch, isHome = false)
        assertEquals(emptyList(), mondayLunch(away, planOf(fish)).unsuited)
        assertEquals(emptyList(), mondayLunch(home, PlannedMeal(mondayLunch)).unsuited)
    }

    @Test
    fun `forgets a dish that no longer exists`() {
        val meal = mondayLunch(household(), PlannedMeal(mondayLunch, listOf(PlannedDish(MenuId("gone"))), isCooked = true))
        assertEquals(PlannedMeal(mondayLunch, isCooked = true), meal.plan)
        assertEquals(emptyList(), meal.ingredients)
        assertTrue(meal.isCooked)
    }
}

private fun planOf(menu: Menu, guests: Int = 0) = PlannedMeal(mondayLunch, listOf(PlannedDish(menu.id)), guests)
