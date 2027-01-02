package foodies.presentation.home

import foodies.domain.food.Amount
import foodies.domain.food.FoodField
import foodies.domain.food.Nutrition
import foodies.domain.product.Barcode
import foodies.domain.product.FoodLabel
import foodies.domain.product.KnownProduct
import foodies.domain.product.ProductLabel
import foodies.domain.product.ProductLookup
import foodies.presentation.FakeFoodRepository
import foodies.presentation.FakeProductCatalog
import foodies.presentation.FakeProductRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred

private const val CODE = "3017620422003"

class ScanViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz")
    private val egg = food("egg", "Huevo")
    private val barcode = checkNotNull(Barcode.parse(CODE))
    private val products = FakeProductRepository()
    private val label = ProductLabel("Arroz Sample", pack = Amount.ofGrams(1000.0))
    private val eggLabel = FoodLabel("Huevos", egg.nutrition)
    private val catalog = FakeProductCatalog(ProductLookup.Found(label))
    private val viewModel = ScanViewModel(products, catalog, FakeFoodRepository(rice, egg))
    private val step get() = viewModel.step.value

    private fun scan() {
        viewModel.start()
        viewModel.read(CODE)
    }

    @Test
    fun `AC-53-1 proposes the food and the pack of a new product`() {
        scan()
        val choosing = assertIs<ScanStep.Choosing>(step)
        assertEquals(label, choosing.label)
        assertEquals(listOf(rice), choosing.foods)
        viewModel.choose(rice)
        assertEquals(ScanStep.Ready(PantryItemEditor(rice, amount = "1000", barcode = barcode)), step)
        viewModel.close()
        assertNull(step)
    }

    @Test
    fun `AC-53-2 opens a known product without asking the internet`() {
        products.known[barcode] = KnownProduct(egg, Amount.ofGrams(360.0), eggLabel)
        scan()
        assertEquals(ScanStep.Ready(PantryItemEditor(egg, amount = "360", barcode = barcode, label = eggLabel)), step)
        assertTrue(catalog.asked.isEmpty())
        viewModel.correct(barcode)
        assertIs<ScanStep.Choosing>(step)
        assertEquals(listOf(barcode), catalog.asked)
    }

    @Test
    fun `AC-53-3 lets the person choose when there is no answer`() {
        listOf(ProductLookup.Missing, ProductLookup.Unavailable).forEach { answer ->
            catalog.answer = answer
            scan()
            val choosing = assertIs<ScanStep.Choosing>(step)
            assertEquals(answer, choosing.lookup)
            assertNull(choosing.label)
            assertTrue(choosing.foods.isEmpty())
            viewModel.search("hue")
            assertEquals("hue", assertIs<ScanStep.Choosing>(step).query)
            assertEquals(listOf(egg), assertIs<ScanStep.Choosing>(step).foods)
            viewModel.choose(egg)
            assertEquals(ScanStep.Ready(PantryItemEditor(egg, barcode = barcode)), step)
        }
    }

    @Test
    fun `AC-53-4 offers to create the food`() {
        scan()
        viewModel.search("none")
        viewModel.search("")
        assertEquals(listOf(rice), assertIs<ScanStep.Choosing>(step).foods)
        viewModel.create()
        assertTrue(assertIs<ScanStep.Choosing>(step).isCreating)
    }

    @Test
    fun `AC-53-6 AC-53-7 accepts a written number only when it is valid`() {
        viewModel.submit()
        viewModel.search("a")
        viewModel.create()
        viewModel.choose(rice)
        viewModel.read(CODE)
        assertNull(step)
        viewModel.start()
        viewModel.read("123")
        assertEquals(ScanStep.Reading(), step)
        viewModel.changeText("123")
        viewModel.submit()
        assertEquals(ScanStep.Reading("123", isWrong = true), step)
        viewModel.changeText(CODE)
        viewModel.submit()
        assertIs<ScanStep.Choosing>(step)
        viewModel.read(CODE)
        assertEquals(listOf(barcode), catalog.asked)
    }

    @Test
    fun `stops waiting when the sheet is closed`() {
        val gate = CompletableDeferred<Unit>()
        catalog.gate = gate
        scan()
        assertEquals(ScanStep.Searching, step)
        viewModel.close()
        gate.complete(Unit)
        assertNull(step)
    }

    @Test
    fun `AC-53-9 keeps the nutrition of the label`() {
        val stock = food("stock", "Caldo").copy(source = "table")
        val nutrients = listOf(FoodField.KCAL, FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT).associateWith { 1.0 }
        val facts = FoodLabel(label.name, Nutrition(1.0, 1.0, 1.0, 1.0, 0.0))
        catalog.answer = ProductLookup.Found(label.copy(nutrients = nutrients))
        val ready = ScanStep.Ready(PantryItemEditor(stock, amount = "1000", barcode = barcode, label = facts))
        scan()
        viewModel.choose(stock)
        assertEquals(ready, step)
        products.known[barcode] = KnownProduct(stock, Amount.ofGrams(1000.0))
        scan()
        assertEquals(ready, step)
        catalog.answer = ProductLookup.Unavailable
        scan()
        assertEquals(ready.copy(ready.editor.copy(label = null)), step)
        products.known[barcode] = KnownProduct(stock, Amount.ofGrams(1000.0), facts)
        scan()
        assertEquals(ready, step)
        products.known[barcode] = KnownProduct(stock.copy(source = null), Amount.ofGrams(1000.0))
        scan()
        assertNull(assertIs<ScanStep.Ready>(step).editor.label)
        assertEquals(3, catalog.asked.size)
    }
}
