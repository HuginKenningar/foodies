package foodies.app.exercise

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import foodies.app.R
import foodies.app.common.Note
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.presentation.exercise.AddExerciseState
import foodies.presentation.exercise.AddExerciseViewModel
import foodies.presentation.exercise.ExerciseEditor

private val ListHeight = 420.dp

@Composable
fun ExerciseSheet(viewModel: AddExerciseViewModel, onAddWeight: () -> Unit, onCreate: (String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (!state.isOpen) return
    val editor = state.editor
    val title = editor?.entry?.name ?: stringResource(R.string.add_exercise)
    FoodiesSheet(title, stringResource(R.string.close), viewModel::close) {
        when {
            editor != null -> ExerciseForm(editor, viewModel)
            state.needsWeight -> {
                Note(stringResource(R.string.exercise_needs_weight))
                FoodiesButton(stringResource(R.string.record_weight), onAddWeight, Modifier.fillMaxWidth())
            }
            else -> ExerciseSearch(state, viewModel, onCreate)
        }
    }
}

@Composable
private fun ColumnScope.ExerciseSearch(
    state: AddExerciseState,
    viewModel: AddExerciseViewModel,
    onCreate: (String) -> Unit,
) {
    FoodiesTextField(state.query, viewModel::search, stringResource(R.string.search_exercise))
    if (state.canCreateExercise) {
        FoodiesButton(
            text = stringResource(R.string.create_food_named, state.query.trim()),
            onClick = { onCreate(state.query.trim()) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    LazyColumn(Modifier.weight(1f, fill = false).height(ListHeight)) {
        items(state.matches, key = { it.id.value }) { exercise ->
            FoodiesListItem(exercise.name, onClick = { viewModel.select(exercise) })
        }
    }
}

@Composable
private fun ExerciseForm(editor: ExerciseEditor, viewModel: AddExerciseViewModel) {
    FoodiesTextField(
        value = editor.minutes,
        onValueChange = viewModel::changeMinutes,
        label = stringResource(R.string.minutes),
        isNumeric = true,
        error = if (editor.hasValidMinutes) null else stringResource(R.string.minutes_error),
    )
    FoodiesTextField(
        value = editor.kcalText,
        onValueChange = viewModel::changeKcal,
        label = stringResource(R.string.estimated_kcal),
        isNumeric = true,
        suffix = stringResource(R.string.unit_kcal),
        error = if (editor.hasValidKcal) null else stringResource(R.string.error_invalid),
    )
    Note(stringResource(R.string.exercise_note))
    FoodiesButton(
        text = stringResource(R.string.save),
        onClick = viewModel::save,
        modifier = Modifier.fillMaxWidth(),
        enabled = editor.toEntry() != null,
    )
    if (!editor.isNew) {
        FoodiesButton(
            text = stringResource(R.string.delete),
            onClick = viewModel::delete,
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.DANGER,
        )
    }
}
