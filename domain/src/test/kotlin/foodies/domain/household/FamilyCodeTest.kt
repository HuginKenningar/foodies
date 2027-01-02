package foodies.domain.household

import java.security.SecureRandom
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class FamilyCodeTest {
    private val code = FamilyCode.random(CountingRandom())

    private class CountingRandom : SecureRandom() {
        override fun nextBytes(bytes: ByteArray) = bytes.indices.forEach { bytes[it] = it.toByte() }
    }

    @Test
    fun `AC-52-6 a code can be written by hand`() {
        assertEquals(34, code.text.length)
        assertEquals(code, FamilyCode.parse(code.text))
        assertEquals(code, FamilyCode.parse(" ${code.text.lowercase().replace('-', ' ').replace('0', 'o').replace('1', 'l')} "))
        assertEquals(code.hashCode(), FamilyCode.parse(code.text).hashCode())
    }

    @Test
    fun `AC-52-1 finds typing mistakes`() {
        assertNull(FamilyCode.parse(""))
        assertNull(FamilyCode.parse(code.text + "A"))
        assertNull(FamilyCode.parse("U" + code.text.drop(1)))
        val letters = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
        val accepted = letters.count { FamilyCode.parse(it + code.text.drop(1)) != null }
        assertFalse(accepted > 3)
    }

    @Test
    fun `every code is different and hides its secret`() {
        assertNotEquals(code, FamilyCode.random())
        assertFalse(code.equals("code"))
        assertEquals("FamilyCode", code.toString())
        val secret = code.secret
        secret.fill(0)
        assertContentEquals(FamilyCode.parse(code.text)?.secret, code.secret)
    }
}
