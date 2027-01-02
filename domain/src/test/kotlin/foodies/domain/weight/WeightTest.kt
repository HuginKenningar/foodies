package foodies.domain.weight

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeightTest {
    private val monday = LocalDate.of(2026, 3, 2)

    private fun entry(day: Long, grams: Int) = WeightEntry(monday.plusDays(day), Weight(grams))

    @Test
    fun `AC-21-2 accepts from 20 to 400 kg with one decimal`() {
        assertEquals(Weight(20_000), Weight.parse("20"))
        assertEquals(Weight(400_000), Weight.parse("400,0"))
        assertEquals(Weight(70_500), Weight.parse("70,46"))
        assertEquals("70,5", Weight(70_500).toText())
        listOf("19,9", "400,1", "", "abc", "-70").forEach { assertNull(Weight.parse(it)) }
    }

    @Test
    fun `rounds towards another weight`() {
        assertEquals(Weight(66_400), Weight.ofKilosTowards(Weight(70_000), 66.33))
        assertEquals(Weight(72_300), Weight.ofKilosTowards(Weight(70_000), 72.38))
        assertEquals(Weight(70_000), Weight.ofKilosTowards(Weight(70_000), 70.0))
    }

    @Test
    fun `AC-03-1 AC-03-2 the current weight is the latest one`() {
        val history = WeightHistory(listOf(entry(2, 70_000), entry(0, 70_400)))
        assertEquals(Weight(70_000), history.latest?.weight)
        assertEquals(Weight(70_400), WeightHistory(listOf(entry(0, 70_400))).latest?.weight)
        assertNull(WeightHistory().latest)
    }

    @Test
    fun `finds the weight of a day and the latest until a day`() {
        val history = WeightHistory(listOf(entry(0, 70_400), entry(2, 70_000)))
        assertEquals(entry(2, 70_000), history.on(monday.plusDays(2)))
        assertNull(history.on(monday.plusDays(1)))
        assertEquals(entry(0, 70_400), history.latestUntil(monday.plusDays(1)))
        assertEquals(entry(2, 70_000), history.latestUntil(monday.plusDays(2)))
        assertNull(history.latestUntil(monday.minusDays(1)))
    }

    @Test
    fun `AC-21-3 doubts a change over 5 percent in less than 7 days`() {
        val history = WeightHistory(listOf(entry(0, 80_000)))
        assertTrue(history.isSuspicious(entry(6, 75_900)))
        assertTrue(history.isSuspicious(entry(1, 84_100)))
        assertFalse(history.isSuspicious(entry(6, 76_000)))
        assertFalse(history.isSuspicious(entry(7, 60_000)))
        assertFalse(history.isSuspicious(entry(0, 60_000)))
    }
}
