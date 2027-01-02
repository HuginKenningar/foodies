package foodies.presentation.home

import foodies.domain.food.Amount
import foodies.domain.food.FoodField
import foodies.domain.food.MeasureUnit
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
    private val viewModel = ScanViewModel(products, catalog, FakeFoodRepository(rice, egg)) { "new" }
    private val step get() = viewModel.step.value

    private fun scan() {
        viewModel.start()
        viewModel.read(CODE)
    }

    private val editor get() = assertIs<ScanStep.Ready>(step).editor

    @Test
    fun `AC-53-2 opens a known product without asking the internet`() {
        products.known[barcode] = KnownProduct(egg, Amount.ofGrams(360.0), eggLabel)
        scan()
        assertEquals(PantryItemEditor(egg, amount = "360", barcode = barcode, product = factsOf(egg, eggLabel)), editor)
        assertEquals(eggLabel, editor.label)
        assertTrue(catalog.asked.isEmpty())
        viewModel.close()
        assertNull(step)
    }

    @Test
    fun `AC-53-3 lets the person choose when there is no answer`() {
        listOf(ProductLookup.Missing, ProductLookup.Unavailable).forEach { answer ->
            catalog.answer = answer
            scan()
            val choosing = assertIs<ScanStep.Choosing>(step)
            assertEquals(answer == ProductLookup.Unavailable, choosing.isOffline)
            assertTrue(choosing.foods.isEmpty())
            viewModel.search("hue")
            assertEquals("hue", assertIs<ScanStep.Choosing>(step).query)
            assertEquals(listOf(egg), assertIs<ScanStep.Choosing>(step).foods)
            viewModel.choose(egg)
            assertEquals(PantryItemEditor(egg, barcode = barcode, product = blankFacts(egg)), editor)
            scan()
            viewModel.choose(egg.copy(source = null))
            assertTrue(editor.isOwnFood)
        }
    }

    @Test
    fun `AC-53-4 offers to create the food`() {
        catalog.answer = ProductLookup.Missing
        scan()
        viewModel.search("none")
        viewModel.search("")
        assertEquals(listOf(rice, egg), assertIs<ScanStep.Choosing>(step).foods)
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
        catalog.answer = ProductLookup.Missing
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
    fun `AC-53-9 asks for the label of a known food without one`() {
        val stock = food("stock", "Caldo").copy(source = "table")
        products.known[barcode] = KnownProduct(stock, Amount.ofGrams(1000.0))
        val nutrients = listOf(FoodField.KCAL, FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT).associateWith { 1.0 }
        catalog.answer = ProductLookup.Found(label.copy(nutrients = nutrients))
        scan()
        assertEquals(FoodLabel(label.name, Nutrition(1.0, 1.0, 1.0, 1.0, 0.0)), editor.label)
        assertEquals(stock, editor.food)
        listOf(ProductLookup.Unavailable, ProductLookup.Found(label.copy(unit = MeasureUnit.MILLILITER))).forEach {
            catalog.answer = it
            scan()
            assertEquals(blankFacts(stock), editor.product)
            assertEquals(stock.nutrition, editor.nutrition)
        }
    }

    @Test
    fun `AC-53-2 opens a known product that is its own food`() {
        val own = rice.copy(source = null)
        products.known[barcode] = KnownProduct(own, Amount.ofGrams(50.0))
        scan()
        assertTrue(editor.isOwnFood)
        assertEquals(own, editor.storedFood)
        assertTrue(catalog.asked.isEmpty())
    }

    @Test
    fun `AC-53-1 AC-53-4 opens the card of a new product`() {
        catalog.answer = ProductLookup.Found(ProductLabel("Stevia", pack = Amount.ofGrams(50.0)))
        scan()
        assertEquals(listOf("Stevia", "50", "new"), listOf(editor.name, editor.amount, editor.food.id.value))
        assertTrue(editor.isOwnFood)
        assertEquals(barcode, editor.barcode)
        assertNull(editor.toItem())
        catalog.answer = ProductLookup.Found(ProductLabel("Stevia"))
        scan()
        assertEquals("", editor.amount)
    }

    @Test
    fun `AC-53-12 does not ask for the nutrition when only meals are used`() {
        catalog.answer = ProductLookup.Found(ProductLabel("Stevia", pack = Amount.ofGrams(50.0)))
        val simple = ScanViewModel(products, catalog, FakeFoodRepository(), skipsNutrition = true)
        simple.start()
        simple.read(CODE)
        assertEquals("Stevia", assertIs<ScanStep.Ready>(simple.step.value).editor.toItem()?.name)
    }

    @Test
    fun `AC-53-13 opens the card linked to the food of the same name`() {
        scan()
        assertEquals(rice, editor.food)
        assertEquals("1000", editor.amount)
        assertEquals("Arroz Sample", editor.name)
        assertEquals("new", editor.keepApart().food.id.value)
    }
}
