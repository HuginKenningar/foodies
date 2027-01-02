package foodies.app.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.ErrorNote
import foodies.app.common.Note
import foodies.app.common.label
import foodies.app.profile.FoodFields
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.domain.food.FoodField
import foodies.domain.food.FoodOrigin
import foodies.presentation.home.PantryItemEditor
import foodies.presentation.home.PantryViewModel
import foodies.presentation.home.ProductFacts

private val labelFields = listOf(FoodField.KCAL, FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT)

@Composable
internal fun ProductValues(product: ProductFacts, viewModel: PantryViewModel, onReadTable: () -> Unit) {
    product.corrected?.let { corrected ->
        ErrorNote(stringResource(R.string.odd_energy, corrected.wholeKcal))
        FoodiesButton(
            text = stringResource(R.string.use_energy, corrected.wholeKcal),
            onClick = { viewModel.change { correctEnergy() } },
            style = ButtonStyle.SECONDARY,
        )
    }
    if (product.nutrition == null) Note(stringResource(R.string.missing_facts))
    SecondaryButton(R.string.read_table, onReadTable)
    if (product.showsFields) {
        FoodFields(labelFields, product.draft) { field, text -> viewModel.change { write(field, text) } }
    } else {
        SecondaryButton(R.string.correct_values) { viewModel.change { openFields() } }
    }
}

@Composable
internal fun ProductLink(editor: PantryItemEditor, product: ProductFacts, viewModel: PantryViewModel) {
    if (product.isOwnFood) {
        Note(stringResource(R.string.counts_as_own))
        ChipGroup(
            options = FoodOrigin.entries,
            selected = product.draft.origin,
            labelOf = FoodOrigin::label,
            onSelect = { viewModel.change { chooseOrigin(it) } },
            title = stringResource(R.string.origin),
        )
    } else {
        Note(stringResource(R.string.counts_as, editor.food.name))
    }
    SecondaryButton(R.string.change_food) { viewModel.search("") }
    if (!product.isOwnFood && product.ownId != null) {
        SecondaryButton(R.string.keep_apart) { viewModel.change { keepApart() } }
    }
}
