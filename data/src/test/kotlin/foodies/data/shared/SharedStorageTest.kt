package foodies.data.shared

import foodies.data.database.RoomFoodRepository
import foodies.data.database.RoomHouseholdRepository
import foodies.data.database.RoomMenuRepository
import foodies.data.database.RoomPantryRepository
import foodies.data.database.RoomShoppingRepository
import foodies.data.database.RoomSupplyRepository
import foodies.data.database.TestDatabase
import foodies.data.database.databaseTest
import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.StoragePlace
import foodies.domain.household.DeviceId
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.SharedKey
import foodies.domain.household.Version
import foodies.domain.household.Versioned
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.product.FoodLabel
import foodies.domain.supply.NEW_SUPPLY_ID
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySection
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SharedStorageTest {
    @get:Rule
    val oneStorage = TestDatabase()

    @get:Rule
    val twoStorage = TestDatabase()

    private class Phone(storage: TestDatabase) {
        val foods = RoomFoodRepository(storage.database.foodDao())
        val menus = RoomMenuRepository(storage.database.menuDao(), foods)
        val household = RoomHouseholdRepository(storage.database.householdDao())
        val pantry = RoomPantryRepository(storage.database.pantryDao(), foods)
        val supplies = RoomSupplyRepository(storage.database.supplyDao()) { emptyList() }
        val shopping = RoomShoppingRepository(storage.database.shoppingDao(), foods)
        val shared = RoomSharedRepository(storage.database, household)

        suspend fun records() = shared.records.first()
    }

    private val one by lazy { Phone(oneStorage) }
    private val two by lazy { Phone(twoStorage) }
    private val lunch = MealMoment(LocalDate.of(2026, 3, 2), HomeMeal.LUNCH)
    private val rice = Food(
        FoodId("rice"), "Arroz de casa", FoodCategory.GRAIN, MeasureUnit.GRAM, StoragePlace.PANTRY, FoodOrigin.PLANT,
        Nutrition(350.0, 7.0, 78.0, 1.0, 1.0), price = null, piece = null, source = null,
    )
    private val risotto = Menu(
        MenuId("risotto"), "Risotto", setOf(MealSlot.LUNCH), 20,
        listOf(MenuIngredient(rice, Amount.ofGrams(90.0))), listOf("Cocer"), isCustom = true,
    )
    private val label = FoodLabel("Arroz redondo", Nutrition(345.0, 6.5, 77.0, 0.8, 1.2))

    private suspend fun Phone.receive(other: Phone) = shared.merge(other.records().changes)

    private suspend fun exchange() {
        two.receive(one)
        one.receive(two)
        assertEquals(one.records().changes, two.records().changes)
    }

    private suspend fun Phone.storeRice(grams: Double) {
        foods.saveCustom(rice)
        pantry.save(PantryItem(NEW_ITEM_ID, rice, Amount.ofGrams(grams), label = label))
    }

    private suspend fun Phone.storeSoap(stock: Stock) =
        supplies.save(Supply(NEW_SUPPLY_ID, if (this === one) "Lejía" else "lejia", SupplySection.CLEANING, stock))

    private suspend fun Phone.grams() = pantry.items.first().map { it.amount.grams }

    @Test
    fun `AC-60-1 AC-60-2 AC-60-3 AC-60-4 joins what both phones had`() = databaseTest {
        one.storeRice(500.0)
        one.storeSoap(Stock.LOW)
        one.shopping.addNote("Flores")
        two.storeSoap(Stock.OUT)
        two.shopping.addNote("Pilas")
        two.foods.saveCustom(rice.copy(id = FoodId("private")))
        exchange()
        listOf(one, two).forEach { phone ->
            val item = phone.pantry.items.first().single()
            assertEquals(Triple(rice, 500.0, label), Triple(item.food, item.amount.grams, item.label))
            assertEquals(1, phone.supplies.supplies.first().size)
            assertEquals(setOf("Flores", "Pilas"), phone.shopping.notes.first().map { it.name }.toSet())
        }
        assertEquals(listOf(rice), one.foods.foods.first())
    }

    @Test
    fun `AC-60-1 reflects what is changed and deleted`() = databaseTest {
        one.storeRice(500.0)
        one.storeSoap(Stock.LOW)
        one.shopping.addNote("Flores")
        one.shopping.add(rice, Amount.ofGrams(100.0))
        exchange()
        two.shopping.buy(rice, Amount.ofGrams(1000.0))
        two.shopping.buy(two.shopping.notes.first().single())
        two.supplies.delete(two.supplies.supplies.first().single().id)
        exchange()
        assertEquals(setOf(500.0, 1000.0), one.grams().toSet())
        val left = one.shopping.extras.first() + one.shopping.notes.first() + one.supplies.supplies.first()
        assertEquals(emptyList(), left)
        one.shopping.undo(one.shopping.purchases.first().last())
        one.shopping.clearPurchases()
        exchange()
        assertEquals(listOf(500.0), two.grams())
        assertTrue(two.shopping.purchases.first().isEmpty())
        assertEquals(listOf(100.0), two.shopping.extras.first().map { it.amount.grams })
    }

    @Test
    fun `AC-60-4 AC-60-6 cooks in one phone and undoes it in the other`() = databaseTest {
        one.storeRice(500.0)
        one.menus.saveCustom(risotto)
        one.menus.saveCustom(risotto.copy(id = MenuId("unused")))
        one.household.changePlan(lunch) { it.withDish(risotto.id) }
        exchange()
        assertEquals(listOf(risotto), two.menus.menus.first())
        two.pantry.cook(MealAtHome(two.household.plans.first().single(), menus = listOf(risotto)))
        exchange()
        assertEquals(listOf(410.0), one.grams())
        assertTrue(one.household.plans.first().single().isCooked)
        one.pantry.undoCooking(lunch)
        exchange()
        assertEquals(listOf(500.0), two.grams())
        two.household.changePlan(lunch) { it.withoutDish(risotto.id) }
        exchange()
        assertTrue(one.household.plans.first().isEmpty())
        assertEquals(2, one.menus.menus.first().size)
    }

    @Test
    fun `AC-60-5 the latest change wins in both phones`() = databaseTest {
        one.storeSoap(Stock.LOW)
        exchange()
        two.storeSoap(Stock.ENOUGH)
        one.storeSoap(Stock.OUT)
        one.records()
        one.storeSoap(Stock.LOW)
        exchange()
        assertEquals(listOf(Stock.LOW), two.supplies.supplies.first().map { it.stock })
    }

    @Test
    fun `AC-52-5 discards contents that it does not understand`() = databaseTest {
        one.storeRice(500.0)
        one.menus.saveCustom(risotto)
        one.household.changePlan(lunch) { it.withDish(risotto.id) }
        one.pantry.cook(MealAtHome(one.household.plans.first().single(), menus = listOf(risotto)))
        one.shopping.buy(rice, Amount.ofGrams(10.0))
        one.storeSoap(Stock.LOW)
        one.shopping.buy(one.supplies.supplies.first().single())
        val good = one.records().contents
        val damages = listOf(
            "PANTRY" to "SHELF", "\"isCustom\":true" to "\"isCustom\":false", "LUNCH" to "BRUNCH", "LOW" to "HIGH",
            "\"expiryDay\":null" to "\"expiryDay\":${Long.MAX_VALUE}", "{" to "[", "\"id\":" to "\"future\":1,\"id\":",
            "\"pantryItemId\":" to "\"pantryItemId\":null,\"odd\":",
        )
        val version = Version(1, DeviceId("odd"))
        damages.forEach { (old, new) ->
            val bad = good.filterValues { old in it }.mapValues { Versioned(it.value.replaceFirst(old, new), version) }
            assertTrue(bad.isNotEmpty(), old)
            assertTrue(two.shared.readable(bad).size < bad.size, old)
        }
        val odd = mapOf(
            SharedKey("future", "1") to Versioned("{}", version),
            SharedKey("future", "2") to Versioned(null, version),
            SharedKey("food", "rice") to Versioned(null, version),
            SharedKey("pantry", "1") to Versioned(good.getValue(good.keys.first { it.kind == "pantry" }), version),
        )
        two.shared.merge(odd)
        assertEquals(emptyMap(), two.records().changes)
    }
}
