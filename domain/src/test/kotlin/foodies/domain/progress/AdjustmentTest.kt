package foodies.domain.progress

import foodies.domain.food.sampleNutrition
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.goal.sampleBody
import foodies.domain.goal.sampleToday
import foodies.domain.goal.sampleWeight
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightHistory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AdjustmentTest {
    private val complete = List(28) { DayRecord(daysAgo(it), sampleNutrition(1_800.0), exerciseKcal = 100, isComplete = true) }
    private val losing = WeightHistory(List(28) { WeightEntry(daysAgo(it), Weight(70_000 + 50 * it)) })
    private val maintenance = Goal(daysAgo(40), GoalChoice.Maintenance, 1_987, Macros(1, 1, 1))

    private fun daysAgo(days: Int) = sampleToday.minusDays(days.toLong())

    private fun evidence(records: List<DayRecord> = complete, history: WeightHistory = losing) =
        Evidence(records, history, sampleToday)

    private fun adjust(goal: Goal, evidence: Evidence = evidence()) =
        adjustmentOf(goal, sampleBody, evidence, losing, sampleToday)

    @Test
    fun `AC-11-2 estimates the expenditure with the records`() {
        assertEquals(2_085, evidence().dailyKcal)
    }

    @Test
    fun `AC-11-1 needs 21 complete days and 10 weights in 28 days`() {
        assertEquals(2_085, evidence(complete.take(21), WeightHistory(losing.entries.take(10))).dailyKcal)
        assertNull(evidence(complete.take(20)).dailyKcal)
        assertNull(evidence(history = WeightHistory(losing.entries.take(9))).dailyKcal)
        val old = complete.take(20) + complete.first().copy(date = daysAgo(28))
        assertEquals(20, evidence(old).completeDays)
        val oldWeight = WeightHistory(listOf(WeightEntry(daysAgo(28), sampleWeight)))
        assertEquals(0, evidence(history = oldWeight).weightCount)
        assertNull(adjust(maintenance, evidence(complete.take(20))))
    }

    @Test
    fun `AC-19-1 ignores the incomplete days`() {
        val incomplete = complete.take(5).map { it.copy(consumed = sampleNutrition(300.0), isComplete = false) }
        assertEquals(2_085, evidence(complete.drop(5) + incomplete).dailyKcal)
    }

    @Test
    fun `AC-11-3 proposes a goal with the observed expenditure`() {
        val adjustment = adjust(maintenance)
        assertEquals(2_085, adjustment?.observedKcal)
        assertEquals(1_987, adjustment?.estimatedKcal)
        val proposal = adjustment?.proposal
        assertEquals(2_085, proposal?.kcal)
        assertEquals(98, proposal?.adjustmentKcal)
        assertEquals(sampleToday, proposal?.validFrom)
    }

    @Test
    fun `a goal keeps its adjustment when it is recalculated`() {
        val goal = maintenance.copy(adjustmentKcal = 100).recalculated(sampleBody, sampleWeight, sampleToday)
        assertEquals(2_087, goal?.kcal)
        assertEquals(100, goal?.adjustmentKcal)
    }

    @Test
    fun `does not propose small differences`() {
        assertNull(adjust(maintenance.copy(adjustmentKcal = 49))?.proposal)
        assertEquals(false, adjust(maintenance.copy(adjustmentKcal = 49))?.isRelevant)
        assertEquals(2_085, adjust(maintenance.copy(adjustmentKcal = 48))?.proposal?.kcal)
        assertNull(adjust(maintenance.copy(adjustmentKcal = 147))?.proposal)
    }

    @Test
    fun `does not propose an unsafe goal`() {
        val fast = GoalChoice.TargetWeight(GoalType.DEFICIT, Weight(60_000), sampleToday.plusDays(20))
        val adjustment = adjust(maintenance.copy(choice = fast))
        assertNull(adjustment?.proposal)
        assertEquals(true, adjustment?.isRelevant)
    }

    @Test
    fun `needs a current weight`() {
        assertNull(adjustmentOf(maintenance, sampleBody, evidence(), WeightHistory(), sampleToday))
    }
}
