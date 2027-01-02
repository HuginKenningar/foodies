package foodies.domain.goal

import foodies.domain.profile.Sex
import kotlin.test.Test
import kotlin.test.assertEquals

class SafeIntakeTest {
    private fun broken(type: GoalType, kcal: Int, daily: Double, kilos: Double, sex: Sex = Sex.FEMALE) =
        SafeIntake(type, daily, kilos, sex).brokenBy(kcal)

    @Test
    fun `AC-07-1 minimum calories depend on the sex`() {
        assertEquals(emptySet(), broken(GoalType.DEFICIT, 1_200, daily = 1_500.0, kilos = 80.0))
        assertEquals(setOf(SafetyLimit.MIN_KCAL), broken(GoalType.DEFICIT, 1_199, daily = 1_500.0, kilos = 80.0))
        assertEquals(emptySet(), broken(GoalType.DEFICIT, 1_500, daily = 1_900.0, kilos = 80.0, Sex.MALE))
        assertEquals(setOf(SafetyLimit.MIN_KCAL), broken(GoalType.DEFICIT, 1_499, 1_900.0, 80.0, Sex.MALE))
    }

    @Test
    fun `AC-07-1 loses at most 25 percent of the calories and 1 percent of the weight`() {
        assertEquals(emptySet(), broken(GoalType.DEFICIT, 1_500, daily = 2_000.0, kilos = 80.0))
        assertEquals(setOf(SafetyLimit.MAX_DEFICIT), broken(GoalType.DEFICIT, 1_499, daily = 2_000.0, kilos = 80.0))
        assertEquals(emptySet(), broken(GoalType.DEFICIT, 2_450, daily = 3_000.0, kilos = 50.0))
        assertEquals(setOf(SafetyLimit.MAX_LOSS_RATE), broken(GoalType.DEFICIT, 2_449, daily = 3_000.0, kilos = 50.0))
    }

    @Test
    fun `AC-07-1 gains at most 15 percent of the calories and half a percent of the weight`() {
        assertEquals(emptySet(), broken(GoalType.SURPLUS, 2_300, daily = 2_000.0, kilos = 80.0))
        assertEquals(setOf(SafetyLimit.MAX_SURPLUS), broken(GoalType.SURPLUS, 2_301, daily = 2_000.0, kilos = 80.0))
        assertEquals(emptySet(), broken(GoalType.SURPLUS, 3_275, daily = 3_000.0, kilos = 50.0))
        assertEquals(setOf(SafetyLimit.MAX_GAIN_RATE), broken(GoalType.SURPLUS, 3_276, daily = 3_000.0, kilos = 50.0))
    }
}
