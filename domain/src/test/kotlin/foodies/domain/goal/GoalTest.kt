package foodies.domain.goal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GoalTest {
    private fun goal(day: Long, kcal: Int) =
        Goal(sampleToday.plusDays(day), GoalChoice.Maintenance, kcal, Macros(100, 200, 50))

    @Test
    fun `AC-13-1 a past day uses the goal of that day`() {
        val goals = listOf(goal(10, 1_800), goal(0, 2_000))
        assertNull(goals.on(sampleToday.minusDays(1)))
        assertEquals(2_000, goals.on(sampleToday.plusDays(9))?.kcal)
        assertEquals(1_800, goals.on(sampleToday.plusDays(10))?.kcal)
    }
}
