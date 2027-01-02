package foodies.domain.product

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BarcodeTest {
    @Test
    fun `AC-53-7 accepts only numbers with a valid check digit`() {
        assertEquals("3017620422003", Barcode.parse(" 3017 620422003 ")?.digits)
        assertEquals("96385074", Barcode.parse("96385074")?.digits)
        assertEquals("10012345678902", Barcode.parse("10012345678902")?.digits)
        listOf("3017620422004", "0317620422003", "1", "", "123456789", "301762042200a", "0".repeat(15)).forEach {
            assertNull(Barcode.parse(it))
        }
    }

    @Test
    fun `reads the same product with twelve and thirteen digits`() {
        assertEquals(Barcode.parse("0036000291452"), Barcode.parse("036000291452"))
        assertEquals("0036000291452", Barcode.parse("036000291452")?.digits)
    }
}
