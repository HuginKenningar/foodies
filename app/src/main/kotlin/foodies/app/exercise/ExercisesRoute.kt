package foodies.app.exercise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.navigation.ExercisesDestination
import foodies.app.navigation.Navigator
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.ScreenHeader
import foodies.domain.exercise.Exercise
import foodies.domain.exercise.metText
import foodies.presentation.exercise.ExercisesViewModel

@Composable
fun ExercisesRoute(destination: ExercisesDestination, container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel { ExercisesViewModel(container.exercises) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(destination) { destination.newName?.let(viewModel::create) }
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScreenHeader(stringResource(R.string.exercises), stringResource(R.string.back), navigator::back)
        LazyColumn(Modifier.weight(1f)) {
            item(key = "create") {
                FoodiesButton(stringResource(R.string.create_exercise), { viewModel.create() }, Modifier.fillMaxWidth())
            }
            items(state.exercises, key = { it.id.value }) { ExerciseRow(it, viewModel::edit) }
        }
    }
    state.editing?.let { ExerciseEditorSheet(it, viewModel) }
}

@Composable
private fun ExerciseRow(exercise: Exercise, onEdit: (Exercise) -> Unit) {
    val intensity = stringResource(R.string.met_value, metText(exercise.met))
    FoodiesListItem(
        title = exercise.name,
        onClick = { if (exercise.isCustom) onEdit(exercise) },
        detail = if (exercise.isCustom) stringResource(R.string.own_food_detail, intensity) else intensity,
    )
}
