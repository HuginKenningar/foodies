package foodies.domain.product

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodField
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.decimalText
import foodies.domain.food.toThousandths

private const val NUTRIENT_DECIMALS = 3
private val shownNutrients = setOf(FoodField.KCAL, FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT)

data class FoodLabel(val name: String, val nutrition: Nutrition)

data class ProductLabel(
    val name: String,
    val unit: MeasureUnit = MeasureUnit.GRAM,
    val pack: Amount? = null,
    val nutrients: Map<FoodField, Double> = emptyMap(),
) {
    fun packFor(food: Food): Amount? = pack.takeIf { food.unit == unit }

    fun factsFor(food: Food): FoodLabel? {
        if (food.isCustom || food.unit != unit || !nutrients.keys.containsAll(shownNutrients)) return null
        return toDraft().nutritionOrNull()?.let { FoodLabel(name, it) }
    }

    fun toDraft() = FoodDraft(
        values = nutrients.mapValues { decimalText(it.value.toThousandths(), NUTRIENT_DECIMALS) } + (FoodField.NAME to name),
        unit = unit,
    )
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
}
