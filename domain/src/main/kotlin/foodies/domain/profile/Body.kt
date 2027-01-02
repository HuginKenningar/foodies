package foodies.domain.profile

import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val ADULT_AGE = 18

enum class Sex { FEMALE, MALE }

enum class Activity(val factor: Double) { SEDENTARY(1.30), LIGHT(1.45), ACTIVE(1.60), VERY_ACTIVE(1.80) }

data class Body(
    val sex: Sex,
    val birthDate: LocalDate,
    val heightCm: Int,
    val activity: Activity,
    val isPregnantOrNursing: Boolean = false,
) {
    fun ageOn(date: LocalDate): Int = ChronoUnit.YEARS.between(birthDate, date).toInt()

    fun canHaveGoal(today: LocalDate): Boolean = ageOn(today) >= ADULT_AGE && !isPregnantOrNursing
}
