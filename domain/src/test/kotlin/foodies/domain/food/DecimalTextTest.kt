package foodies.domain.food

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DecimalTextTest {
    @Test
    fun `AC-48-2 writes decimals with a comma and no extra zeros`() {
        assertEquals(listOf("100", "82,5", "0,001"), listOf(Amount(100_000), Amount(82_500), Amount(1)).map(Amount::toText))
        assertEquals("1,25", Mass(1_250).toText())
        assertEquals("2,05", Price(205).toText())
    }

    @Test
    fun `reads prices rounded to cents`() {
        assertEquals(Price(236), parsePrice("2,355"))
        assertEquals(Price(1_000_000), parsePrice("10000"))
        assertNull(parsePrice("10001"))
        assertNull(parsePrice("0,004"))
        assertEquals(Price(1), parsePrice("0,005"))
        assertNull(parsePrice(""))
    }
}
