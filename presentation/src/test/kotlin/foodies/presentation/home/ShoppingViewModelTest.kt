package foodies.presentation.home

import foodies.domain.food.Amount
import foodies.domain.food.toText
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.household.PlannedDish
import foodies.domain.household.PlannedMeal
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySection
import foodies.domain.supply.SupplySuggestion
import foodies.presentation.FakeFoodRepository
import foodies.presentation.FakeHouseholdRepository
import foodies.presentation.FakeMenuRepository
import foodies.presentation.FakePantryRepository
import foodies.presentation.FakeShoppingRepository
import foodies.presentation.FakeSupplyRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.menu
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ShoppingViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz")
    private val milk = food("milk", "Leche")
    private val risotto = menu("risotto", rice, grams = 200.0)
    private val bleach = SupplySuggestion("Lejía", SupplySection.CLEANING)
    private val household = FakeHouseholdRepository()
    private val pantry = FakePantryRepository(household)
    private val supplies = FakeSupplyRepository(bleach)
    private val shopping = FakeShoppingRepository(pantry, supplies)
    private val viewModel = ShoppingViewModel(
        shopping, supplies, pantry, household, FakeMenuRepository(risotto), FakeFoodRepository(rice, milk), sampleToday,
    )
    private val state get() = viewModel.state.value
    private val amounts get() = state.list.foods.map { it.food.name to it.amount.toText() }

    private suspend fun plan(daysFromToday: Long) =
        household.save(PlannedMeal(MealMoment(sampleToday.plusDays(daysFromToday), HomeMeal.LUNCH), listOf(PlannedDish(risotto.id))))

    @Test
    fun `AC-57-1 lists what is missing for the next seven days and the supplies`() = observing(viewModel.state) {
        assertTrue(state.list.isEmpty)
        listOf(-1L, 0L, 6L, 7L).forEach { plan(it) }
        supplies.save(Supply(5, "Jabón", SupplySection.TOILETRY, Stock.LOW))
        supplies.save(Supply(6, "Velas", SupplySection.CLEANING))
        assertEquals(listOf("Arroz" to "400"), amounts)
        assertEquals(listOf("Jabón"), state.list.supplies.map { it.name })
    }

    @Test
    fun `AC-57-2 AC-57-3 adds a food by hand`() = observing(viewModel.state) {
        plan(0)
        assertTrue(state.matches.foods.isEmpty())
        viewModel.search("arr")
        assertEquals(listOf(rice), state.matches.foods)
        viewModel.choose(rice)
        assertNull(state.query)
        viewModel.confirm()
        assertEquals(listOf("Arroz" to "200"), amounts)
        viewModel.changeAmount("300")
        viewModel.confirm()
        assertNull(state.editor)
        assertEquals(listOf("Arroz" to "500"), amounts)
        viewModel.open(state.list.foods.single())
        viewModel.removeExtra()
        assertEquals(listOf("Arroz" to "200"), amounts)
    }

    @Test
    fun `AC-57-2 adds supplies and anything else`() = observing(viewModel.state) {
        supplies.save(Supply(5, "Jabón", SupplySection.TOILETRY))
        viewModel.search("")
        assertFalse(state.canAddNote)
        viewModel.addNote()
        assertEquals(listOf("Jabón", "Lejía"), state.matches.supplies.map { it.name })
        state.matches.supplies.forEach(viewModel::choose)
        assertEquals(listOf("Jabón", "Lejía"), state.list.supplies.map { it.name })
        viewModel.search(" Flores ")
        assertTrue(state.canAddNote)
        assertTrue(state.matches.supplies.isEmpty())
        viewModel.addNote()
        assertNull(state.query)
        assertFalse(state.canAddNote)
        assertEquals(listOf("Flores"), state.list.notes.map { it.name })
        viewModel.addNote()
        viewModel.remove(state.list.notes.single())
        assertTrue(state.list.notes.isEmpty())
    }

    @Test
    fun `AC-57-4 AC-57-7 buys another amount and keeps what is still missing`() = observing(viewModel.state) {
        plan(0)
        viewModel.open(state.list.foods.single())
        assertEquals("200", state.editor?.amount)
        viewModel.changeAmount("150")
        viewModel.confirm()
        assertEquals(listOf(Amount.ofGrams(150.0)), pantry.items.value.map { it.amount })
        assertEquals(listOf("Arroz" to "50"), amounts)
        viewModel.buy(state.list.foods.single())
        assertTrue(state.list.isEmpty)
        assertEquals(listOf("Arroz", "Arroz"), state.purchases.map { it.name })
    }

    @Test
    fun `AC-57-5 AC-57-6 AC-57-8 buys undoes and clears`() = observing(viewModel.state) {
        supplies.save(Supply(5, "Jabón", SupplySection.TOILETRY, Stock.OUT))
        shopping.addNote("Flores")
        viewModel.buy(state.list.supplies.single())
        viewModel.buy(state.list.notes.single())
        assertEquals(Stock.ENOUGH, supplies.supplies.value.single().stock)
        assertEquals(listOf("Jabón", "Flores"), state.purchases.map { it.name })
        viewModel.undo(state.purchases.first())
        assertEquals(listOf("Flores"), state.purchases.map { it.name })
        viewModel.clearPurchases()
        assertTrue(state.purchases.isEmpty())
    }

    @Test
    fun `does nothing without an open food and starts today`() {
        val current = ShoppingViewModel(shopping, supplies, pantry, household, FakeMenuRepository(), FakeFoodRepository())
        observing(current.state) {
            current.changeAmount("1")
            current.confirm()
            current.removeExtra()
            current.close()
            assertTrue(current.state.value.list.isEmpty)
        }
    }
}
