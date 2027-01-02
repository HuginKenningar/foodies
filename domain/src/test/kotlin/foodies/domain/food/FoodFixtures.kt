package foodies.domain.food

fun sampleNutrition(
    kcal: Double = 200.0,
    protein: Double = 10.0,
    carbs: Double = 31.0,
    fat: Double = 4.0,
    fiber: Double = 0.0,
) = Nutrition(kcal, protein, carbs, fat, fiber)

fun sampleFood(
    id: String = "rice",
    name: String = id,
    nutrition: Nutrition = sampleNutrition(),
    price: Price? = Price(100),
    source: String? = "sample",
    origin: FoodOrigin = FoodOrigin.PLANT,
    piece: Piece? = null,
    fodmapLimits: FodmapLimits? = null,
) = Food(
    id = FoodId(id),
    name = name,
    category = FoodCategory.GRAIN,
    unit = MeasureUnit.GRAM,
    place = StoragePlace.PANTRY,
    origin = origin,
    nutrition = nutrition,
    price = price,
    piece = piece,
    source = source,
    fodmapLimits = fodmapLimits,
)
