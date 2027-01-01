package foodies.app.progress

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.kcalText
import foodies.app.common.macrosText
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.domain.progress.ADJUSTMENT_DAYS
import foodies.domain.progress.Adjustment
import foodies.domain.progress.Average
import foodies.domain.progress.MINIMUM_COMPLETE_DAYS
import foodies.domain.progress.MINIMUM_WEIGHTS
import foodies.presentation.progress.LONG_AVERAGE_DAYS
import foodies.presentation.progress.ProgressState
import foodies.presentation.progress.SHORT_AVERAGE_DAYS

@Composable
fun AveragesCard(state: ProgressState) {
    FoodiesCard {
        Text(stringResource(R.string.averages), style = MaterialTheme.typography.titleMedium)
        AverageRow(SHORT_AVERAGE_DAYS, state.shortAverage)
        AverageRow(LONG_AVERAGE_DAYS, state.longAverage)
    }
}

@Composable
private fun AverageRow(days: Int, average: Average?) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.last_days, days), style = MaterialTheme.typography.bodyLarge)
            if (average == null) {
                Note(stringResource(R.string.no_records))
            } else {
                Note(macrosText(average.consumed))
                Note(pluralStringResource(R.plurals.days_with_records, average.days, average.days))
            }
        }
        average?.let { Text(kcalText(it.consumed.wholeKcal), style = MaterialTheme.typography.titleMedium) }
    }
}

@Composable
fun AdjustmentCard(state: ProgressState, onAccept: () -> Unit) {
    val adjustment = state.adjustment
    FoodiesCard {
        Text(stringResource(R.string.adjustment), style = MaterialTheme.typography.titleMedium)
        if (adjustment == null) {
            Note(stringResource(R.string.adjustment_needs_data, ADJUSTMENT_DAYS))
            Note(stringResource(R.string.complete_days_count, state.completeDays, MINIMUM_COMPLETE_DAYS))
            Note(stringResource(R.string.weights_count, state.weightCount, MINIMUM_WEIGHTS))
        } else {
            AdjustmentDetail(adjustment, onAccept)
        }
    }
}

@Composable
private fun AdjustmentDetail(adjustment: Adjustment, onAccept: () -> Unit) {
    val observed = kcalText(adjustment.observedKcal)
    val proposal = adjustment.proposal
    Note(stringResource(R.string.observed_expenditure, observed, kcalText(adjustment.estimatedKcal)))
    if (proposal != null) {
        Text(
            text = stringResource(R.string.adjustment_proposal, kcalText(proposal.kcal)),
            style = MaterialTheme.typography.bodyLarge,
        )
        FoodiesButton(stringResource(R.string.accept_adjustment), onAccept, Modifier.fillMaxWidth())
    } else {
        Note(stringResource(if (adjustment.isRelevant) R.string.adjustment_unsafe else R.string.adjustment_fits))
    }
}
