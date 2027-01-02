package foodies.domain.product

import foodies.domain.food.Amount
import foodies.domain.food.FoodField
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.sampleFood
import foodies.domain.pantry.PantryItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProductTest {
    private val rice = sampleFood("rice")

    private fun named(name: String, protein: Double = 0.0, carbs: Double = 0.0, fat: Double = 0.0) =
        sampleFood(name).copy(name = name, nutrition = Nutrition(0.0, protein, carbs, fat, 0.0))

    private fun labelOf(name: String, protein: Double = 0.0, carbs: Double = 0.0, fat: Double = 0.0) = ProductLabel(
        name = name,
        nutrients = mapOf(FoodField.KCAL to 0.0, FoodField.PROTEIN to protein, FoodField.CARBS to carbs, FoodField.FAT to fat),
    )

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
    fun `AC-53-13 counts as the food with the same name and the nearest macros`() {
        val tuna = listOf(named("Atún al natural", protein = 25.5, fat = 0.8), named("Atún en lata", protein = 29.1, fat = 8.2))
        val label = labelOf("Atún claro en aceite de oliva", protein = 21.0, carbs = 0.9, fat = 18.0)
        assertEquals("Atún en lata", sameFood(label, tuna + named("Aceite de oliva", fat = 100.0))?.name)
        assertEquals("Atún al natural", sameFood(labelOf("Atún", protein = 24.0), tuna)?.name)
        assertNull(sameFood(labelOf("Atún dulce", protein = 20.0, carbs = 30.0), tuna))
        assertNull(sameFood(label.copy(unit = MeasureUnit.MILLILITER), tuna))
        assertNull(sameFood(labelOf("de"), tuna + named("la")))
    }

    @Test
    fun `AC-53-13 prefers the food that shares more words`() {
        val foods = listOf(named("Arroz"), named("Arroz redondo", carbs = 9.0), named("Arroz a", carbs = 1.0))
        assertEquals("Arroz redondo", sameFood(labelOf("ARROZ redondo Sample"), foods)?.name)
        assertEquals("Arroz", sameFood(labelOf("Arroz Sample"), foods.reversed())?.name)
        assertEquals("Arroz", sameFood(labelOf("Arroz Sample"), listOf(named("Arroz b"), named("Arroz")))?.name)
    }

    @Test
    fun `AC-53-13 accepts macros that differ by thirty grams and no more`() {
        val foods = listOf(named("Arroz", protein = 10.0, carbs = 10.0, fat = 10.0))
        assertEquals("Arroz", sameFood(labelOf("Arroz"), foods)?.name)
        assertNull(sameFood(labelOf("Arroz", carbs = 20.0, protein = 21.0), foods))
    }

    @Test
    fun `AC-53-13 needs the whole name when there are no macros`() {
        assertEquals("Arroz redondo", sameFood(ProductLabel("Arroz redondo Sample"), listOf(named("Arroz redondo")))?.name)
        assertNull(sameFood(ProductLabel("Arroz Sample"), listOf(named("Arroz redondo"))))
    }

    @Test
    fun `AC-53-12 leaves out the impossible values of a label`() {
        val nutrients = mapOf(FoodField.KCAL to 9_000.0, FoodField.PROTEIN to -1.0, FoodField.FAT to 1.5)
        val draft = ProductLabel("Oat", nutrients = nutrients).toDraft()
        assertEquals(mapOf(FoodField.FAT to "1,5", FoodField.NAME to "Oat"), draft.values)
    }

    @Test
    fun `AC-53-9 names the item like its label`() {
        val item = PantryItem(1, rice, Amount(1))
        assertEquals(rice.name, item.name)
        assertEquals(rice.nutrition, item.nutrition)
        val labelled = item.copy(label = FoodLabel("Rice Sample", Nutrition.ZERO))
        assertEquals("Rice Sample", labelled.name)
        assertEquals(Nutrition.ZERO, labelled.nutrition)
    }

    @Test
    fun `AC-53-15 turns a label into a draft and back`() {
        val label = FoodLabel("Oat", Nutrition(46.5, 1.1, 6.7, 1.5, 0.8))
        val draft = label.toDraft(MeasureUnit.MILLILITER)
        assertEquals(label.nutrition, draft.nutritionOrNull())
        assertEquals("Oat", draft.text(FoodField.NAME))
        assertEquals(MeasureUnit.MILLILITER, draft.unit)
    }
}
