package foodies.data.database

import foodies.data.catalog.CatalogLoader
import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Price
import foodies.domain.food.StoragePlace
import foodies.domain.menu.CATALOG_MENUS
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuIngredient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MenuStorageTest {
    @get:Rule
    val storage = TestDatabase()

    private val foods = RoomFoodRepository(storage.database.foodDao())
    private val repository = RoomMenuRepository(storage.database.menuDao(), foods)
    private val loader = CatalogLoader(storage.context.assets, storage.database)
    private val bread = food("bread")
    private val cheese = food("cheese")
    private val sandwich = Menu(
        id = MenuId("mine"),
        name = "Bocadillo",
        slots = setOf(MealSlot.SNACK, MealSlot.DINNER),
        minutes = 5,
        ingredients = listOf(ingredient(cheese, 30.0), ingredient(bread, 80.0)),
        steps = listOf("Abre el pan", "Rellena"),
        isCustom = true,
    )

    private fun food(id: String) = Food(
        FoodId(id), id, FoodCategory.BREAD, MeasureUnit.GRAM, StoragePlace.PANTRY, FoodOrigin.PLANT,
        Nutrition(250.0, 9.0, 48.0, 2.0, 3.0), Price(200), piece = null, source = null,
    )

    private fun ingredient(food: Food, grams: Double) = MenuIngredient(food, Amount.ofGrams(grams))

    private suspend fun menus() = repository.menus.first()

    private suspend fun saveSandwich() {
        foods.saveCustom(bread)
        foods.saveCustom(cheese)
        repository.saveCustom(sandwich)
    }

    @Test
    fun `AC-32-1 stores an own menu and replaces its ingredients`() = databaseTest {
        saveSandwich()
        assertEquals(listOf(sandwich), menus())
        val changed = sandwich.copy(slots = emptySet(), ingredients = listOf(ingredient(bread, 60.0)), steps = emptyList())
        repository.saveCustom(changed)
        assertEquals(listOf(changed), menus())
    }

    @Test
    fun `AC-29-1 uses the changed price of its foods`() = databaseTest {
        saveSandwich()
        foods.changePrice(bread.id, Price(1_000))
        assertEquals(86, menus().single().cost.cents)
        foods.resetPrice(bread.id)
        assertEquals(22, menus().single().cost.cents)
    }

    @Test
    fun `AC-46-1 loading the catalog again keeps the own menus`() = databaseTest {
        saveSandwich()
        repeat(2) { loader.loadIfNeeded(version = it.toLong()) }
        assertEquals(CATALOG_MENUS + 1, menus().size)
        repository.deleteCustom(sandwich.id)
        repository.deleteCustom(MenuId("carbonara"))
        assertEquals(CATALOG_MENUS, menus().size)
    }

    @Test
    fun `keeps an own food while a menu uses it`() = databaseTest {
        saveSandwich()
        assertFalse(foods.deleteCustom(bread.id))
        repository.deleteCustom(sandwich.id)
        assertTrue(foods.deleteCustom(bread.id))
    }

    @Test
    fun `hides a menu until its foods are loaded`() = databaseTest {
        repository.saveCustom(sandwich)
        assertEquals(emptyList(), menus())
    }
}
