package foodies.app.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.label
import foodies.app.common.symbol
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesSheet
import foodies.domain.diary.MealSlot
import foodies.presentation.diary.AddFoodState
import foodies.presentation.diary.AddFoodViewModel
import foodies.presentation.diary.AmountEditor

@Composable
fun AddFoodSheet(state: AddFoodState, viewModel: AddFoodViewModel, onCreateFood: (String) -> Unit) {
    val selected = state.selected
    val title = selected?.food?.name ?: stringResource(R.string.add_food)
    FoodiesSheet(title, stringResource(R.string.close), viewModel::close) {
        ChipGroup(MealSlot.entries, state.target?.slot, MealSlot::label, viewModel::chooseSlot)
        if (selected == null) {
            FoodSearch(state, viewModel, onCreateFood)
        } else {
            MeasureChips(selected.editor, viewModel::measureInPieces)
            AmountForm(selected.editor, viewModel::changeAmount)
            AddActions(canSave = selected.editor.amount != null, viewModel)
        }
    }
}

@Composable
private fun MeasureChips(editor: AmountEditor, onMeasureInPieces: (Boolean) -> Unit) {
    if (editor.piece == null) return
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FoodiesChip(stringResource(pieceLabel(editor)), editor.inPieces, { onMeasureInPieces(true) })
        FoodiesChip(editor.unit.symbol(), !editor.inPieces, { onMeasureInPieces(false) })
    }
}

@Composable
private fun AddActions(canSave: Boolean, viewModel: AddFoodViewModel) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FoodiesButton(
            text = stringResource(R.string.another_food),
            onClick = viewModel::backToSearch,
            modifier = Modifier.weight(1f),
            style = ButtonStyle.SECONDARY,
        )
        FoodiesButton(
            text = stringResource(R.string.save),
            onClick = viewModel::save,
            modifier = Modifier.weight(1f),
            enabled = canSave,
        )
    }
}
