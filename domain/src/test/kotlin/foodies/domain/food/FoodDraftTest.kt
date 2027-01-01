package foodies.domain.food

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FoodDraftTest {
    private val complete = FoodDraft()
        .with(FoodField.NAME, " Pan casero ")
        .with(FoodField.KCAL, "250,5")
        .with(FoodField.PROTEIN, "9")
        .with(FoodField.CARBS, "48")
        .with(FoodField.FAT, "2")

    private fun errorsWith(field: FoodField, text: String) = complete.with(field, text).errors()

    @Test
    fun `AC-01-3 does not ask for nutrition when it is hidden`() {
        val draft = FoodDraft(skipsNutrition = true)
        assertEquals(mapOf(FoodField.NAME to FieldError.REQUIRED), draft.errors())
        assertEquals(Nutrition.ZERO, draft.with(FoodField.NAME, "Salt").toFood(FoodId("salt"))?.nutrition)
    }

    @Test
    fun `AC-28-1 points at every missing field`() {
        val required = setOf(FoodField.NAME, FoodField.KCAL, FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT)
        assertEquals(required.associateWith { FieldError.REQUIRED }, FoodDraft().errors())
        assertNull(FoodDraft().toFood(FoodId("x")))
    }

    @Test
    fun `AC-28-1 treats blank text as missing`() {
        assertEquals(mapOf(FoodField.NAME to FieldError.REQUIRED), errorsWith(FoodField.NAME, "  "))
    }

    @Test
    fun `creates the food with its own values`() {
        val food = assertNotNull(
            complete.with(FoodField.FIBER, "3").with(FoodField.PRICE, "2,35").with(FoodField.PIECE, "60")
                .toFood(FoodId("x")),
        )
        assertEquals("Pan casero", food.name)
        assertEquals(Nutrition(kcal = 250.5, protein = 9.0, carbs = 48.0, fat = 2.0, fiber = 3.0), food.nutrition)
        assertEquals(Price(235), food.price)
        assertEquals(Piece(Amount.ofGrams(60.0)), food.piece)
        assertTrue(food.isCustom)
        assertFalse(sampleFood().isCustom)
    }

    @Test
    fun `turns a food back into the same draft`() {
        val draft = complete.with(FoodField.PRICE, "2,35").with(FoodField.PIECE, "60,5").copy(
            category = FoodCategory.MEAT,
            unit = MeasureUnit.MILLILITER,
            place = StoragePlace.FRIDGE,
            origin = FoodOrigin.MEAT,
        )
        val food = assertNotNull(draft.toFood(FoodId("x")))
        assertEquals(food, food.toDraft().toFood(FoodId("x")))
        assertEquals("250,5", food.toDraft().text(FoodField.KCAL))
        val bare = assertNotNull(complete.toFood(FoodId("x")))
        assertEquals(bare, bare.toDraft().toFood(FoodId("x")))
    }

    @Test
    fun `AC-28-3 accepts a food without price, fiber or piece`() {
        val food = assertNotNull(complete.toFood(FoodId("x")))
        assertNull(food.price)
        assertNull(food.piece)
        assertEquals(0, food.nutrition.fiber.wholeGrams)
    }

    @Test
    fun `AC-28-2 rejects more than 100 g of macros and fiber`() {
        assertEquals(emptyMap(), errorsWith(FoodField.FIBER, "41"))
        val macros = setOf(FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT, FoodField.FIBER)
        assertEquals(macros.associateWith { FieldError.MACROS_OVER_100 }, errorsWith(FoodField.FIBER, "41,1"))
    }

    @Test
    fun `rejects values out of range`() {
        mapOf(
            FoodField.KCAL to "1001",
            FoodField.PROTEIN to "101",
            FoodField.FIBER to "-1",
            FoodField.PRICE to "0",
            FoodField.PIECE to "abc",
        ).forEach { (field, text) -> assertEquals(mapOf(field to FieldError.INVALID), errorsWith(field, text)) }
    }

    @Test
    fun `accepts the limits of each range`() {
        mapOf(
            FoodField.KCAL to "1000",
            FoodField.PRICE to "10000",
            FoodField.PIECE to "10000",
        ).forEach { (field, text) -> assertEquals(emptyMap(), errorsWith(field, text)) }
        listOf(FoodField.PRICE, FoodField.PIECE).forEach { field ->
            assertEquals(mapOf(field to FieldError.INVALID), errorsWith(field, "10001"))
        }
        assertEquals(emptyMap(), errorsWith(FoodField.PROTEIN, "0"))
    }

    @Test
    fun `reports the sum only when every macro is valid`() {
        val draft = complete.with(FoodField.CARBS, "95").with(FoodField.FAT, "x")
        assertEquals(mapOf(FoodField.FAT to FieldError.INVALID), draft.errors())
    }
}
