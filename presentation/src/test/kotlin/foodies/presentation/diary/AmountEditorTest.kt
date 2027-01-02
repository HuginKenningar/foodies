package foodies.presentation.diary

import foodies.domain.diary.FoodMatch
import foodies.domain.food.Amount
import foodies.domain.food.Piece
import foodies.presentation.food
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AmountEditorTest {
    private val rice = food("rice", "Arroz")
    private val egg = food("egg", "Huevo", piece = Piece(Amount.ofGrams(55.0)))

    @Test
    fun `AC-47-1 starts with the last amount`() {
        val editor = FoodMatch(egg, Amount.ofGrams(82.5)).toEditor()
        assertEquals("82,5", editor.text)
        assertEquals(Amount.ofGrams(82.5), editor.amount)
    }

    @Test
    fun `starts with 100 g or one piece`() {
        assertEquals(Amount.ofGrams(100.0), FoodMatch(rice, null).toEditor().amount)
        assertEquals(Amount.ofGrams(55.0), FoodMatch(egg, null).toEditor().amount)
    }

    @Test
    fun `AC-14-3 measures in pieces or grams`() {
        val pieces = FoodMatch(egg, null).toEditor().copy(text = "2")
        assertEquals(Amount.ofGrams(110.0), pieces.amount)
        assertEquals(220, pieces.nutrition?.wholeKcal)
        assertEquals("110", pieces.measuredInPieces(false).text)
        assertEquals("1", pieces.measuredInPieces(false).measuredInPieces(true).text)
    }

    @Test
    fun `AC-14-4 has no amount or nutrition with a wrong text`() {
        val wrong = FoodMatch(rice, null).toEditor().copy(text = "0")
        assertNull(wrong.amount)
        assertNull(wrong.nutrition)
        assertEquals("100", wrong.measuredInPieces(false).text)
        assertNull(FoodMatch(egg, null).toEditor().copy(text = "x").amount)
        assertEquals(Amount.ofGrams(100.0), FoodMatch(rice, null).toEditor().copy(inPieces = true).amount)
    }
}
