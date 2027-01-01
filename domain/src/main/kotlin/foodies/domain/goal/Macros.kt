package foodies.domain.goal

import foodies.domain.profile.Body
import foodies.domain.weight.Weight

private const val KCAL_PER_GRAM = 4
private const val KCAL_PER_FAT_GRAM = 9
private const val FAT_SHARE = 0.30
private const val PROTEIN_PER_KILO = 1.6
private const val PROTEIN_PER_KILO_IN_DEFICIT = 1.8
private const val REFERENCE_BODY_MASS_INDEX = 25.0

data class Macros(val proteinGrams: Int, val carbsGrams: Int, val fatGrams: Int) {
    val kcal: Int get() = KCAL_PER_GRAM * (proteinGrams + carbsGrams) + KCAL_PER_FAT_GRAM * fatGrams

    fun excessOver(targetKcal: Int): Int = (kcal - targetKcal).coerceAtLeast(0)
}

fun proposeMacros(type: GoalType, kcal: Int, weight: Weight, body: Body): Macros {
    val referenceKilos = minOf(weight.kilos, kilosForBodyMassIndex(REFERENCE_BODY_MASS_INDEX, body))
    val perKilo = if (type == GoalType.DEFICIT) PROTEIN_PER_KILO_IN_DEFICIT else PROTEIN_PER_KILO
    val protein = perKilo * referenceKilos
    val fatKcal = kcal * FAT_SHARE
    val carbs = (kcal - fatKcal - protein * KCAL_PER_GRAM) / KCAL_PER_GRAM
    return Macros(protein.toInt(), carbs.toInt().coerceAtLeast(0), (fatKcal / KCAL_PER_FAT_GRAM).toInt())
}

internal fun kilosForBodyMassIndex(index: Double, body: Body): Double = index * body.heightCm * body.heightCm / 10_000
