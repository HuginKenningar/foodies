package foodies.app.progress

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.Note
import foodies.app.common.kilosText
import foodies.app.common.shortDateText
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.ChartAxes
import foodies.designsystem.component.ChartFrame
import foodies.designsystem.component.ChartLegend
import foodies.designsystem.component.ChartLine
import foodies.designsystem.component.ChartPoint
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.LegendItem
import foodies.designsystem.component.LineStyle
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.progress.WeightPoint
import foodies.presentation.progress.Period
import foodies.presentation.progress.ProgressState
import foodies.presentation.progress.WeightChart

private val periodLabels = mapOf(
    Period.MONTH to R.string.period_month,
    Period.QUARTER to R.string.period_quarter,
    Period.YEAR to R.string.period_year,
    Period.ALL to R.string.period_all,
)

@Composable
fun WeightChartCard(state: ProgressState, onPeriod: (Period) -> Unit) {
    var showsList by rememberSaveable { mutableStateOf(false) }
    val chart = state.chart
    FoodiesCard {
        Text(stringResource(R.string.weight), style = MaterialTheme.typography.titleMedium)
        ChipGroup(Period.entries, state.period, periodLabels::getValue, onPeriod)
        if (chart.hasEnoughData) {
            WeightCurves(chart)
            FoodiesButton(
                text = stringResource(R.string.see_list),
                onClick = { showsList = true },
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.SECONDARY,
            )
        } else {
            Note(stringResource(R.string.chart_needs_weights))
        }
    }
    if (showsList) WeightListSheet(chart) { showsList = false }
}

@Composable
private fun WeightCurves(chart: WeightChart) {
    val colors = FoodiesTheme.colors
    val series = listOf(
        Series(R.string.legend_forecast, chart.forecast, colors.accent, LineStyle.DASHED),
        Series(R.string.legend_weight, chart.weights, colors.textSecondary, LineStyle.DOTS),
        Series(R.string.legend_trend, chart.trend, colors.primary, LineStyle.SOLID),
    ).filter { it.points.isNotEmpty() }
    val points = series.flatMap { it.points }
    ChartFrame(
        lines = series.map { it.toLine() },
        description = stringResource(
            R.string.chart_description,
            kilosText(chart.weights.last().kilos),
            kilosText(chart.trend.last().kilos),
        ),
        axes = ChartAxes(
            top = kilosText(points.maxOf { it.kilos }),
            bottom = kilosText(points.minOf { it.kilos }),
            start = shortDateText(points.minOf { it.date }),
            end = shortDateText(points.maxOf { it.date }),
        ),
    )
    ChartLegend(series.map { LegendItem(stringResource(it.label), it.color) })
}

private class Series(val label: Int, val points: List<WeightPoint>, val color: Color, val style: LineStyle) {
    fun toLine() = ChartLine(
        points = points.map { ChartPoint(it.date.toEpochDay().toFloat(), it.kilos.toFloat()) },
        color = color,
        style = style,
    )
}
