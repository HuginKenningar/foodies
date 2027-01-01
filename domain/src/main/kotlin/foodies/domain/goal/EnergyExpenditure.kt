package foodies.domain.goal

import foodies.domain.profile.Body
import foodies.domain.profile.Sex
import java.time.LocalDate

internal const val KCAL_PER_KILO = 7_700
private const val FEMALE_OFFSET = -161
private const val MALE_OFFSET = 5

class EnergyExpenditure(private val body: Body, today: LocalDate, private val adjustmentKcal: Int = 0) {
    private val fixedKcal =
        6.25 * body.heightCm - 5 * body.ageOn(today) + if (body.sex == Sex.MALE) MALE_OFFSET else FEMALE_OFFSET

    fun restingKcal(kilos: Double): Double = 10 * kilos + fixedKcal

    fun dailyKcal(kilos: Double): Double = restingKcal(kilos) * body.activity.factor + adjustmentKcal

    fun weightsEating(kcal: Double, fromKilos: Double): Sequence<Double> =
        generateSequence(fromKilos) { kilos -> kilos + (kcal - dailyKcal(kilos)) / KCAL_PER_KILO }

    fun weightAfter(days: Int, kcal: Double, fromKilos: Double): Double = weightsEating(kcal, fromKilos).elementAt(days)
}

internal fun kcalPerDay(kilosPerWeek: Double): Double = kilosPerWeek * KCAL_PER_KILO / DAYS_PER_WEEK

internal const val DAYS_PER_WEEK = 7
