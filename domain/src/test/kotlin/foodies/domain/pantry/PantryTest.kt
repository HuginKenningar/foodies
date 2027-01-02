package foodies.domain.pantry

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.Price
import foodies.domain.food.StoragePlace
import foodies.domain.food.sampleFood
import foodies.domain.household.MealAtHome
import foodies.domain.household.PlannedDish
import foodies.domain.household.PlannedMeal
import foodies.domain.household.mondayLunch
import foodies.domain.household.sampleMonday
import foodies.domain.menu.MenuIngredient
import foodies.domain.menu.ingredient
import foodies.domain.menu.sampleMenu
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PantryTest {
    private val rice = sampleFood("rice", price = Price(200))
    private val egg = sampleFood("egg", price = Price(400))
    private val oil = sampleFood("oil", price = null)

    private fun item(food: Food, grams: Double, id: Long = 1, expiresOn: LocalDate? = null) =
        PantryItem(id, food, Amount.ofGrams(grams), expiresOn = expiresOn)

    private fun meal(vararg ingredients: MenuIngredient, guests: Int = 1, isCooked: Boolean = false): MealAtHome {
        val dish = sampleMenu(ingredients = ingredients.toList())
        return MealAtHome(PlannedMeal(mondayLunch, listOf(PlannedDish(dish.id)), guests, isCooked), menus = listOf(dish))
    }

    @Test
    fun `AC-35-1 shows first what expires in three days or less`() {
        val late = item(rice, 1.0, expiresOn = sampleMonday.plusDays(3))
        val expired = item(rice, 2.0, expiresOn = sampleMonday.minusDays(1))
        val later = item(sampleFood("apple"), 1.0, expiresOn = sampleMonday.plusDays(4))
        val plain = item(sampleFood("Bread"), 1.0)
        val usedUp = item(egg, 0.0, expiresOn = sampleMonday)
        assertEquals(
            listOf(expired, late, later, plain, usedUp),
            listOf(usedUp, plain, later, late, expired).inOrder(sampleMonday),
        )
        assertTrue(late.expiresSoon(sampleMonday))
        assertFalse(later.expiresSoon(sampleMonday))
        assertFalse(usedUp.expiresSoon(sampleMonday))
        assertEquals(StoragePlace.PANTRY, plain.place)
    }

    @Test
    fun `AC-36-1 tells which menus can be cooked and which ones almost`() {
        val ready = sampleMenu("ready", ingredients = listOf(ingredient(rice, 100.0)))
        val almost = sampleMenu("Almost", ingredients = listOf(rice, egg, oil).map { ingredient(it, 100.0) })
        val far = sampleMenu("far", ingredients = listOf(egg, oil, sampleFood("salt")).map { ingredient(it, 1.0) })
        val pantry = listOf(item(rice, 150.0), item(rice, 50.0, id = 2))
        val cookable = pantry.cookable(listOf(far, almost, ready), servings = 2)
        assertEquals(listOf(ready, almost), cookable.map { it.menu })
        assertEquals(listOf(true, false), cookable.map { it.isReady })
        assertEquals(listOf(ingredient(egg, 200.0), ingredient(oil, 200.0)), cookable.last().missing)
        assertEquals(listOf(ready), pantry.cookable(listOf(ready, almost), servings = 3).map { it.menu })
    }

    @Test
    fun `AC-38-1 adds the amounts of the dishes before using the pantry`() {
        val first = meal(ingredient(rice, 90.0), ingredient(oil, 10.0))
        val second = meal(ingredient(rice, 60.0), guests = 2)
        val cooked = meal(ingredient(egg, 60.0), isCooked = true)
        val empty = MealAtHome(PlannedMeal(mondayLunch))
        val shortage = listOf(item(rice, 100.0)).shortageFor(listOf(first, second, cooked, empty))
        assertEquals(listOf(ingredient(oil, 10.0), ingredient(rice, 110.0)), shortage.missing)
        assertEquals(22, shortage.cost.cents)
        assertFalse(shortage.cost.isComplete)
    }

    @Test
    fun `AC-37-1 takes the ingredients of four servings`() {
        val dish = sampleMenu(ingredients = listOf(ingredient(rice, 90.0))).forServings(4)
        val taken = listOf(item(rice, 500.0), item(egg, 60.0)).takenBy(dish.ingredients)
        assertEquals(listOf(item(rice, 360.0)), taken)
    }

    @Test
    fun `AC-37-2 never takes more than there is and starts with what expires first`() {
        val noDate = item(rice, 50.0, id = 1)
        val soon = item(rice, 30.0, id = 2, expiresOn = sampleMonday)
        val needed = listOf(ingredient(rice, 20.0), ingredient(rice, 25.0))
        assertEquals(
            listOf(soon, noDate.copy(amount = Amount.ofGrams(15.0))),
            listOf(noDate, soon).takenBy(needed),
        )
        assertEquals(listOf(soon), listOf(soon).takenBy(needed))
    }
}
