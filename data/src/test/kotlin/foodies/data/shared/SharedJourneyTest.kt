package foodies.data.shared

import foodies.data.database.RoomFoodRepository
import foodies.data.database.RoomHouseholdRepository
import foodies.data.database.RoomMenuRepository
import foodies.data.database.RoomPantryRepository
import foodies.data.database.RoomProfileRepository
import foodies.data.database.RoomWeightRepository
import foodies.data.database.TestDatabase
import foodies.data.sync.FakeFamilyLink
import foodies.data.sync.Wifi
import foodies.data.sync.WifiFamilySync
import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.StoragePlace
import foodies.domain.household.FamilyCode
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.PlannedMeal
import foodies.domain.household.weekFrom
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.profile.Activity
import foodies.domain.profile.AppMode
import foodies.domain.profile.Body
import foodies.domain.profile.Profile
import foodies.domain.profile.Sex
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SharedJourneyTest {
    @get:Rule
    val cookStorage = TestDatabase()

    @get:Rule
    val anaStorage = TestDatabase()

    private val wifi = Wifi()
    private val code = FamilyCode.random()

    private inner class Phone(name: String, storage: TestDatabase) {
        private val database = storage.database
        val foods = RoomFoodRepository(database.foodDao())
        val menus = RoomMenuRepository(database.menuDao(), foods)
        val household = RoomHouseholdRepository(database.householdDao())
        val pantry = RoomPantryRepository(database.pantryDao(), foods)
        val profile = RoomProfileRepository(database.profileDao())
        val weights = RoomWeightRepository(database.weightDao())
        val shared = RoomSharedRepository(database, household)
        val sync = WifiFamilySync(FakeFamilyLink(code), household, shared, wifi.finderOf(name), 100.milliseconds)

        suspend fun waitForRice(grams: Double) = pantry.items.first { all -> all.sumOf { it.amount.grams } == grams }

        suspend fun waitForPlan(isReady: (PlannedMeal) -> Boolean) = household.plans.first { it.any(isReady) }

        suspend fun meal(moment: MealMoment) =
            weekFrom(moment.date, household.household.first(), household.plans.first(), menus.menus.first()).first().meals.first()
    }

    private val lunch = MealMoment(LocalDate.of(2026, 3, 2), HomeMeal.LUNCH)
    private val ana = Member(MemberId("ana"), "Ana")
    private val rice = Food(
        FoodId("rice"), "Arroz de casa", FoodCategory.GRAIN, MeasureUnit.GRAM, StoragePlace.PANTRY, FoodOrigin.PLANT,
        Nutrition(350.0, 7.0, 78.0, 1.0, 1.0), price = null, piece = null, source = null,
    )
    private val risotto = Menu(
        MenuId("risotto"), "Risotto", setOf(MealSlot.LUNCH), 20,
        listOf(MenuIngredient(rice, Amount.ofGrams(100.0))), listOf("Cocer"), isCustom = true,
    )

    @Test
    fun `FOOD-S-13 AC-60-1 AC-60-6 AC-61-2 two phones share the kitchen over the wifi`() = runBlocking(Dispatchers.Default) {
        withTimeout(30.seconds) {
            val cook = Phone("cook", cookStorage)
            val anaPhone = Phone("ana", anaStorage)
            cook.foods.saveCustom(rice)
            cook.menus.saveCustom(risotto)
            cook.pantry.save(PantryItem(NEW_ITEM_ID, rice, Amount.ofGrams(500.0)))
            anaPhone.household.change { it.save(ana) }
            val jobs = listOf(cook, anaPhone).map { launch { it.sync.run() } }
            anaPhone.waitForRice(500.0)
            cook.household.household.first { ana in it.members }
            cook.household.changePlan(lunch) { it.withDish(risotto.id).withSize(ana.id, 2) }
            anaPhone.waitForPlan { it.sizes.isNotEmpty() }
            anaPhone.pantry.cook(anaPhone.meal(lunch))
            cook.waitForRice(350.0)
            cook.waitForPlan { it.isCooked }
            cook.pantry.undoCooking(lunch)
            anaPhone.waitForRice(500.0)
            jobs.forEach { it.cancelAndJoin() }
        }
    }

    @Test
    fun `AC-41-5 AC-61-5 keeps the weight and the profile in the phone`() = runBlocking {
        val cook = Phone("cook", cookStorage)
        cook.profile.save(Profile(AppMode.DIET, Body(Sex.FEMALE, LocalDate.of(1990, 1, 1), heightCm = 165, Activity.LIGHT)))
        cook.weights.save(WeightEntry(LocalDate.of(2026, 3, 2), Weight(70_000)))
        cook.foods.saveCustom(rice)
        assertTrue(cook.shared.records.first().changes.isEmpty())
        cook.household.changePlan(lunch) { it.withSize(ana.id, -1) }
        assertEquals(listOf("meal"), cook.shared.records.first().changes.keys.map { it.kind })
    }
}
