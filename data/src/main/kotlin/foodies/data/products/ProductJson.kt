package foodies.data.products

import foodies.domain.food.Amount
import foodies.domain.food.FoodField
import foodies.domain.food.MeasureUnit
import foodies.domain.food.bestEnergy
import foodies.domain.product.ProductLabel
import foodies.domain.product.ProductLookup
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

private const val KILOJOULES_PER_KCAL = 4.184
private val packRange = 1.0..100_000.0
private val json = Json { ignoreUnknownKeys = true }

private val nutrientKeys = mapOf(
    FoodField.PROTEIN to "proteins_100g",
    FoodField.CARBS to "carbohydrates_100g",
    FoodField.FAT to "fat_100g",
    FoodField.FIBER to "fiber_100g",
)

@Serializable
private class ProductAnswer(val product: ProductJson? = null)

@Serializable
private class ProductJson(
    @SerialName("product_name") val name: String? = null,
    @SerialName("product_name_es") val spanishName: String? = null,
    val brands: String? = null,
    @SerialName("quantity") val quantityText: String? = null,
    @SerialName("product_quantity") val quantity: JsonElement? = null,
    @SerialName("product_quantity_unit") val quantityUnit: String? = null,
    val nutriments: Map<String, JsonElement> = emptyMap(),
) {
    fun toLookup(): ProductLookup {
        val title = listOf(spanishName, name, brands).firstOrNull { !it.isNullOrBlank() } ?: return ProductLookup.Missing
        val label = ProductLabel(
            name = title.trim(),
            unit = if (quantityUnit == "ml") MeasureUnit.MILLILITER else MeasureUnit.GRAM,
            pack = (quantity.toNumber() ?: packIn(quantityText.orEmpty()))?.takeIf { it in packRange }?.let(Amount::ofGrams),
            nutrients = nutrients(),
        )
        return ProductLookup.Found(label)
    }

    private fun nutrients(): Map<FoodField, Double> {
        val macros = nutrientKeys.mapNotNull { (field, key) -> nutriments[key].toNumber()?.let { field to it } }.toMap()
        val inKcal = nutriments["energy-kcal_100g"].toNumber()
        val inJoules = nutriments["energy_100g"].toNumber()?.let { it / KILOJOULES_PER_KCAL }
        val energy = bestEnergy(listOfNotNull(inKcal, inJoules), macros) ?: return macros
        return macros + (FoodField.KCAL to energy)
    }
}

private val packText = Regex("(?:(\\d{1,2}) ?[a-zx× ]{1,12} ?)?(\\d+(?:[.,]\\d+)?) ?(kg|gr?|gramos|ml|cl|l)\\b", RegexOption.IGNORE_CASE)
private val unitSizes = mapOf("kg" to 1_000.0, "l" to 1_000.0, "cl" to 10.0)

private fun packIn(text: String): Double? = packText.find(text)?.destructured?.let { (count, size, unit) ->
    size.replace(',', '.').toDouble() * (count.toIntOrNull() ?: 1) * (unitSizes[unit.lowercase()] ?: 1.0)
}

private fun JsonElement?.toNumber(): Double? = (this as? JsonPrimitive)?.content?.toDoubleOrNull()

internal fun parseProduct(text: String): ProductLookup =
    json.decodeFromString<ProductAnswer>(text).product?.toLookup() ?: ProductLookup.Missing
