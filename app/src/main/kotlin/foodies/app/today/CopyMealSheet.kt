package foodies.app.today

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.dayName
import foodies.app.common.label
import foodies.designsystem.component.FoodiesDatePicker
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.domain.diary.Meal
import foodies.presentation.today.TodayState
import foodies.presentation.today.TodayViewModel

@Composable
fun CopyMealSheet(meal: Meal, state: TodayState, viewModel: TodayViewModel) {
    var isPicking by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(R.string.copy_meal_to, stringResource(meal.slot.label))
    FoodiesSheet(title, stringResource(R.string.close), viewModel::stopCopying) {
        listOf(state.today, state.today.minusDays(1)).forEach { date ->
            FoodiesListItem(dayName(date, state.today), onClick = { viewModel.copyTo(date) })
        }
        FoodiesListItem(stringResource(R.string.another_day), onClick = { isPicking = true })
    }
    if (isPicking) {
        FoodiesDatePicker(
            initial = state.date,
            range = firstDay..state.today,
            confirmLabel = stringResource(R.string.copy),
            cancelLabel = stringResource(R.string.cancel),
            onPick = viewModel::copyTo,
            onDismiss = { isPicking = false },
        )
    }
}
