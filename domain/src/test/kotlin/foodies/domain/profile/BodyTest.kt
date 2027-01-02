package foodies.domain.profile

import foodies.domain.goal.sampleBody
import foodies.domain.goal.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BodyTest {
    @Test
    fun `AC-08-1 only adults who are not pregnant or nursing can have a goal`() {
        val birthday = sampleToday.minusYears(18)
        assertTrue(sampleBody.copy(birthDate = birthday).canHaveGoal(sampleToday))
        assertFalse(sampleBody.copy(birthDate = birthday.plusDays(1)).canHaveGoal(sampleToday))
        assertFalse(sampleBody.copy(isPregnantOrNursing = true).canHaveGoal(sampleToday))
    }

    @Test
    fun `AC-02-1 accepts heights from 100 to 230 cm`() {
        val draft = sampleBody.toDraft()
        listOf("100", " 230 ").forEach { assertTrue(draft.copy(height = it).hasValidHeight) }
        listOf("99", "231", "", "1,65").forEach {
            assertFalse(draft.copy(height = it).hasValidHeight)
            assertNull(draft.copy(height = it).toBody(sampleToday))
        }
    }

    @Test
    fun `needs every field`() {
        val draft = sampleBody.toDraft()
        assertEquals(sampleBody, draft.toBody(sampleToday))
        assertNull(draft.copy(sex = null).toBody(sampleToday))
        assertNull(draft.copy(activity = null).toBody(sampleToday))
        assertNull(draft.copy(birthDate = null).toBody(sampleToday))
    }

    @Test
    fun `accepts birth dates in the last 120 years`() {
        val draft = sampleBody.toDraft()
        assertTrue(draft.copy(birthDate = sampleToday.minusYears(120)).hasValidBirthDate(sampleToday))
        assertFalse(draft.copy(birthDate = sampleToday.minusYears(120).minusDays(1)).hasValidBirthDate(sampleToday))
        assertFalse(draft.copy(birthDate = sampleToday).hasValidBirthDate(sampleToday))
    }

    @Test
    fun `keeps pregnancy or nursing only for women`() {
        val draft = sampleBody.toDraft().copy(isPregnantOrNursing = true)
        assertEquals(true, draft.toBody(sampleToday)?.isPregnantOrNursing)
        assertEquals(false, draft.copy(sex = Sex.MALE).toBody(sampleToday)?.isPregnantOrNursing)
    }
}
