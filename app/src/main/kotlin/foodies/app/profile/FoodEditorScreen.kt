package foodies.app.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.DeleteButton
import foodies.app.common.ErrorNote
import foodies.app.common.LocalShowsNutrition
import foodies.app.common.label
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.ScreenHeader
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodField
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.StoragePlace
import foodies.presentation.profile.FoodEditorState
import foodies.presentation.profile.FoodEditorViewModel

private val nutritionFields =
    listOf(FoodField.KCAL, FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT, FoodField.FIBER)

@Composable
fun FoodEditorScreen(state: FoodEditorState, viewModel: FoodEditorViewModel, onBack: () -> Unit) {
    val title = stringResource(if (state.isNew) R.string.create_food else R.string.edit_food)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader(title, stringResource(R.string.back), onBack)
        if (!state.isLoading) FoodForm(state, viewModel)
    }
}

@Composable
internal fun FoodForm(state: FoodEditorState, viewModel: FoodEditorViewModel) {
    FoodFields(listOf(FoodField.NAME), state.draft, state.errors, viewModel::change)
    ChipGroup(MeasureUnit.entries, state.draft.unit, MeasureUnit::label, viewModel::chooseUnit)
    if (LocalShowsNutrition.current) FoodFields(nutritionFields, state.draft, state.errors, viewModel::change)
    FoodFields(listOf(FoodField.PRICE, FoodField.PIECE), state.draft, state.errors, viewModel::change)
    FoodClassification(state, viewModel)
    FoodiesButton(stringResource(R.string.save), viewModel::save, Modifier.fillMaxWidth())
    if (state.isUsedInMenu) ErrorNote(stringResource(R.string.food_used_in_menu))
    if (!state.isNew) {
        DeleteButton(
            label = stringResource(R.string.delete_food),
            name = state.draft.text(FoodField.NAME),
            consequence = stringResource(R.string.delete_food_consequence),
            onDelete = viewModel::delete,
        )
    }
}

@Composable
private fun FoodClassification(state: FoodEditorState, viewModel: FoodEditorViewModel) {
    val draft = state.draft
    ChipGroup(
        options = FoodCategory.entries,
        selected = draft.category,
        labelOf = FoodCategory::label,
        onSelect = viewModel::chooseCategory,
        title = stringResource(R.string.category),
    )
    ChipGroup(
        options = FoodOrigin.entries,
        selected = draft.origin,
        labelOf = FoodOrigin::label,
        onSelect = viewModel::chooseOrigin,
        title = stringResource(R.string.origin),
    )
    ChipGroup(
        options = StoragePlace.entries,
        selected = draft.place,
        labelOf = StoragePlace::label,
        onSelect = viewModel::choosePlace,
        title = stringResource(R.string.place),
    )
}
