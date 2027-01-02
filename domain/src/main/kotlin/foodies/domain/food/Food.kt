package foodies.domain.food

@JvmInline
value class FoodId(val value: String)

enum class MeasureUnit { GRAM, MILLILITER }

enum class FoodOrigin { MEAT, FISH, ANIMAL, PLANT }

enum class StoragePlace { FRIDGE, FREEZER, PANTRY }

enum class FoodCategory {
    MEAT, FISH, EGG_DAIRY, VEGETABLE, FRUIT, LEGUME, GRAIN, BREAD, NUT, FAT, SAUCE, DRINK, SWEET, SPICE, PREPARED,
}

@JvmInline
value class Price(val centsPerKilo: Int)

data class Piece(val weight: Amount, val name: String? = null)

data class Food(
    val id: FoodId,
    val name: String,
    val category: FoodCategory,
    val unit: MeasureUnit,
    val place: StoragePlace,
    val origin: FoodOrigin,
    val nutrition: Nutrition,
    val price: Price?,
    val piece: Piece?,
    val source: String?,
    val fodmapLimits: FodmapLimits? = null,
) {
    val isCustom: Boolean get() = source == null
}
