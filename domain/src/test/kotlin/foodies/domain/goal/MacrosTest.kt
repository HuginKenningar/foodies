package foodies.domain.goal

import foodies.domain.weight.Weight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MacrosTest {
    private fun assertClose(expected: Int, actual: Int) = assertEquals(expected.toDouble(), actual.toDouble(), 1.0)

    @Test
    fun `AC-10-2 proposes the macros of the example`() {
        val macros = proposeMacros(GoalType.DEFICIT, 1_666, sampleWeight, sampleBody)
        assertClose(123, macros.proteinGrams)
        assertClose(56, macros.fatGrams)
        assertClose(169, macros.carbsGrams)
        assertEquals(0, macros.excessOver(1_666))
    }

    @Test
    fun `AC-10-1 uses 1,6 g per kg outside a deficit and the lowest weight`() {
        val light = Weight(60_000)
        assertEquals(108, proposeMacros(GoalType.DEFICIT, 2_000, light, sampleBody).proteinGrams)
        assertEquals(96, proposeMacros(GoalType.MAINTENANCE, 2_000, light, sampleBody).proteinGrams)
        assertEquals(96, proposeMacros(GoalType.SURPLUS, 2_000, light, sampleBody).proteinGrams)
    }

    @Test
    fun `never proposes negative carbs`() {
        assertEquals(0, proposeMacros(GoalType.DEFICIT, 500, sampleWeight, sampleBody).carbsGrams)
    }

    @Test
    fun `AC-10-3 tells how much the macros exceed the goal`() {
        val macros = Macros(proteinGrams = 100, carbsGrams = 100, fatGrams = 100)
        assertEquals(1_700, macros.kcal)
        assertEquals(50, macros.excessOver(1_650))
        assertTrue(macros.excessOver(1_700) == 0)
    }
}
