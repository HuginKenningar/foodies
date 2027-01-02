package foodies.data.products

import foodies.domain.product.Barcode
import foodies.domain.product.ProductCatalog
import foodies.domain.product.ProductLookup
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

private const val ADDRESS = "https://world.openfoodfacts.org/api/v3/product/"
private const val FIELDS = "product_name,product_name_es,brands,quantity,product_quantity,product_quantity_unit,nutriments"
private const val TIMEOUT_MILLIS = 8_000

class OpenFoodFacts(
    private val open: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection },
) : ProductCatalog {
    override suspend fun find(barcode: Barcode): ProductLookup = withContext(Dispatchers.IO) {
        try {
            ask(open(URL("$ADDRESS${barcode.digits}?fields=$FIELDS")))
        } catch (_: IOException) {
            ProductLookup.Unavailable
        } catch (_: SerializationException) {
            ProductLookup.Unavailable
        }
    }

    private fun ask(connection: HttpURLConnection): ProductLookup = try {
        connection.connectTimeout = TIMEOUT_MILLIS
        connection.readTimeout = TIMEOUT_MILLIS
        connection.instanceFollowRedirects = false
        connection.setRequestProperty("User-Agent", "Foodies (Android)")
        when (connection.responseCode) {
            HttpURLConnection.HTTP_OK -> parseProduct(connection.inputStream.bufferedReader().use { it.readText() })
            HttpURLConnection.HTTP_NOT_FOUND -> ProductLookup.Missing
            else -> ProductLookup.Unavailable
        }
    } finally {
        connection.disconnect()
    }
}
