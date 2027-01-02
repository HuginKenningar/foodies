package foodies.domain.household

import foodies.domain.food.FoodOrigin
import foodies.domain.food.Portions
import foodies.domain.food.sampleFood
import foodies.domain.menu.Diet
import foodies.domain.menu.Menu
import foodies.domain.menu.ingredient
import foodies.domain.menu.sampleMenu
import kotlin.test.Test
import kotlin.test.assertEquals

class MealAtHomeTest {
    private val meat = dish("meat", FoodOrigin.MEAT)
    private val fish = dish("fish", FoodOrigin.FISH)
    private val vegan = dish("vegan", FoodOrigin.PLANT)
    private val eaters = listOf("ana", "leo", "pau").map { Member(MemberId(it), it) }
    private val ana = eaters.first()
    private val eva = Member(MemberId("eva"), "eva", Diet.FISH)

    private fun dish(id: String, origin: FoodOrigin) =
        sampleMenu(id, ingredients = listOf(ingredient(sampleFood("food", origin = origin), 100.0)))

    private fun planOf(vararg menus: Menu, guests: Int = 0) =
        menus.fold(PlannedMeal(mondayLunch, guests = guests)) { plan, menu -> plan.withDish(menu.id) }

    private fun meal(plan: PlannedMeal, members: List<Member> = eaters + eva) = MealAtHome(
        plan = plan,
        attendance = members.map { Attendance(it, isHome = true) },
        menus = plan.dishes.map { dish -> listOf(meat, fish, vegan).first { it.id == dish.menuId } },
    )

    private fun MealAtHome.servings() = dishes.map { it.servings.value }

    @Test
    fun `AC-59-1 proposes each dish to who eats it in any order`() {
        assertEquals(listOf(eaters, listOf(eva)), meal(planOf(meat, fish)).dishes.map { it.eaters })
        assertEquals(listOf(1.0, 3.0), meal(planOf(fish, meat)).servings())
    }

    @Test
    fun `AC-59-2 prefers the closest diet and falls back to the first dish`() {
        assertEquals(listOf(0.0, 1.0, 3.0), meal(planOf(vegan, fish, meat)).servings())
        val strict = eva.copy(diet = Diet.VEGAN)
        val meal = meal(planOf(meat, fish), listOf(strict))
        assertEquals(listOf(listOf(strict), emptyList()), meal.dishes.map { it.unsuited })
        assertEquals(listOf(strict), meal.unsuited)
    }

    @Test
    fun `AC-59-3 keeps the choices while their dish remains`() {
        val plan = planOf(meat, fish).withChoice(ana.id, fish.id)
        assertEquals(listOf(2.0, 2.0), meal(plan).servings())
        assertEquals(listOf(2.0, 2.0), meal(plan.withDish(vegan.id, replaced = meat.id).withDish(meat.id, vegan.id)).servings())
        assertEquals(planOf(meat, vegan), plan.withDish(vegan.id, replaced = fish.id))
        assertEquals(plan, plan.withDish(fish.id))
        assertEquals(plan, plan.withDish(fish.id, replaced = meat.id))
    }

    @Test
    fun `AC-59-4 shares the guests without exceeding them`() {
        val plan = planOf(meat, fish, vegan, guests = 4).withGuests(fish.id, 1).withGuests(vegan.id, 2)
        assertEquals(listOf(1, 1, 2), meal(plan).dishes.map { it.guests })
        assertEquals(listOf(4.0, 2.0, 2.0), meal(plan).servings())
        assertEquals(listOf(0, 1, 1), meal(plan.copy(guests = 2)).dishes.map { it.guests })
    }

    @Test
    fun `AC-59-5 adds the ingredients of every dish`() {
        assertEquals(listOf(300.0, 100.0), meal(planOf(meat, fish)).ingredients.map { it.amount.grams })
        assertEquals(listOf(1.0, 1.0), meal(planOf(meat, fish), emptyList()).servings())
        assertEquals(listOf(2.0, 0.0), meal(planOf(meat, fish, guests = 2), emptyList()).servings())
    }

    @Test
    fun `AC-59-6 shares again when a dish is removed`() {
        val plan = planOf(meat, fish, guests = 1).withGuests(fish.id, 1).withChoice(ana.id, meat.id)
        val left = plan.withoutDish(meat.id)
        assertEquals(emptyMap(), left.choices)
        assertEquals(listOf(5.0), meal(left).servings())
    }

    @Test
    fun `AC-61-1 AC-61-2 cooks for the size of each person`() {
        val plan = planOf(meat).withSize(ana.id, 2).withSize(eaters[1].id, -1)
        val meal = meal(plan, eaters.take(2))
        assertEquals(listOf(2.25), meal.servings())
        assertEquals(listOf(225.0), meal.ingredients.map { it.amount.grams })
        val serving = meal.servingOf(ana, meal.dishes.single())
        assertEquals(Serving(Portions.of(1.5), meat), serving)
        assertEquals(meat.nutrition.milliKcal * 3 / 2_000, serving.kcal.toLong())
    }

    @Test
    fun `AC-61-1 keeps the sizes between half and two rations`() {
        val plan = planOf(meat)
        assertEquals(Portions.of(2.0), plan.withSize(ana.id, 9).sizeOf(ana.id))
        assertEquals(Portions.of(0.5), plan.withSize(ana.id, -9).sizeOf(ana.id))
        assertEquals(plan, plan.withSize(ana.id, 1).withSize(ana.id, -1))
    }

    @Test
    fun `AC-61-3 gives every guest of a dish the same size`() {
        val plan = planOf(meat, fish, guests = 3).withGuests(fish.id, 2).withGuestSize(fish.id, 2)
        val meal = meal(plan, emptyList())
        assertEquals(listOf(1.0, 3.0), meal.servings())
        assertEquals(Serving(Portions.of(1.5), fish), meal.guestServingOf(meal.dishes.last()))
        assertEquals(emptyMap(), plan.withoutDish(fish.id).guestSizes)
        assertEquals(emptyMap(), plan.withDish(vegan.id, replaced = fish.id).guestSizes)
        assertEquals(plan.guestSizes, plan.withDish(vegan.id, replaced = meat.id).guestSizes)
    }
}
