package foodies.domain.goal

import foodies.domain.profile.Sex
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

class EnergyExpenditureTest {
    private val energy = EnergyExpenditure(sampleBody, sampleToday)

    @Test
    fun `AC-04-1 calculates the resting expenditure`() {
        assertEquals(1_370, energy.restingKcal(70.0).roundToInt())
        assertEquals(1_536, EnergyExpenditure(sampleBody.copy(sex = Sex.MALE), sampleToday).restingKcal(70.0).roundToInt())
    }

    @Test
    fun `AC-04-2 multiplies it by the activity`() {
        assertEquals(1_987, energy.dailyKcal(70.0).roundToInt())
    }

    @Test
    fun `weight stays when eating what is spent`() {
        assertEquals(70.0, energy.weightAfter(100, energy.dailyKcal(70.0), 70.0), absoluteTolerance = 1e-9)
    }
}
