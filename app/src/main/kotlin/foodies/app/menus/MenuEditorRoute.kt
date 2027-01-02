package foodies.app.menus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.ErrorNote
import foodies.app.common.ScreenColumn
import foodies.app.common.label
import foodies.app.common.personLabel
import foodies.app.navigation.MenuDestination
import foodies.app.navigation.MenuEditorDestination
import foodies.app.navigation.Navigator
import foodies.app.navigation.Tab
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesTextField
import foodies.designsystem.component.ScreenHeader
import foodies.domain.diary.MealSlot
import foodies.domain.menu.MenuProblem
import foodies.presentation.menus.MenuEditorState
import foodies.presentation.menus.MenuEditorViewModel

@Composable
fun MenuEditorRoute(destination: MenuEditorDestination, container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel {
        MenuEditorViewModel(container.menus, container.foods, container.diary, destination.toSource())
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.savedId) {
        state.savedId?.let {
            navigator.select(Tab.MENUS)
            navigator.open(MenuDestination(it.value))
        }
    }
    ScreenColumn {
        ScreenHeader(stringResource(R.string.menu_editor), stringResource(R.string.back), navigator::back)
        if (!state.isLoading) MenuForm(state, viewModel)
    }
    state.query?.let { IngredientPicker(it, state.foods, viewModel) }
}

@Composable
private fun MenuForm(state: MenuEditorState, viewModel: MenuEditorViewModel) {
    if (state.hasDeletedFoods) ErrorNote(stringResource(R.string.meal_with_deleted_foods))
    NameFields(state, viewModel)
    IngredientsEditor(state, viewModel)
    FoodiesTextField(
        value = state.draft.steps,
        onValueChange = { viewModel.change { copy(steps = it) } },
        label = stringResource(R.string.steps_one_per_line),
        isMultiline = true,
    )
    FoodiesButton(stringResource(R.string.save), viewModel::save, Modifier.fillMaxWidth())
    state.problems.forEach { ErrorNote(stringResource(it.personLabel)) }
}

@Composable
private fun NameFields(state: MenuEditorState, viewModel: MenuEditorViewModel) {
    FoodiesTextField(
        value = state.draft.name,
        onValueChange = { viewModel.change { copy(name = it) } },
        label = stringResource(R.string.field_name),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (MealSlot.entries - MealSlot.OTHER).forEach { slot ->
            FoodiesChip(stringResource(slot.label), slot in state.draft.slots, { viewModel.toggleSlot(slot) })
        }
    }
    FoodiesTextField(
        value = state.draft.minutes,
        onValueChange = { viewModel.change { copy(minutes = it) } },
        label = stringResource(R.string.minutes),
        isNumeric = true,
        error = if (MenuProblem.MINUTES in state.draft.problems) stringResource(R.string.menu_wrong_minutes) else null,
    )
}
