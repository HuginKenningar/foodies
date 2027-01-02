package foodies.domain.food

import kotlin.math.abs

private const val MARGIN_MILLI_KCAL = 25_000L
private const val MARGIN_DIVISOR = 5

val Nutrition.hasPlausibleEnergy: Boolean
    get() = abs(milliKcal - milliKcalFromMacros) <= maxOf(MARGIN_MILLI_KCAL, milliKcalFromMacros / MARGIN_DIVISOR)

val Nutrition.withEnergyFromMacros: Nutrition get() = copy(milliKcal = milliKcalFromMacros)

fun bestEnergy(kcalOptions: List<Double>, nutrients: Map<FoodField, Double>): Double? {
    fun grams(field: FoodField) = nutrients[field] ?: 0.0
    return kcalOptions.firstOrNull { kcal ->
        Nutrition(
            kcal = kcal,
            protein = grams(FoodField.PROTEIN),
            carbs = grams(FoodField.CARBS),
            fat = grams(FoodField.FAT),
            fiber = grams(FoodField.FIBER),
        ).hasPlausibleEnergy
    } ?: kcalOptions.firstOrNull()
}
