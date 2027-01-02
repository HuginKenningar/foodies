package foodies.domain.food

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EnergyTest {
    private val tuna = mapOf(FoodField.PROTEIN to 21.0, FoodField.CARBS to 0.9, FoodField.FAT to 18.0)

    private fun withKcal(kcal: Double, fat: Double = 0.0) = Nutrition(kcal, 0.0, 0.0, fat, 0.0)

    @Test
    fun `AC-53-14 accepts calories near the ones of the macros`() {
        assertTrue(withKcal(25.0).hasPlausibleEnergy)
        assertFalse(withKcal(25.1).hasPlausibleEnergy)
        assertTrue(withKcal(360.0, fat = 50.0).hasPlausibleEnergy)
        assertTrue(withKcal(540.0, fat = 50.0).hasPlausibleEnergy)
        assertFalse(withKcal(359.0, fat = 50.0).hasPlausibleEnergy)
        assertEquals(450, withKcal(97.0, fat = 50.0).withEnergyFromMacros.wholeKcal)
    }

    @Test
    fun `AC-53-14 takes the first calories that fit`() {
        assertEquals(248.0, bestEnergy(listOf(97.0, 248.0, 250.0), tuna))
        assertEquals(97.0, bestEnergy(listOf(97.0, 500.0), tuna))
        assertEquals(20.0, bestEnergy(listOf(100.0, 20.0), mapOf(FoodField.FIBER to 10.0)))
        assertNull(bestEnergy(emptyList(), tuna))
    }
}
