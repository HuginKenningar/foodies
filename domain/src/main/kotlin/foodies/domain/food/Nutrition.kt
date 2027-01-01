package foodies.domain.food

private const val KCAL_PER_GRAM = 4
private const val KCAL_PER_FAT_GRAM = 9
private const val KCAL_PER_FIBER_GRAM = 2
private const val MILLIGRAMS_IN_100_GRAMS = 100_000L

@JvmInline
value class Mass(val milligrams: Long) {
    val wholeGrams: Int get() = milligrams.toWhole()

    companion object {
        fun ofGrams(grams: Double) = Mass(grams.toThousandths())
    }
}

data class Nutrition(
    val milliKcal: Long,
    val protein: Mass,
    val carbs: Mass,
    val fat: Mass,
    val fiber: Mass,
) {
    constructor(kcal: Double, protein: Double, carbs: Double, fat: Double, fiber: Double) : this(
        milliKcal = kcal.toThousandths(),
        protein = Mass.ofGrams(protein),
        carbs = Mass.ofGrams(carbs),
        fat = Mass.ofGrams(fat),
        fiber = Mass.ofGrams(fiber),
    )

    val wholeKcal: Int get() = milliKcal.toWhole()

    val milliKcalFromMacros: Long
        get() = KCAL_PER_GRAM * (protein.milligrams + carbs.milligrams) +
            KCAL_PER_FAT_GRAM * fat.milligrams + KCAL_PER_FIBER_GRAM * fiber.milligrams

    val totalMass: Mass
        get() = Mass(protein.milligrams + carbs.milligrams + fat.milligrams + fiber.milligrams)

    operator fun plus(other: Nutrition) = Nutrition(
        milliKcal = milliKcal + other.milliKcal,
        protein = Mass(protein.milligrams + other.protein.milligrams),
        carbs = Mass(carbs.milligrams + other.carbs.milligrams),
        fat = Mass(fat.milligrams + other.fat.milligrams),
        fiber = Mass(fiber.milligrams + other.fiber.milligrams),
    )

    fun forAmount(amount: Amount) = scaled(amount.milligrams, MILLIGRAMS_IN_100_GRAMS)

    fun averagedOver(days: Int) = scaled(factor = 1, days.toLong())

    fun forPortions(portions: Portions) = scaled(portions.thousandths, THOUSAND)

    private fun scaled(factor: Long, divisor: Long): Nutrition {
        fun scale(value: Long) = divideRounded(value * factor, divisor)
        return Nutrition(
            milliKcal = scale(milliKcal),
            protein = Mass(scale(protein.milligrams)),
            carbs = Mass(scale(carbs.milligrams)),
            fat = Mass(scale(fat.milligrams)),
            fiber = Mass(scale(fiber.milligrams)),
        )
    }

    companion object {
        val ZERO = Nutrition(kcal = 0.0, protein = 0.0, carbs = 0.0, fat = 0.0, fiber = 0.0)
    }
}

fun Iterable<Nutrition>.total(): Nutrition = fold(Nutrition.ZERO, Nutrition::plus)
