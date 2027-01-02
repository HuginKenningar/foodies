package foodies.presentation.home

import foodies.domain.food.Amount
import foodies.domain.food.FoodField
import foodies.domain.food.Nutrition
import foodies.domain.food.StoragePlace
import foodies.domain.pantry.PantryItem
import foodies.domain.product.Barcode
import foodies.domain.product.FoodLabel
import foodies.domain.product.KnownProduct
import foodies.presentation.FakeFoodRepository
import foodies.presentation.FakeHouseholdRepository
import foodies.presentation.FakeMenuRepository
import foodies.presentation.FakePantryRepository
import foodies.presentation.FakeProductRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.ana
import foodies.presentation.food
import foodies.presentation.leo
import foodies.presentation.menu
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PantryViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz")
    private val egg = food("egg", "Huevo")
    private val pantry = FakePantryRepository()
    private val products = FakeProductRepository()
    private val viewModel = PantryViewModel(pantry, FakeFoodRepository(rice, egg), products, sampleToday)
    private val state get() = viewModel.state.value

    @Test
    fun `AC-35-1 adds foods and shows first what expires`() = observing(viewModel.state) {
        assertTrue(state.foods.isEmpty())
        viewModel.search("arr")
        assertEquals(listOf(rice), state.foods)
        viewModel.choose(rice)
        assertNull(state.query)
        viewModel.save()
        assertEquals(true, state.editor?.isNew)
        viewModel.change { copy(amount = "500") }
        viewModel.save()
        assertNull(state.editor)
        viewModel.choose(egg)
        viewModel.change { copy(amount = "120", place = StoragePlace.FRIDGE, expiresOn = sampleToday.plusDays(3)) }
        viewModel.save()
        val eggs = PantryItem(2, egg, Amount.ofGrams(120.0), StoragePlace.FRIDGE, sampleToday.plusDays(3))
        assertEquals(listOf(eggs, PantryItem(1, rice, Amount.ofGrams(500.0))), state.items)
    }

    @Test
    fun `AC-53-2 remembers the scanned product when it is saved`() = observing(viewModel.state) {
        val barcode = checkNotNull(Barcode.parse("3017620422003"))
        viewModel.open(PantryItemEditor(rice, barcode = barcode))
        viewModel.save()
        assertTrue(products.known.isEmpty())
        viewModel.change { copy(amount = "500") }
        viewModel.save()
        assertEquals(mapOf(barcode to KnownProduct(rice, Amount.ofGrams(500.0))), products.known)
        assertEquals(listOf(PantryItem(1, rice, Amount.ofGrams(500.0))), state.items)
    }

    @Test
    fun `edits and deletes an item`() = observing(viewModel.state) {
        val item = PantryItem(1, rice, Amount.ofGrams(500.0), StoragePlace.FREEZER, sampleToday)
        pantry.save(item)
        viewModel.edit(item)
        val editor = assertNotNull(state.editor)
        assertEquals(PantryItemEditor(rice, 1, "500", StoragePlace.FREEZER, sampleToday), editor)
        viewModel.save()
        assertEquals(listOf(item), state.items)
        viewModel.edit(item)
        assertFalse(editor.isNew)
        viewModel.edit(item.copy(amount = Amount(0)))
        assertEquals("", state.editor?.amount)
        viewModel.close()
        viewModel.change { copy(amount = "1") }
        viewModel.save()
        viewModel.delete()
        assertEquals(listOf(item), state.items)
        viewModel.edit(item)
        viewModel.delete()
        assertTrue(state.items.isEmpty())
        assertNull(state.editor)
    }

    @Test
    fun `AC-36-1 separates the menus that can be cooked`() {
        val household = FakeHouseholdRepository()
        val items = FakePantryRepository(household, PantryItem(1, rice, Amount.ofGrams(200.0)))
        val risotto = menu("risotto", rice, grams = 100.0)
        val cookable = CookableViewModel(items, FakeMenuRepository(risotto, menu("omelette", egg)), household)
        observing(cookable.state) {
            assertEquals(1, cookable.state.value.servings)
            assertEquals(listOf("risotto"), cookable.state.value.ready.map { it.menu.name })
            assertEquals(listOf("omelette"), cookable.state.value.almost.map { it.menu.name })
            listOf(ana, leo).forEach { member -> household.change { it.save(member) } }
            assertEquals(2, cookable.state.value.servings)
            cookable.changeServings(1)
            assertEquals(3, cookable.state.value.servings)
            assertTrue(cookable.state.value.ready.isEmpty())
            cookable.changeServings(-9)
            assertEquals(1, cookable.state.value.servings)
        }
    }

    @Test
    fun `uses the current day`() {
        val current = PantryViewModel(pantry, FakeFoodRepository(), products)
        observing(current.state) { assertTrue(current.state.value.items.isEmpty()) }
    }

    @Test
    fun `AC-35-2 AC-53-15 shows and corrects the values of the label`() = observing(viewModel.state) {
        val facts = FoodLabel("Caldo", Nutrition(5.0, 0.3, 0.5, 0.2, 0.0))
        val barcode = checkNotNull(Barcode.parse("3017620422003"))
        viewModel.choose(rice)
        assertEquals(rice.nutrition, state.editor?.nutrition)
        assertNull(state.editor?.total)
        viewModel.open(PantryItemEditor(rice, amount = "1000", barcode = barcode, product = factsOf(rice, facts)))
        assertEquals(facts.nutrition, state.editor?.nutrition)
        assertEquals(50, state.editor?.total?.wholeKcal)
        viewModel.save()
        viewModel.edit(state.items.single())
        assertEquals(facts, state.editor?.label)
        viewModel.change { write(FoodField.KCAL, "6") }
        viewModel.save()
        assertEquals(6, state.items.single().label?.nutrition?.wholeKcal)
        assertEquals(6, products.known.getValue(barcode).label?.nutrition?.wholeKcal)
    }

    @Test
    fun `AC-53-13 looks for the food it counts as`() = observing(viewModel.state) {
        viewModel.open(PantryItemEditor(rice, amount = "5", product = blankFacts(rice)))
        viewModel.search("")
        viewModel.close()
        assertNull(state.query)
        assertEquals(rice, state.editor?.food)
        viewModel.search("")
        viewModel.choose(egg)
        assertNull(state.query)
        assertEquals(egg, state.editor?.food)
        assertEquals("5", state.editor?.amount)
        viewModel.close()
        assertNull(state.editor)
    }
}
