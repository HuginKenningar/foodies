package foodies.domain.food

enum class FoodField { NAME, KCAL, PROTEIN, CARBS, FAT, FIBER, PRICE, PIECE }

enum class FieldError { REQUIRED, INVALID, MACROS_OVER_100 }

private val kcalRange = 0L..1_000_000L
private val macroRange = 0L..100_000L
private val priceRange = 1L..10_000_000L
private val pieceRange = 1L..10_000_000L
private val fullMass = Mass.ofGrams(100.0)
private val macroFields = setOf(FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT, FoodField.FIBER)
private val optionalFields = setOf(FoodField.FIBER, FoodField.PRICE, FoodField.PIECE)
private const val THOUSANDTHS_PER_CENT = 10L

data class FoodDraft(
    val values: Map<FoodField, String> = emptyMap(),
    val category: FoodCategory = FoodCategory.PREPARED,
    val unit: MeasureUnit = MeasureUnit.GRAM,
    val place: StoragePlace = StoragePlace.PANTRY,
    val origin: FoodOrigin = FoodOrigin.PLANT,
) {
    fun with(field: FoodField, text: String) = copy(values = values + (field to text))

    fun text(field: FoodField): String = values[field].orEmpty().trim()

    fun errors(): Map<FoodField, FieldError> {
        val errors = FoodField.entries.mapNotNull { field -> errorOf(field)?.let { field to it } }.toMap()
        if (errors.keys.any(macroFields::contains) || nutrition().totalMass.milligrams <= fullMass.milligrams) {
            return errors
        }
        return errors + macroFields.associateWith { FieldError.MACROS_OVER_100 }
    }

    fun toFood(id: FoodId): Food? {
        if (errors().isNotEmpty()) return null
        return Food(
            id = id,
            name = text(FoodField.NAME),
            category = category,
            unit = unit,
            place = place,
            origin = origin,
            nutrition = nutrition(),
            price = number(FoodField.PRICE)?.let { Price(divideRounded(it, THOUSANDTHS_PER_CENT).toInt()) },
            piece = number(FoodField.PIECE)?.let { Piece(Amount(it)) },
            source = null,
        )
    }

    private fun errorOf(field: FoodField): FieldError? = when {
        text(field).isEmpty() -> FieldError.REQUIRED.takeIf { field !in optionalFields }
        field == FoodField.NAME || number(field) != null -> null
        else -> FieldError.INVALID
    }

    private fun number(field: FoodField): Long? = parseThousandths(text(field), rangeOf(field))

    private fun rangeOf(field: FoodField) = when (field) {
        FoodField.KCAL -> kcalRange
        FoodField.PRICE -> priceRange
        FoodField.PIECE -> pieceRange
        else -> macroRange
    }

    private fun nutrition(): Nutrition {
        fun value(field: FoodField) = number(field) ?: 0
        return Nutrition(
            milliKcal = value(FoodField.KCAL),
            protein = Mass(value(FoodField.PROTEIN)),
            carbs = Mass(value(FoodField.CARBS)),
            fat = Mass(value(FoodField.FAT)),
            fiber = Mass(value(FoodField.FIBER)),
        )
    }
}
