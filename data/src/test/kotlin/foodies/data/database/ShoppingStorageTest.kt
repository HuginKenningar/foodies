package foodies.data.database

import foodies.data.catalog.readSupplySuggestions
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.StoragePlace
import foodies.domain.menu.MenuIngredient
import foodies.domain.supply.NEW_SUPPLY_ID
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShoppingStorageTest {
    @get:Rule
    val storage = TestDatabase()

    private val foods = RoomFoodRepository(storage.database.foodDao())
    private val pantry = RoomPantryRepository(storage.database.pantryDao(), foods)
    private val supplies = RoomSupplyRepository(storage.database.supplyDao()) { storage.context.assets.readSupplySuggestions() }
    private val shopping = RoomShoppingRepository(storage.database.shoppingDao(), foods)
    private val rice = Food(
        FoodId("rice"), "Arroz", FoodCategory.GRAIN, MeasureUnit.GRAM, StoragePlace.PANTRY, FoodOrigin.PLANT,
        Nutrition(350.0, 7.0, 78.0, 1.0, 1.0), price = null, piece = null, source = null,
    )

    private fun grams(amount: Double) = Amount.ofGrams(amount)

    private suspend fun extras() = shopping.extras.first()

    private suspend fun purchases() = shopping.purchases.first()

    @Test
    fun `AC-56-1 stores edits and deletes supplies`() = databaseTest {
        supplies.save(Supply(NEW_SUPPLY_ID, "Lejía", SupplySection.CLEANING, Stock.LOW))
        val stored = supplies.supplies.first().single()
        assertEquals(Supply(stored.id, "Lejía", SupplySection.CLEANING, Stock.LOW), stored)
        supplies.save(stored.copy(name = "Champú", section = SupplySection.TOILETRY))
        assertEquals(listOf("Champú"), supplies.supplies.first().map { it.name })
        supplies.delete(supplies.supplies.first().single().id)
        assertTrue(supplies.supplies.first().isEmpty())
    }

    @Test
    fun `AC-56-2 suggests different products of both sections`() = databaseTest {
        val suggestions = supplies.suggestions.first()
        assertEquals(SupplySection.entries.toSet(), suggestions.map { it.section }.toSet())
        assertEquals(suggestions.size, suggestions.map { it.name.lowercase() }.toSet().size)
    }

    @Test
    fun `AC-57-3 adds up a food and protects it`() = databaseTest {
        foods.saveCustom(rice)
        repeat(2) { shopping.add(rice, grams(100.0)) }
        assertEquals(listOf(MenuIngredient(rice, grams(200.0))), extras())
        assertFalse(foods.deleteCustom(rice.id))
        shopping.removeExtra(rice.id)
        assertTrue(extras().isEmpty())
        assertTrue(foods.deleteCustom(rice.id))
    }

    @Test
    fun `AC-57-4 AC-57-6 buys a food and gives it back`() = databaseTest {
        foods.saveCustom(rice)
        shopping.add(rice, grams(100.0))
        shopping.buy(rice, grams(500.0))
        assertEquals(listOf(grams(500.0)), pantry.items.first().map { it.amount })
        assertTrue(extras().isEmpty())
        assertEquals(listOf(rice to grams(500.0)), purchases().map { it.food to it.amount })
        shopping.undo(purchases().single())
        assertTrue(pantry.items.first().isEmpty())
        assertEquals(listOf(MenuIngredient(rice, grams(100.0))), extras())
        assertTrue(purchases().isEmpty())
    }

    @Test
    fun `AC-57-6 undoing twice or without extras changes nothing else`() = databaseTest {
        foods.saveCustom(rice)
        shopping.buy(rice, grams(500.0))
        val purchase = purchases().single()
        repeat(2) { shopping.undo(purchase) }
        assertTrue(extras().isEmpty())
        assertTrue(pantry.items.first().isEmpty())
    }

    @Test
    fun `AC-56-4 AC-57-5 AC-57-6 buys a supply without touching the foods`() = databaseTest {
        supplies.save(Supply(NEW_SUPPLY_ID, "Lejía", SupplySection.CLEANING, Stock.LOW))
        val before = supplies.supplies.first()
        shopping.buy(before.single())
        assertEquals(listOf(Stock.ENOUGH), supplies.supplies.first().map { it.stock })
        assertTrue(pantry.items.first().isEmpty())
        shopping.undo(purchases().single())
        assertEquals(before, supplies.supplies.first())
    }

    @Test
    fun `AC-57-6 AC-57-8 buys a note once and clears what was bought`() = databaseTest {
        listOf("Flores", "Pilas").forEach { shopping.addNote(it) }
        val (flowers, batteries) = shopping.notes.first()
        repeat(2) { shopping.buy(flowers) }
        shopping.removeNote(batteries.id)
        assertEquals(listOf("Flores"), purchases().map { it.name })
        shopping.undo(purchases().single())
        assertEquals(listOf("Flores"), shopping.notes.first().map { it.name })
        shopping.buy(shopping.notes.first().single())
        shopping.clearPurchases()
        assertTrue(purchases().isEmpty())
        assertTrue(shopping.notes.first().isEmpty())
    }
}
