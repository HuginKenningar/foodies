package foodies.app.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.dayName
import foodies.app.common.kcalText
import foodies.app.common.weightText
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesIconButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSwitchRow
import foodies.designsystem.icon.FoodiesIcon
import foodies.presentation.today.TodayState

@Composable
fun ExerciseCard(state: TodayState, actions: TodayActions) {
    val detail = if (state.exercises.isEmpty()) {
        stringResource(R.string.empty_meal)
    } else {
        stringResource(R.string.exercise_returned, kcalText(state.summary.returnedKcal))
    }
    RecordCard(R.string.exercise, detail, FoodiesIcon.ADD, R.string.add_exercise, actions.onAddExercise) {
        state.exercises.forEach { entry ->
            FoodiesListItem(
                title = entry.name,
                onClick = { actions.onEditExercise(entry) },
                detail = stringResource(R.string.minutes_value, entry.minutes),
                value = kcalText(entry.kcal),
            )
        }
    }
}

@Composable
fun WeightCard(state: TodayState, onWeight: () -> Unit) {
    val entry = state.weight
    val detail = if (entry == null) {
        stringResource(R.string.empty_meal)
    } else {
        stringResource(R.string.weight_on, weightText(entry.weight), dayName(entry.date, state.today))
    }
    RecordCard(R.string.weight, detail, FoodiesIcon.EDIT, R.string.record_weight, onWeight) {}
}

@Composable
fun CompleteDayCard(isComplete: Boolean, onChange: (Boolean) -> Unit) {
    FoodiesCard {
        FoodiesSwitchRow(
            title = stringResource(R.string.complete_day),
            detail = stringResource(R.string.complete_day_detail),
            isOn = isComplete,
            onChange = onChange,
        )
    }
}

@Composable
private fun RecordCard(
    title: Int,
    detail: String,
    icon: FoodiesIcon,
    action: Int,
    onAction: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    FoodiesCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                Note(detail)
            }
            FoodiesIconButton(icon, stringResource(action), onAction)
        }
        content()
    }
}
