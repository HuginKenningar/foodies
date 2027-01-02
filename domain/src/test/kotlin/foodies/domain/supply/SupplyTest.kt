package foodies.domain.supply

import kotlin.test.Test
import kotlin.test.assertEquals

class SupplyTest {
    private val bleach = Supply(1, "Lejía", SupplySection.CLEANING)
    private val shampoo = Supply(2, "Champú", SupplySection.TOILETRY, Stock.LOW)
    private val soap = Supply(3, "Ámbar", SupplySection.TOILETRY, Stock.OUT)
    private val sponge = Supply(4, "Estropajos", SupplySection.CLEANING, Stock.OUT)

    @Test
    fun `AC-56-3 shows first what ran out and then what is low`() {
        assertEquals(listOf(soap, sponge, shampoo, bleach), listOf(bleach, sponge, shampoo, soap).inOrder())
        assertEquals(listOf(false, true, true), listOf(bleach, shampoo, soap).map { it.isNeeded })
    }

    @Test
    fun `AC-56-2 suggests only the products that are not at home`() {
        val suggestions = listOf(SupplySuggestion("lejia", SupplySection.CLEANING), SupplySuggestion("Velas", SupplySection.CLEANING))
        assertEquals(listOf("Velas"), suggestions.missingFrom(listOf(bleach)).map { it.name })
        assertEquals(Supply(NEW_SUPPLY_ID, "Velas", SupplySection.CLEANING, Stock.OUT), suggestions.last().toSupply(Stock.OUT))
    }
}
