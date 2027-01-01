package foodies.app.progress

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.kilosText
import foodies.app.common.shortDateText
import foodies.designsystem.component.FoodiesSheet
import foodies.presentation.progress.WeightChart
import foodies.presentation.progress.WeightRow

@Composable
fun WeightListSheet(chart: WeightChart, onDismiss: () -> Unit) {
    FoodiesSheet(stringResource(R.string.weight_list), stringResource(R.string.close), onDismiss) {
        chart.forecast.lastOrNull()?.let {
            Note(stringResource(R.string.forecast_end, shortDateText(it.date), kilosText(it.kilos)))
        }
        LazyColumn {
            items(chart.rows, key = { it.date.toEpochDay() }) { WeightRowItem(it) }
        }
    }
}

@Composable
private fun WeightRowItem(row: WeightRow) {
    val trend = kilosText(row.trend)
    val detail = row.forecast?.let { stringResource(R.string.row_trend_forecast, trend, kilosText(it)) }
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(shortDateText(row.date), style = MaterialTheme.typography.bodyLarge)
            Note(detail ?: stringResource(R.string.row_trend, trend))
        }
        Text(kilosText(row.kilos), style = MaterialTheme.typography.labelLarge)
    }
}
