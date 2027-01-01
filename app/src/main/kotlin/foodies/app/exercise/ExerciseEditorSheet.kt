package foodies.app.exercise

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.Note
import foodies.app.common.personLabel
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.exercise.Intensity
import foodies.presentation.exercise.EditingExercise
import foodies.presentation.exercise.ExercisesViewModel

@Composable
fun ExerciseEditorSheet(editing: EditingExercise, viewModel: ExercisesViewModel) {
    val isNew = editing.id == null
    val title = stringResource(if (isNew) R.string.create_exercise else R.string.edit_exercise)
    FoodiesSheet(title, stringResource(R.string.close), viewModel::close) {
        FoodiesTextField(
            value = editing.draft.name,
            onValueChange = viewModel::changeName,
            label = stringResource(R.string.field_name),
            error = if (editing.hasWrongName) stringResource(R.string.error_required) else null,
        )
        ChipGroup(
            options = Intensity.entries,
            selected = editing.draft.intensity,
            labelOf = Intensity::personLabel,
            onSelect = viewModel::chooseIntensity,
            title = stringResource(R.string.intensity),
        )
        FoodiesTextField(
            value = editing.draft.met,
            onValueChange = viewModel::changeMet,
            label = stringResource(R.string.met),
            isNumeric = true,
            error = if (editing.hasWrongMet) stringResource(R.string.met_error) else null,
        )
        Note(stringResource(R.string.met_note))
        FoodiesButton(stringResource(R.string.save), viewModel::save, Modifier.fillMaxWidth())
        if (!isNew) {
            FoodiesButton(
                text = stringResource(R.string.delete),
                onClick = viewModel::delete,
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.DANGER,
            )
        }
    }
}
