package foodies.app.home

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.LocalShowsNutrition
import foodies.app.common.Note
import foodies.app.common.label
import foodies.app.common.shortDateText
import foodies.app.common.symbol
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.DateFieldTexts
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesDateField
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.food.StoragePlace
import foodies.presentation.home.PantryItemEditor
import foodies.presentation.home.PantryState
import foodies.presentation.home.PantryViewModel
import java.time.LocalDate

private const val LONGEST_EXPIRY_YEARS = 10L
private val ListHeight = 420.dp

@Composable
fun PantrySheets(state: PantryState, viewModel: PantryViewModel, onReadTable: () -> Unit) {
    val close = stringResource(R.string.close)
    state.query?.let { query ->
        FoodiesSheet(stringResource(if (state.editor == null) R.string.add_to_pantry else R.string.counts_as_which), close, viewModel::close) {
            FoodSearch(query, state, viewModel)
        }
    }
    if (state.query != null) return
    state.editor?.let { editor ->
        FoodiesSheet(editor.name, close, viewModel::close, scrolls = true) {
            ItemForm(editor, state.today, viewModel, onReadTable)
            editor.product?.let { ProductLink(editor, it, viewModel) }
            if (editor.barcode != null) ProductSource()
        }
    }
}

@Composable
private fun ColumnScope.FoodSearch(query: String, state: PantryState, viewModel: PantryViewModel) {
    FoodiesTextField(query, viewModel::search, stringResource(R.string.search_food))
    LazyColumn(Modifier.weight(1f, fill = false).height(ListHeight)) {
        items(state.foods, key = { it.id.value }) { food ->
            FoodiesListItem(food.name, { viewModel.choose(food) }, detail = stringResource(food.place.label))
        }
    }
}

@Composable
private fun ItemForm(editor: PantryItemEditor, today: LocalDate, viewModel: PantryViewModel, onReadTable: () -> Unit) {
    FoodiesTextField(
        value = editor.amount,
        onValueChange = { viewModel.change { copy(amount = it) } },
        label = stringResource(R.string.amount),
        isNumeric = true,
        suffix = editor.food.unit.symbol(),
    )
    if (editor.barcode != null && editor.amount.isBlank()) Note(stringResource(R.string.unknown_pack))
    if (LocalShowsNutrition.current) {
        NutritionFacts(editor)
        editor.product?.let { ProductValues(it, viewModel, onReadTable) }
    }
    ChipGroup(StoragePlace.entries, editor.place, StoragePlace::label, { viewModel.change { copy(place = it) } })
    ExpiryField(editor, today, viewModel)
    FoodiesButton(
        text = stringResource(R.string.save),
        onClick = viewModel::save,
        modifier = Modifier.fillMaxWidth(),
        enabled = editor.toItem() != null,
    )
    if (!editor.isNew) {
        FoodiesButton(stringResource(R.string.delete), viewModel::delete, Modifier.fillMaxWidth(), ButtonStyle.DANGER)
    }
}

@Composable
private fun ExpiryField(editor: PantryItemEditor, today: LocalDate, viewModel: PantryViewModel) {
    val date = editor.expiresOn
    FoodiesDateField(
        value = date?.let { shortDateText(it) } ?: stringResource(R.string.no_expiry),
        initial = date ?: today,
        range = today.minusYears(1)..today.plusYears(LONGEST_EXPIRY_YEARS),
        texts = DateFieldTexts(
            label = stringResource(R.string.expiry),
            confirm = stringResource(R.string.choose),
            cancel = stringResource(R.string.cancel),
        ),
        onPick = { viewModel.change { copy(expiresOn = it) } },
    )
}
