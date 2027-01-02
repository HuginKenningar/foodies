package foodies.data.database

import foodies.domain.food.Amount
import foodies.domain.food.Fodmap
import foodies.domain.food.FodmapLimits
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.Mass
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Piece
import foodies.domain.food.Price
import foodies.domain.food.StoragePlace

private const val LIMIT_SEPARATOR = ","
private const val VALUE_SEPARATOR = ":"

internal fun Food.toEntity() = FoodEntity(
    id = id.value,
    name = name,
    category = category.name,
    unit = unit.name,
    place = place.name,
    origin = origin.name,
    nutrition = nutrition.toColumns(),
    priceCents = price?.centsPerKilo,
    pieceMg = piece?.weight?.milligrams,
    pieceName = piece?.name,
    source = source,
    fodmapLimits = fodmapLimits?.toText(),
)

internal fun FoodEntity.toFood() = Food(
    id = FoodId(id),
    name = name,
    category = FoodCategory.valueOf(category),
    unit = MeasureUnit.valueOf(unit),
    place = StoragePlace.valueOf(place),
    origin = FoodOrigin.valueOf(origin),
    nutrition = nutrition.toNutrition(),
    price = priceCents?.let(::Price),
    piece = pieceMg?.let { Piece(Amount(it), pieceName) },
    source = source,
    fodmapLimits = fodmapLimits?.toFodmapLimits(),
)

private fun FodmapLimits.toText() =
    entries.joinToString(LIMIT_SEPARATOR) { (fodmap, limit) -> "${fodmap.name}$VALUE_SEPARATOR${limit.milligrams}" }

private fun String.toFodmapLimits(): FodmapLimits = split(LIMIT_SEPARATOR).filter(String::isNotEmpty).associate {
    val (fodmap, milligrams) = it.split(VALUE_SEPARATOR)
    Fodmap.valueOf(fodmap) to Amount(milligrams.toLong())
}

internal fun Nutrition.toColumns() = NutritionColumns(
    milliKcal = milliKcal,
    proteinMg = protein.milligrams,
    carbsMg = carbs.milligrams,
    fatMg = fat.milligrams,
    fiberMg = fiber.milligrams,
)

internal fun NutritionColumns.toNutrition() = Nutrition(
    milliKcal = milliKcal,
    protein = Mass(proteinMg),
    carbs = Mass(carbsMg),
    fat = Mass(fatMg),
    fiber = Mass(fiberMg),
)
