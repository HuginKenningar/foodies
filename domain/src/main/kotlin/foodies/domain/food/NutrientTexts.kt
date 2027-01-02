package foodies.domain.food

private const val DECIMALS = 3

fun Nutrition.toTexts(): Map<FoodField, String> = mapOf(
    FoodField.KCAL to decimalText(milliKcal, DECIMALS),
    FoodField.PROTEIN to protein.toText(),
    FoodField.CARBS to carbs.toText(),
    FoodField.FAT to fat.toText(),
    FoodField.FIBER to fiber.toText(),
)

fun FoodDraft.withNutrients(nutrients: Map<FoodField, Double>): FoodDraft {
    val texts = nutrients.mapValues { decimalText(it.value.toThousandths(), DECIMALS) }
    val filled = copy(values = values - nutritionFields + texts)
    return filled.copy(values = filled.values - filled.errors().keys)
}
