package foodies.app.today

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.dayName
import foodies.designsystem.component.FoodiesDatePicker
import foodies.designsystem.component.FoodiesIconButton
import foodies.designsystem.icon.FoodiesIcon
import foodies.designsystem.theme.FoodiesTheme
import foodies.presentation.today.TodayState
import foodies.presentation.today.TodayViewModel
import java.time.LocalDate

internal val firstDay: LocalDate = LocalDate.of(2020, 1, 1)

@Composable
fun DayHeader(state: TodayState, viewModel: TodayViewModel) {
    var isPicking by rememberSaveable { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FoodiesIconButton(FoodiesIcon.PREVIOUS, stringResource(R.string.previous_day), viewModel::previousDay)
        TextButton(onClick = { isPicking = true }, modifier = Modifier.weight(1f)) {
            Text(
                text = dayName(state.date, state.today),
                style = MaterialTheme.typography.titleLarge,
                color = FoodiesTheme.colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
        }
        FoodiesIconButton(
            icon = FoodiesIcon.NEXT,
            label = stringResource(R.string.next_day),
            onClick = viewModel::nextDay,
            enabled = state.canGoForward,
        )
    }
    if (isPicking) {
        FoodiesDatePicker(
            initial = state.date,
            range = firstDay..state.today,
            confirmLabel = stringResource(R.string.choose),
            cancelLabel = stringResource(R.string.cancel),
            onPick = { date ->
                viewModel.goTo(date)
                isPicking = false
            },
            onDismiss = { isPicking = false },
        )
    }
}
