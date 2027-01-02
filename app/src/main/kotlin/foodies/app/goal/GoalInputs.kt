package foodies.app.goal

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.Note
import foodies.app.common.personLabel
import foodies.app.common.shortDateText
import foodies.app.common.weightText
import foodies.designsystem.component.DateFieldTexts
import foodies.designsystem.component.FoodiesDateField
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.goal.GoalType
import foodies.presentation.goal.GoalState
import foodies.presentation.goal.GoalViewModel

private const val USUAL_MONTHS = 3L
private const val LONGEST_DAYS = 1_825L

@Composable
fun GoalInputs(state: GoalState, viewModel: GoalViewModel) {
    val input = state.input
    state.currentWeight?.let { Note(stringResource(R.string.current_weight, weightText(it))) }
    ChipGroup(GoalType.entries, input.type, GoalType::personLabel, { viewModel.change { copy(type = it) } })
    if (input.type == GoalType.MAINTENANCE) return
    ChipGroup(
        options = listOf(true, false),
        selected = input.isByDate,
        labelOf = { if (it) R.string.goal_by_date else R.string.goal_by_percent },
        onSelect = { viewModel.change { copy(isByDate = it) } },
    )
    if (input.isByDate) TargetFields(state, viewModel) else PercentField(state, viewModel)
}

@Composable
private fun TargetFields(state: GoalState, viewModel: GoalViewModel) {
    FoodiesTextField(
        value = state.input.weight,
        onValueChange = { viewModel.change { copy(weight = it) } },
        label = stringResource(R.string.target_weight),
        isNumeric = true,
        suffix = stringResource(R.string.unit_kilo),
    )
    val date = state.input.date
    FoodiesDateField(
        value = date?.let { shortDateText(it) },
        initial = date ?: state.today.plusMonths(USUAL_MONTHS),
        range = state.today.plusDays(1)..state.today.plusDays(LONGEST_DAYS),
        texts = DateFieldTexts(
            label = stringResource(R.string.target_date),
            confirm = stringResource(R.string.choose),
            cancel = stringResource(R.string.cancel),
        ),
        onPick = { viewModel.change { copy(date = it) } },
    )
}

@Composable
private fun PercentField(state: GoalState, viewModel: GoalViewModel) {
    FoodiesTextField(
        value = state.input.percent,
        onValueChange = { viewModel.change { copy(percent = it) } },
        label = stringResource(R.string.percent_of_expenditure),
        isNumeric = true,
        suffix = stringResource(R.string.unit_percent),
    )
}
