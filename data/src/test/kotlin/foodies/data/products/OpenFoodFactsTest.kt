package foodies.data.products

import foodies.domain.food.Amount
import foodies.domain.food.FoodField
import foodies.domain.food.MeasureUnit
import foodies.domain.product.Barcode
import foodies.domain.product.ProductLabel
import foodies.domain.product.ProductLookup
import java.io.ByteArrayInputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest

private class FakeConnection(url: URL, private val status: Int, private val body: String) : HttpURLConnection(url) {
    var isClosed = false

    override fun connect() = Unit

    override fun disconnect() {
        isClosed = true
    }

    override fun usingProxy() = false

    override fun getResponseCode() = if (status == 0) throw IOException() else status

    override fun getInputStream() = ByteArrayInputStream(body.toByteArray())
}

class OpenFoodFactsTest {
    private val barcode = checkNotNull(Barcode.parse("3017620422003"))
    private val connections = mutableListOf<FakeConnection>()

    private suspend fun answer(status: Int, body: String = ""): ProductLookup =
        OpenFoodFacts { url -> FakeConnection(url, status, body).also(connections::add) }.find(barcode)

    private suspend fun labelOf(product: String): ProductLabel =
        assertIs<ProductLookup.Found>(answer(200, """{"status":"success","product":$product}""")).label

    @Test
    fun `AC-53-1 reads the name, the pack and the nutrition`() = runTest {
        val label = labelOf(
            """{"product_name":"Oat drink","product_name_es":" Bebida de avena ","product_quantity":"1000",
            "product_quantity_unit":"ml","nutriments":{"energy-kcal_100g":46,"energy_100g":190,"proteins_100g":"1.1",
            "carbohydrates_100g":6.7,"fat_100g":1.5,"fiber_100g":null,"proteins_unit":"g"}}""",
        )
        val nutrients = mapOf(
            FoodField.KCAL to 46.0, FoodField.PROTEIN to 1.1, FoodField.CARBS to 6.7, FoodField.FAT to 1.5,
        )
        assertEquals(ProductLabel("Bebida de avena", MeasureUnit.MILLILITER, Amount.ofGrams(1000.0), nutrients), label)
    }

    @Test
    fun `AC-53-1 accepts incomplete products`() = runTest {
        assertEquals(ProductLabel("Brand"), labelOf("""{"product_name":"","brands":"Brand","product_quantity":0}"""))
        val kcal = labelOf("""{"product_name":"A","nutriments":{"energy_100g":418.4}}""").nutrients
        assertEquals(100.0, kcal.getValue(FoodField.KCAL), absoluteTolerance = 0.001)
    }

    @Test
    fun `AC-53-3 tells a missing product from a failed connection`() = runTest {
        assertEquals(ProductLookup.Missing, answer(404))
        assertEquals(ProductLookup.Missing, answer(200, "{}"))
        assertEquals(ProductLookup.Missing, answer(200, """{"product":{}}"""))
        listOf(0, 302, 429, 500).forEach { assertEquals(ProductLookup.Unavailable, answer(it)) }
        assertEquals(ProductLookup.Unavailable, answer(200, "<html>"))
        assertEquals(List(connections.size) { true }, connections.map { it.isClosed })
    }

    @Test
    fun `AC-43-1 AC-53-5 sends only the barcode to Open Food Facts`() = runTest {
        answer(404)
        val connection = connections.single()
        assertEquals("https", connection.url.protocol)
        assertEquals("world.openfoodfacts.org", connection.url.host)
        assertEquals("/api/v3/product/3017620422003", connection.url.path)
        assertEquals(mapOf("User-Agent" to listOf("Foodies (Android)")), connection.requestProperties)
        assertEquals(false, connection.instanceFollowRedirects)
    }

    @Test
    fun `opens a real connection by default`() = runTest {
        val previous = System.getProperty("https.proxyPort")
        System.setProperty("https.proxyHost", "127.0.0.1")
        System.setProperty("https.proxyPort", "1")
        try {
            assertEquals(ProductLookup.Unavailable, OpenFoodFacts().find(barcode))
        } finally {
            if (previous == null) System.clearProperty("https.proxyPort") else System.setProperty("https.proxyPort", previous)
        }
    }

    @Test
    fun `AC-53-14 uses the kilojoules when the calories do not fit the macros`() = runTest {
        val label = labelOf(
            """{"product_name":"Tuna","nutriments":{"energy-kcal_100g":97,"energy_100g":1038.3,"proteins_100g":21,
            "carbohydrates_100g":0.9,"fat_100g":18}}""",
        )
        assertEquals(248.16, label.nutrients.getValue(FoodField.KCAL), absoluteTolerance = 0.01)
    }

    @Test
    fun `AC-53-1 understands a pack written as text`() = runTest {
        suspend fun packOf(text: String) = labelOf("""{"product_name":"A","quantity":"$text"}""").pack?.grams
        assertEquals(480.0, packOf("6 latas de 80 gramos"))
        assertEquals(480.0, packOf("6 x 80 g"))
        assertEquals(1500.0, packOf("1,5 L"))
        assertEquals(330.0, packOf("33cl"))
        assertEquals(null, packOf("docena"))
    }
}
