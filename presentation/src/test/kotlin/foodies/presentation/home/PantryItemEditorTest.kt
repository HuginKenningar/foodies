package foodies.presentation.home

import foodies.domain.food.Amount
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodField
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.StoragePlace
import foodies.domain.food.withNutrients
import foodies.domain.product.Barcode
import foodies.domain.product.KnownProduct
import foodies.presentation.FakeFoodRepository
import foodies.presentation.FakePantryRepository
import foodies.presentation.FakeProductRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class PantryItemEditorTest : ViewModelTest() {
    private val barcode = checkNotNull(Barcode.parse("3017620422003"))
    private val nutrients =
        mapOf(FoodField.KCAL to 120.0, FoodField.PROTEIN to 5.0, FoodField.CARBS to 20.0, FoodField.FAT to 2.0)
    private val rice = food("rice", "Arroz")
    private val plain = PantryItemEditor(rice)

    private fun editorOf(nutrients: Map<FoodField, Double>, amount: String = "200"): PantryItemEditor {
        val draft = FoodDraft(mapOf(FoodField.NAME to "Zumbalina")).withNutrients(nutrients)
        val id = FoodId("new")
        return PantryItemEditor(
            draft.toPartialFood(id), amount = amount, barcode = barcode, product = ProductFacts(draft, id, isOwnFood = true),
        )
    }

    @Test
    fun `AC-53-1 fills the card with the label`() {
        val editor = editorOf(nutrients)
        assertEquals(false, editor.product?.showsFields)
        assertEquals(120, editor.nutrition?.wholeKcal)
        assertEquals(240, editor.total?.wholeKcal)
        val item = assertNotNull(editor.copy(place = StoragePlace.FREEZER).chooseOrigin(FoodOrigin.MEAT).toItem())
        assertEquals(listOf<Any>("Zumbalina", FoodOrigin.MEAT, StoragePlace.FREEZER), item.food.run { listOf(name, origin, place) })
        assertNull(editorOf(nutrients, amount = "").toItem())
    }

    @Test
    fun `AC-53-12 asks for what the label does not say`() {
        val editor = editorOf(nutrients - FoodField.KCAL)
        assertEquals(true, editor.product?.showsFields)
        assertNull(editor.nutrition)
        assertNull(editor.total)
        assertNull(editor.toItem())
        val written = editor.write(FoodField.KCAL, "0")
        assertEquals(0, written.toItem()?.food?.nutrition?.wholeKcal)
        assertEquals(true, written.product?.showsFields)
    }

    @Test
    fun `AC-53-13 counts as another food when the person says so`() {
        val linked = editorOf(nutrients).countAs(rice)
        assertFalse(linked.isOwnFood)
        assertEquals(listOf("Zumbalina", "200"), listOf(linked.name, linked.amount))
        assertEquals(rice, linked.toItem()?.food)
        assertEquals(120, linked.toItem()?.label?.nutrition?.wholeKcal)
        val drink = linked.countAs(rice.copy(unit = MeasureUnit.MILLILITER))
        assertEquals("", drink.amount)
        assertNull(drink.label)
        assertEquals(MeasureUnit.MILLILITER, drink.product?.draft?.unit)
        assertEquals(rice.nutrition, drink.nutrition)
        val apart = linked.keepApart()
        assertTrue(apart.isOwnFood)
        assertEquals(FoodId("new"), apart.toItem()?.food?.id)
        assertEquals(plain, plain.countAs(rice))
        assertEquals(plain, plain.keepApart())
        val known = PantryItemEditor(rice, product = blankFacts(rice))
        assertEquals(known, known.keepApart())
    }

    @Test
    fun `AC-53-14 offers the calories of the macros when they do not fit`() {
        val odd = editorOf(nutrients + (FoodField.KCAL to 20.0))
        assertEquals(118, odd.product?.corrected?.wholeKcal)
        val corrected = odd.correctEnergy()
        assertEquals(118, corrected.nutrition?.wholeKcal)
        assertNull(corrected.product?.corrected)
        assertEquals(corrected, corrected.correctEnergy())
        assertNull(editorOf(emptyMap()).product?.corrected)
    }

    @Test
    fun `AC-53-15 AC-62-1 changes the values`() {
        assertEquals(true, editorOf(nutrients).openFields().product?.showsFields)
        val read = editorOf(nutrients).openFields().fill(nutrients + (FoodField.KCAL to 130.0))
        assertEquals(130, read.nutrition?.wholeKcal)
        assertEquals(false, read.product?.showsFields)
        assertEquals(plain, plain.write(FoodField.KCAL, "1"))
    }

    @Test
    fun `AC-53-4 saves the new food with the item`() {
        val foods = FakeFoodRepository(rice)
        val products = FakeProductRepository()
        val viewModel = PantryViewModel(FakePantryRepository(), foods, products, sampleToday)
        observing(viewModel.state) {
            viewModel.open(editorOf(nutrients))
            viewModel.save()
            val stored = viewModel.state.value.items.single()
            assertTrue(stored.food in runBlocking { foods.foods.first() })
            assertEquals(mapOf(barcode to KnownProduct(stored.food, Amount.ofGrams(200.0))), products.known)
        }
    }
}
