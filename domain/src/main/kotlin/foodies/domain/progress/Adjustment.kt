package foodies.domain.progress

import foodies.domain.goal.EnergyExpenditure
import foodies.domain.goal.Goal
import foodies.domain.goal.KCAL_PER_KILO
import foodies.domain.profile.Body
import foodies.domain.weight.WeightHistory
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

const val ADJUSTMENT_DAYS = 28
const val MINIMUM_COMPLETE_DAYS = 21
const val MINIMUM_WEIGHTS = 10
private const val MINIMUM_DIFFERENCE_KCAL = 50

class Evidence(records: List<DayRecord>, history: WeightHistory, today: LocalDate) {
    private val window = lastDays(ADJUSTMENT_DAYS, today)
    private val complete = records.filter { it.isComplete && it.date in window }
    private val weights = history.toPoints().filter { it.date in window }

    val completeDays: Int get() = complete.size
    val weightCount: Int get() = weights.size

    val dailyKcal: Int?
        get() {
            if (completeDays < MINIMUM_COMPLETE_DAYS || weightCount < MINIMUM_WEIGHTS) return null
            val eaten = complete.map { it.consumed.wholeKcal }.average()
            val exercise = complete.map { it.exerciseKcal }.average()
            return (eaten - exercise - dailyChange(weights) * KCAL_PER_KILO).roundToInt()
        }
}

data class Adjustment(val observedKcal: Int, val estimatedKcal: Int, val proposal: Goal? = null) {
    val isRelevant: Boolean get() = abs(observedKcal - estimatedKcal) >= MINIMUM_DIFFERENCE_KCAL
}

fun adjustmentOf(
    goal: Goal,
    body: Body,
    evidence: Evidence,
    history: WeightHistory,
    today: LocalDate,
): Adjustment? {
    val observed = evidence.dailyKcal ?: return null
    val weight = (history.latestUntil(today) ?: return null).weight
    val formula = EnergyExpenditure(body, today).dailyKcal(weight.kilos).roundToInt()
    val adjustment = Adjustment(observed, formula + goal.adjustmentKcal)
    if (!adjustment.isRelevant) return adjustment
    return adjustment.copy(proposal = goal.recalculated(body, weight, today, observed - formula))
}

private fun dailyChange(points: List<WeightPoint>): Double {
    val first = points.first().date
    val days = points.map { ChronoUnit.DAYS.between(first, it.date).toDouble() }
    val meanDay = days.average()
    val meanKilos = points.map { it.kilos }.average()
    val covariance = days.zip(points) { day, point -> (day - meanDay) * (point.kilos - meanKilos) }.sum()
    return covariance / days.sumOf { (it - meanDay) * (it - meanDay) }
}
