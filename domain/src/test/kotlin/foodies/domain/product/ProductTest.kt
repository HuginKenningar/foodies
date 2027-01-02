package foodies.domain.product

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodField
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.sampleFood
import foodies.domain.pantry.PantryItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProductTest {
    private val milk = sampleFood("milk").copy(unit = MeasureUnit.MILLILITER)
    private val rice = sampleFood("rice")

    private fun named(vararg names: String): List<Food> = names.map { sampleFood(it).copy(name = it) }

    private fun suggested(product: String, vararg names: String) = suggestFoods(product, named(*names)).map { it.name }

    @Test
    fun `AC-53-1 proposes the pack only in the same unit`() {
        val label = ProductLabel("Milk", MeasureUnit.MILLILITER, Amount.ofGrams(1000.0))
        assertEquals(Amount.ofGrams(1000.0), label.packFor(milk))
        assertNull(label.packFor(rice))
        assertNull(ProductLabel("Rice").packFor(rice))
    }

    @Test
    fun `AC-53-4 fills a new food from the label`() {
        val nutrients = mapOf(FoodField.KCAL to 45.45454, FoodField.FAT to 1.5)
        val draft = ProductLabel("Oat", MeasureUnit.MILLILITER, nutrients = nutrients).toDraft()
        assertEquals("Oat", draft.text(FoodField.NAME))
        assertEquals("45,455", draft.text(FoodField.KCAL))
        assertEquals("1,5", draft.text(FoodField.FAT))
        assertEquals("", draft.text(FoodField.PROTEIN))
        assertEquals(MeasureUnit.MILLILITER, draft.unit)
    }

    @Test
    fun `AC-53-3 tells apart each answer`() {
        val label = ProductLabel("Rice")
        assertEquals(label, ProductLookup.Found(label).label)
        assertEquals(3, setOf(ProductLookup.Found(label), ProductLookup.Missing, ProductLookup.Unavailable).size)
        assertEquals(KnownProduct(rice, Amount(1)), KnownProduct(rice, Amount(1)))
    }

    @Test
    fun `AC-53-1 suggests first the food that names the product`() {
        assertEquals(
            listOf("Atún al natural", "Aceite de oliva"),
            suggested("Atún claro en ACEITE de oliva", "Aceite de oliva", "Atún al natural", "Oliva", "Arroz").take(2),
        )
        assertEquals(
            listOf("Arroz redondo", "Arroz", "Arroz integral"),
            suggested("Arroz redondo SOS", "Arroz vaporizado largo", "Arroz integral", "Arroz", "Arroz redondo"),
        )
    }

    @Test
    fun `AC-53-1 ignores plurals accents and short words`() {
        assertEquals(listOf("Plátano"), suggested("Platanos de Canarias", "Plátano", "De"))
        assertEquals(listOf("Pan"), suggested("Pan", "Pan"))
        assertEquals(listOf("Nata", "Nata agria", "Nata cocinar"), suggested("Nata", "Nata cocinar", "Nata agria", "Nata"))
        assertEquals(emptyList(), suggested("", "Arroz", "de"))
        assertEquals(emptyList(), suggested("Integral", "Arroz integral"))
    }

    @Test
    fun `AC-53-9 keeps the nutrition of a complete label`() {
        val food = sampleFood("stock").copy(source = "table")
        val nutrients = mapOf(FoodField.KCAL to 5.0, FoodField.PROTEIN to 0.3, FoodField.CARBS to 0.5, FoodField.FAT to 0.2)
        val label = ProductLabel("Caldo", unit = food.unit, nutrients = nutrients)
        val facts = FoodLabel("Caldo", Nutrition(5.0, 0.3, 0.5, 0.2, 0.0))
        assertEquals(facts, label.factsFor(food))
        assertNull(label.factsFor(food.copy(source = null)))
        assertNull(label.factsFor(food.copy(unit = MeasureUnit.entries.first { it != food.unit })))
        assertNull(label.copy(nutrients = nutrients - FoodField.FAT).factsFor(food))
        assertNull(label.copy(nutrients = nutrients + (FoodField.FAT to 500.0)).factsFor(food))
        assertNull(label.copy(nutrients = nutrients + (FoodField.FAT to 99.9)).factsFor(food))
        val item = PantryItem(1, food, Amount.ofGrams(1000.0))
        assertEquals(food.nutrition, item.nutrition)
        assertEquals(facts.nutrition, item.copy(label = facts).nutrition)
    }
}
