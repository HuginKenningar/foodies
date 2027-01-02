package foodies.data.database

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Portions
import foodies.domain.food.StoragePlace
import foodies.domain.household.DeviceId
import foodies.domain.household.HomeMeal
import foodies.domain.household.Household
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.PlannedDish
import foodies.domain.household.PlannedMeal
import foodies.domain.household.UsualMeal
import foodies.domain.menu.Diet
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.product.Barcode
import foodies.domain.product.FoodLabel
import foodies.domain.product.KnownProduct
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeStorageTest {
    @get:Rule
    val storage = TestDatabase()

    private val foods = RoomFoodRepository(storage.database.foodDao())
    private val household = RoomHouseholdRepository(storage.database.householdDao())
    private val pantry = RoomPantryRepository(storage.database.pantryDao(), foods)
    private val monday = LocalDate.of(2026, 3, 2)
    private val lunch = MealMoment(monday, HomeMeal.LUNCH)
    private val ana = Member(MemberId("ana"), "Ana", Diet.FISH, setOf(UsualMeal(DayOfWeek.MONDAY, HomeMeal.LUNCH)))
    private val leo = Member(MemberId("leo"), "Leo", usualMeals = emptySet())
    private val rice = Food(
        FoodId("rice"), "Arroz", FoodCategory.GRAIN, MeasureUnit.GRAM, StoragePlace.PANTRY, FoodOrigin.PLANT,
        Nutrition(350.0, 7.0, 78.0, 1.0, 1.0), price = null, piece = null, source = null,
    )
    private val label = FoodLabel("Arroz redondo", Nutrition(345.0, 6.5, 77.0, 0.8, 1.2))
    private val dish = Menu(
        MenuId("rice"), "Arroz", setOf(MealSlot.LUNCH), 20,
        listOf(MenuIngredient(rice, Amount.ofGrams(90.0))), emptyList(), isCustom = true,
    )
    private val meal = MealAtHome(PlannedMeal(lunch, listOf(PlannedDish(dish.id)), guests = 4), menus = listOf(dish))

    @Test
    fun `AC-53-2 AC-53-3 AC-53-15 remembers the food of each barcode`() = databaseTest {
        val products = RoomProductRepository(storage.database.productDao(), foods)
        val barcode = checkNotNull(Barcode.parse("3017620422003"))
        foods.saveCustom(rice)
        assertNull(products.find(barcode))
        products.remember(barcode, KnownProduct(rice, Amount.ofGrams(1000.0)))
        products.remember(barcode, KnownProduct(rice, Amount.ofGrams(500.0), label))
        assertEquals(KnownProduct(rice, Amount.ofGrams(500.0), label), products.find(barcode))
        val corrected = label.copy(nutrition = Nutrition(350.0, 7.0, 78.0, 1.0, 2.0))
        products.correct(rice.id, corrected.copy(name = "Otro"))
        assertEquals(label, products.find(barcode)?.label)
        products.correct(rice.id, corrected)
        assertEquals(corrected, products.find(barcode)?.label)
        foods.deleteCustom(rice.id)
        assertNull(products.find(barcode))
    }

    private suspend fun items() = pantry.items.first()

    private suspend fun store(grams: Double, expiresOn: LocalDate? = null) {
        foods.saveCustom(rice)
        pantry.save(PantryItem(NEW_ITEM_ID, rice, Amount.ofGrams(grams), expiresOn = expiresOn))
    }

    @Test
    fun `AC-39-1 AC-40-1 stores the family and its exceptions`() = databaseTest {
        household.change { it.save(ana).save(leo) }
        household.change { it.setHome(ana.id, lunch, isHome = false).remove(leo.id) }
        val stored = household.household.first()
        assertEquals(listOf(ana), stored.members)
        assertFalse(stored.isHome(ana, lunch))
        assertEquals(mapOf(stored.device to 4L), stored.known)
    }

    @Test
    fun `AC-41-2 keeps the versions of every change`() = databaseTest {
        val other = Household(DeviceId("other")).save(ana).setHome(ana.id, lunch, isHome = true).remove(leo.id)
        household.change { it.merge(other.changes) }
        val stored = household.household.first()
        assertEquals(other.changes, stored.changes)
        assertEquals(stored.device, household.household.first().device)
    }

    @Test
    fun `AC-59-3 AC-59-4 AC-61-1 stores the dishes of a meal and who eats them`() = databaseTest {
        val plan = PlannedMeal(
            moment = lunch,
            dishes = listOf(PlannedDish(MenuId("rice")), PlannedDish(MenuId("fish"), guests = 1), PlannedDish(MenuId("soup"))),
            guests = 2,
            choices = mapOf(ana.id to MenuId("soup"), leo.id to MenuId("fish")),
            sizes = mapOf(ana.id to Portions.of(0.75)),
            guestSizes = mapOf(MenuId("rice") to Portions.of(1.5)),
        )
        household.changePlan(lunch) { it }
        household.changePlan(lunch.copy(meal = HomeMeal.DINNER)) { it }
        household.changePlan(lunch) { plan }
        assertEquals(setOf(plan, PlannedMeal(lunch.copy(meal = HomeMeal.DINNER))), household.plans.first().toSet())
    }

    @Test
    fun `AC-35-1 AC-53-9 stores the pantry and protects its foods`() = databaseTest {
        store(grams = 500.0, expiresOn = monday)
        val item = items().single()
        assertEquals(PantryItem(item.id, rice, Amount.ofGrams(500.0), StoragePlace.PANTRY, monday), item)
        pantry.save(item.copy(amount = Amount.ofGrams(20.0), place = StoragePlace.FREEZER, label = label))
        assertEquals(StoragePlace.FREEZER to label, items().single().run { place to this.label })
        assertFalse(foods.deleteCustom(rice.id))
        pantry.delete(item.id)
        assertTrue(foods.deleteCustom(rice.id))
    }

    @Test
    fun `AC-37-1 AC-37-3 cooks and gives back exactly the same`() = databaseTest {
        store(grams = 500.0)
        val before = items()
        pantry.cook(meal)
        assertEquals(140.0, items().single().amount.grams)
        assertEquals(listOf(meal.plan.copy(isCooked = true)), household.plans.first())
        pantry.undoCooking(lunch)
        assertEquals(before, items())
        assertFalse(household.plans.first().single().isCooked)
        pantry.undoCooking(lunch)
        assertEquals(before, items())
    }

    @Test
    fun `AC-37-2 AC-37-3 stops at zero and restores a deleted item`() = databaseTest {
        store(grams = 300.0, expiresOn = monday)
        val before = items()
        pantry.cook(meal)
        assertTrue(items().single().isUsedUp)
        pantry.delete(before.single().id)
        pantry.undoCooking(lunch)
        assertEquals(before, items())
        pantry.cook(meal.copy(menus = emptyList()))
        assertEquals(before, items())
    }
}
