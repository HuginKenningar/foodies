package foodies.domain.exercise

import foodies.domain.food.normalizeForSearch
import foodies.domain.food.parseThousandths
import foodies.domain.weight.Weight
import java.time.LocalDate
import kotlin.math.roundToInt

private const val MINUTES_PER_HOUR = 60
private const val PERCENT = 100
private val metThousandths = 1_100L..20_000L

const val MINIMUM_CATALOG_EXERCISES = 40

@JvmInline
value class ExerciseId(val value: String)

data class Exercise(val id: ExerciseId, val name: String, val met: Double, val source: String? = null) {
    val isCustom: Boolean get() = source == null
}

enum class Intensity(val met: Double) { LIGHT(2.5), MODERATE(4.5), VIGOROUS(7.5) }

enum class ExerciseReturn(val percent: Int) {
    ALL(100), HALF(50), NONE(0);

    fun of(kcal: Int): Int = kcal * percent / PERCENT
}

data class ExerciseEntry(
    val id: Long,
    val date: LocalDate,
    val exerciseId: ExerciseId,
    val name: String,
    val met: Double,
    val weight: Weight,
    val minutes: Int,
    val kcal: Int,
)

const val NEW_EXERCISE_ENTRY_ID = 0L

fun Exercise.toEntry(date: LocalDate, weight: Weight, minutes: Int) = ExerciseEntry(
    id = NEW_EXERCISE_ENTRY_ID,
    date = date,
    exerciseId = id,
    name = name,
    met = met,
    weight = weight,
    minutes = minutes,
    kcal = exerciseKcal(met, weight, minutes),
)

fun exerciseKcal(met: Double, weight: Weight, minutes: Int): Int =
    ((met - 1) * weight.kilos * minutes / MINUTES_PER_HOUR).roundToInt()

fun parseMet(text: String): Double? = parseThousandths(text, metThousandths)?.let { it / 1000.0 }

fun exerciseProblems(exercises: List<Exercise>): List<String> {
    val repeated = exercises.groupingBy { normalizeForSearch(it.name) }.eachCount().filterValues { it > 1 }.keys.toList()
    val invalid = exercises.filter { it.isCustom || parseMet(it.met.toString()) == null }.map { it.id.value }
    return repeated + invalid
}
