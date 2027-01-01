package foodies.domain.goal

import foodies.domain.goal.GoalChoice.Maintenance
import foodies.domain.goal.GoalChoice.Percentage
import foodies.domain.goal.GoalChoice.TargetWeight
import foodies.domain.goal.GoalType.DEFICIT
import foodies.domain.goal.GoalType.SURPLUS
import foodies.domain.weight.Weight
import java.time.temporal.ChronoUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GoalPlannerTest {
    private val planner = GoalPlanner(sampleBody, sampleWeight, sampleToday)

    private fun target(grams: Int, days: Long, type: GoalType = DEFICIT) =
        TargetWeight(type, Weight(grams), sampleToday.plusDays(days))

    private fun accepted(choice: GoalChoice, planner: GoalPlanner = this.planner) =
        assertIs<PlanResult.Accepted>(planner.evaluate(choice)).plan

    private fun unsafe(choice: GoalChoice, planner: GoalPlanner = this.planner) =
        assertIs<PlanResult.Unsafe>(planner.evaluate(choice))

    private fun assertRejected(reason: Rejection, choice: GoalChoice, planner: GoalPlanner = this.planner) =
        assertEquals(PlanResult.Rejected(reason), planner.evaluate(choice))

    @Test
    fun `AC-05-1 maintenance eats what is spent`() {
        val plan = accepted(Maintenance)
        assertEquals(1_987, plan.kcal)
        assertEquals(0, plan.difference)
        assertEquals(0.0, plan.kilosPerWeek, absoluteTolerance = 0.01)
    }

    @Test
    fun `AC-06-1 AC-06-2 finds the daily calories for a date`() {
        val plan = accepted(target(64_000, days = 168))
        assertEquals(1_666.0, plan.kcal.toDouble(), 5.0)
        assertEquals(plan.kcal - 1_987, plan.difference)
        assertEquals(-0.25, plan.kilosPerWeek, 0.001)
        assertEquals(169, plan.curve.size)
        assertEquals(70.0, plan.curve.first())
        assertEquals(64.0, plan.curve.last(), 0.05)
    }

    @Test
    fun `AC-07-2 offers the first safe date and the reachable weight`() {
        val result = unsafe(target(64_000, days = 60))
        val (byDate, byWeight) = result.alternatives.map { it.choice as TargetWeight }
        assertEquals(setOf(SafetyLimit.MAX_DEFICIT, SafetyLimit.MIN_KCAL, SafetyLimit.MAX_LOSS_RATE), result.broken)
        assertEquals(Weight(64_000), byDate.weight)
        assertEquals(103.0, ChronoUnit.DAYS.between(sampleToday, byDate.date).toDouble(), 1.0)
        assertEquals(66_300.0, byWeight.weight.grams.toDouble(), 100.0)
        assertEquals(sampleToday.plusDays(60), byWeight.date)
    }

    @Test
    fun `the alternatives are safe and reach what they promise`() {
        listOf(target(64_000, days = 60), target(75_000, days = 30, SURPLUS)).forEach { choice ->
            val alternatives = unsafe(choice).alternatives
            assertEquals(2, alternatives.size)
            alternatives.forEach { plan -> assertEquals(plan, accepted(plan.choice)) }
        }
    }

    @Test
    fun `AC-07-3 rejects a body mass index under 18,5`() {
        assertRejected(Rejection.UNDERWEIGHT, target(50_300, days = 1_000))
        assertIs<PlanResult.Accepted>(planner.evaluate(target(50_400, days = 1_800)))
    }

    @Test
    fun `AC-05-3 rejects a weight that contradicts the type`() {
        assertRejected(Rejection.CONTRADICTS_TYPE, target(70_000, days = 100))
        assertRejected(Rejection.CONTRADICTS_TYPE, target(70_000, days = 100, SURPLUS))
        assertRejected(Rejection.CONTRADICTS_TYPE, target(75_000, days = 100))
        assertRejected(Rejection.CONTRADICTS_TYPE, target(65_000, days = 100, SURPLUS))
    }

    @Test
    fun `rejects dates outside the next five years`() {
        assertRejected(Rejection.INVALID_DATE, target(65_000, days = 0))
        assertRejected(Rejection.INVALID_DATE, target(65_000, days = 1_826))
        assertIs<PlanResult.Accepted>(planner.evaluate(target(65_000, days = 1_825)))
        assertIs<PlanResult.Unsafe>(planner.evaluate(target(65_000, days = 1)))
    }

    @Test
    fun `AC-08-1 minors get no goal at all`() {
        val minor = GoalPlanner(sampleBody.copy(birthDate = sampleToday.minusYears(16)), sampleWeight, sampleToday)
        listOf(Maintenance, Percentage(DEFICIT, 10), target(64_000, days = 168)).forEach {
            assertRejected(Rejection.NOT_ALLOWED, it, minor)
        }
    }

    @Test
    fun `AC-05-2 accepts a percentage`() {
        assertEquals(1_788, accepted(Percentage(DEFICIT, 10)).kcal)
        assertEquals(2_186, accepted(Percentage(SURPLUS, 10)).kcal)
        assertEquals(91, accepted(Percentage(SURPLUS, 10)).curve.size)
        listOf(0, 101).forEach { assertRejected(Rejection.INVALID_PERCENT, Percentage(DEFICIT, it)) }
    }

    @Test
    fun `AC-07-1 offers the highest safe percentage`() {
        val result = unsafe(Percentage(DEFICIT, 30))
        assertEquals(setOf(SafetyLimit.MAX_DEFICIT), result.broken)
        assertEquals(listOf(24), result.alternatives.map { (it.choice as Percentage).percent })
        assertIs<PlanResult.Accepted>(planner.evaluate(Percentage(DEFICIT, 25)))
        assertIs<PlanResult.Accepted>(planner.evaluate(Percentage(SURPLUS, 15)))
        assertIs<PlanResult.Unsafe>(planner.evaluate(Percentage(SURPLUS, 16)))
    }

    @Test
    fun `offers nothing when no deficit is safe`() {
        val small = GoalPlanner(
            sampleBody.copy(birthDate = sampleToday.minusYears(80), heightCm = 145),
            Weight(45_000),
            sampleToday,
        )
        assertEquals(emptyList(), unsafe(Percentage(DEFICIT, 10), small).alternatives)
        assertEquals(emptyList(), unsafe(target(40_000, days = 200), small).alternatives)
    }
}
