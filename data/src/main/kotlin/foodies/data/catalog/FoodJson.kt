package foodies.data.catalog

import foodies.domain.food.Amount
import foodies.domain.food.CatalogFood
import foodies.domain.food.Fodmap
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Piece
import foodies.domain.food.Price
import foodies.domain.food.StoragePlace
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class FoodJson(
    val id: String,
    val name: String,
    val category: String,
    val unit: String,
    val place: String,
    val origin: String,
    val kcal: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double,
    val priceCents: Int? = null,
    val pieceGrams: Double? = null,
    val pieceName: String? = null,
    val source: String? = null,
    val energyNote: String? = null,
    val fodmapLimits: Map<String, Double>? = null,
)

private fun FoodJson.toCatalogFood() = CatalogFood(
    food = Food(
        id = FoodId(id),
        name = name,
        category = FoodCategory.valueOf(category.uppercase()),
        unit = if (unit == "ml") MeasureUnit.MILLILITER else MeasureUnit.GRAM,
        place = StoragePlace.valueOf(place.uppercase()),
        origin = FoodOrigin.valueOf(origin.uppercase()),
        nutrition = Nutrition(kcal, protein, carbs, fat, fiber),
        price = priceCents?.let(::Price),
        piece = pieceGrams?.let { Piece(Amount.ofGrams(it), pieceName) },
        source = source,
        fodmapLimits = fodmapLimits?.entries?.associate { (fodmap, grams) ->
            Fodmap.valueOf(fodmap.uppercase()) to Amount.ofGrams(grams)
        },
    ),
    energyNote = energyNote,
)

fun parseCatalogFoods(json: String): List<CatalogFood> =
    Json.decodeFromString<List<FoodJson>>(json).map(FoodJson::toCatalogFood)
