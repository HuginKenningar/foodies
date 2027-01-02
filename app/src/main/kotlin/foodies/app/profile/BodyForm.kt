package foodies.app.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.ErrorNote
import foodies.app.common.Note
import foodies.app.common.personLabel
import foodies.app.common.shortDateText
import foodies.designsystem.component.DateFieldTexts
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesDateField
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.profile.Activity
import foodies.domain.profile.Sex
import foodies.presentation.profile.BodyState
import foodies.presentation.profile.BodyViewModel

private const val OLDEST_AGE = 120L
private const val USUAL_AGE = 35L

@Composable
fun BodyForm(state: BodyState, viewModel: BodyViewModel) {
    SexField(state, viewModel)
    BirthDateField(state, viewModel)
    FoodiesTextField(
        value = state.draft.height,
        onValueChange = { viewModel.change { copy(height = it) } },
        label = stringResource(R.string.height),
        isNumeric = true,
        suffix = stringResource(R.string.unit_centimeter),
        error = if (state.hasWrongHeight) stringResource(R.string.height_error) else null,
    )
    if (state.asksWeight) {
        FoodiesTextField(
            value = state.weight,
            onValueChange = viewModel::changeWeight,
            label = stringResource(R.string.weight),
            isNumeric = true,
            suffix = stringResource(R.string.unit_kilo),
            error = if (state.hasWrongWeight) stringResource(R.string.weight_error) else null,
        )
    }
    ActivityField(state, viewModel)
}

@Composable
private fun SexField(state: BodyState, viewModel: BodyViewModel) {
    ChipGroup(
        options = Sex.entries,
        selected = state.draft.sex,
        labelOf = Sex::personLabel,
        onSelect = { viewModel.change { copy(sex = it) } },
        title = stringResource(R.string.sex),
    )
    if (state.isMissingSex) ErrorNote(stringResource(R.string.error_choose))
    if (state.draft.sex == Sex.FEMALE) {
        FoodiesChip(
            text = stringResource(R.string.pregnant_or_nursing),
            selected = state.draft.isPregnantOrNursing,
            onClick = { viewModel.change { copy(isPregnantOrNursing = !isPregnantOrNursing) } },
        )
    }
}

@Composable
private fun BirthDateField(state: BodyState, viewModel: BodyViewModel) {
    val birthDate = state.draft.birthDate
    FoodiesDateField(
        value = birthDate?.let { shortDateText(it) },
        initial = birthDate ?: state.today.minusYears(USUAL_AGE),
        range = state.today.minusYears(OLDEST_AGE)..state.today.minusDays(1),
        texts = DateFieldTexts(
            label = stringResource(R.string.birth_date),
            confirm = stringResource(R.string.choose),
            cancel = stringResource(R.string.cancel),
            error = if (state.hasWrongBirthDate) stringResource(R.string.error_choose) else null,
        ),
        onPick = { viewModel.change { copy(birthDate = it) } },
    )
}

@Composable
private fun ActivityField(state: BodyState, viewModel: BodyViewModel) {
    ChipGroup(
        options = Activity.entries,
        selected = state.draft.activity,
        labelOf = Activity::personLabel,
        onSelect = { viewModel.change { copy(activity = it) } },
        title = stringResource(R.string.activity),
    )
    if (state.isMissingActivity) ErrorNote(stringResource(R.string.error_choose))
    Note(stringResource(R.string.activity_note))
}
