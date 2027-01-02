package foodies.domain.product

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodField
import foodies.domain.food.FoodId
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.toTexts
import foodies.domain.food.withNutrients

data class FoodLabel(val name: String, val nutrition: Nutrition) {
    fun toDraft(unit: MeasureUnit) = FoodDraft(nutrition.toTexts() + (FoodField.NAME to name), unit = unit)
}

data class ProductLabel(
    val name: String,
    val unit: MeasureUnit = MeasureUnit.GRAM,
    val pack: Amount? = null,
    val nutrients: Map<FoodField, Double> = emptyMap(),
) {
    fun toDraft(): FoodDraft = FoodDraft(mapOf(FoodField.NAME to name), unit = unit).withNutrients(nutrients)
}

data class KnownProduct(val food: Food, val pack: Amount, val label: FoodLabel? = null)

sealed interface ProductLookup {
    data class Found(val label: ProductLabel) : ProductLookup

    data object Missing : ProductLookup

    data object Unavailable : ProductLookup
}

interface ProductCatalog {
    suspend fun find(barcode: Barcode): ProductLookup
}

interface ProductRepository {
    suspend fun find(barcode: Barcode): KnownProduct?

    suspend fun remember(barcode: Barcode, product: KnownProduct)

    suspend fun correct(food: FoodId, label: FoodLabel)
}
