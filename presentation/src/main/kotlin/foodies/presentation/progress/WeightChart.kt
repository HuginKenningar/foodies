package foodies.presentation.progress

import foodies.domain.progress.WeightPoint
import foodies.domain.progress.toPoints
import foodies.domain.progress.trend
import foodies.domain.weight.WeightHistory
import java.time.LocalDate

private const val MINIMUM_POINTS = 2
private const val FUTURE_SHARE = 3L

enum class Period(val days: Long?) { MONTH(30), QUARTER(90), YEAR(365), ALL(null) }

data class WeightRow(val date: LocalDate, val kilos: Double, val trend: Double, val forecast: Double?)

data class WeightChart(
    val weights: List<WeightPoint> = emptyList(),
    val trend: List<WeightPoint> = emptyList(),
    val forecast: List<WeightPoint> = emptyList(),
) {
    val hasEnoughData: Boolean get() = weights.size >= MINIMUM_POINTS

    val rows: List<WeightRow>
        get() {
            val expected = forecast.associate { it.date to it.kilos }
            return weights.zip(trend) { weight, trend ->
                WeightRow(weight.date, weight.kilos, trend.kilos, expected[weight.date])
            }.asReversed()
        }
}

internal fun weightChart(
    history: WeightHistory,
    forecast: List<WeightPoint>,
    period: Period,
    today: LocalDate,
): WeightChart {
    fun List<WeightPoint>.visible() = filter { point ->
        period.days == null || point.date > today.minusDays(period.days) &&
            point.date <= today.plusDays(period.days / FUTURE_SHARE)
    }
    return WeightChart(history.toPoints().visible(), history.trend().visible(), forecast.visible())
}
