package foodies.domain.progress

import foodies.domain.goal.EnergyExpenditure
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.profile.Body
import foodies.domain.weight.WeightHistory
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val TREND_RECORDS = 7
private const val FORECAST_DAYS = 90L

data class WeightPoint(val date: LocalDate, val kilos: Double)

fun WeightHistory.toPoints(): List<WeightPoint> =
    entries.sortedBy { it.date }.map { WeightPoint(it.date, it.weight.kilos) }

fun WeightHistory.trend(): List<WeightPoint> {
    val points = toPoints()
    return points.mapIndexed { index, point ->
        val recent = points.subList(maxOf(0, index + 1 - TREND_RECORDS), index + 1)
        point.copy(kilos = recent.map { it.kilos }.average())
    }
}

fun forecastOf(goal: Goal, body: Body, history: WeightHistory): List<WeightPoint> {
    val start = goal.validFrom
    val entry = history.latestUntil(start) ?: return emptyList()
    val end = if (goal.choice is GoalChoice.TargetWeight) goal.choice.date else start.plusDays(FORECAST_DAYS)
    return EnergyExpenditure(body, start, goal.adjustmentKcal)
        .weightsEating(goal.kcal.toDouble(), entry.weight.kilos)
        .take(ChronoUnit.DAYS.between(start, end).toInt() + 1)
        .mapIndexed { day, kilos -> WeightPoint(start.plusDays(day.toLong()), kilos) }
        .toList()
}
