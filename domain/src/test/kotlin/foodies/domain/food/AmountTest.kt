package foodies.domain.food

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AmountTest {
    @Test
    fun `AC-14-4 rejects zero, negative and non numeric amounts`() {
        assertNull(Amount.parse("0"))
        assertNull(Amount.parse("-5"))
        assertNull(Amount.parse("abc"))
        assertNull(Amount.parse(""))
        assertNull(Amount.parse("NaN"))
        assertNull(Amount.parse("1e3"))
    }

    @Test
    fun `reads a decimal comma or point`() {
        assertEquals(Amount.ofGrams(82.5), Amount.parse("82,5"))
        assertEquals(Amount.ofGrams(82.5), Amount.parse(" 82.5 "))
    }

    @Test
    fun `rejects an amount that rounds to nothing or is too large`() {
        assertNull(Amount.parse("0,0001"))
        assertEquals(Amount(1), Amount.parse("0,001"))
        assertEquals(Amount.ofGrams(100_000.0), Amount.parse("100000"))
        assertNull(Amount.parse("100001"))
    }

    @Test
    fun `AC-14-3 converts pieces to grams`() {
        assertEquals(Amount.ofGrams(82.5), Amount.ofPieces(Portions.of(1.5), Amount.ofGrams(55.0)))
    }

    @Test
    fun `reads portions with the same rules`() {
        assertEquals(Portions.of(1.5), Portions.parse("1,5"))
        assertNull(Portions.parse("0"))
        assertEquals(Portions.of(1000.0), Portions.parse("1000"))
        assertNull(Portions.parse("1000,1"))
    }

    @Test
    fun `AC-14-3 expresses an amount in pieces`() {
        assertEquals(Portions.of(1.5), Amount.ofGrams(90.0).inPieces(Amount.ofGrams(60.0)))
        assertEquals("1,5", Portions.of(1.5).toText())
    }

    @Test
    fun `exposes grams and portions as decimals`() {
        assertEquals(82.5, Amount.ofGrams(82.5).grams)
        assertEquals(1.5, Portions.of(1.5).value)
        assertEquals(Amount(3), Amount(1) + Amount(2))
    }
}
