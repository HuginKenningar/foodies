package foodies.app.shopping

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
import foodies.app.common.Note
import foodies.app.common.label
import foodies.app.common.personLabel
import foodies.app.common.symbol
import foodies.app.home.SecondaryButton
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.presentation.home.ShoppingEditor
import foodies.presentation.home.ShoppingState
import foodies.presentation.home.ShoppingViewModel

private val ListHeight = 420.dp

@Composable
fun ShoppingSheets(state: ShoppingState, viewModel: ShoppingViewModel) {
    val close = stringResource(R.string.close)
    state.query?.let { query ->
        FoodiesSheet(stringResource(R.string.add_to_shopping), close, viewModel::close) {
            ProductSearch(query, state, viewModel)
        }
    }
    state.editor?.let { editor ->
        FoodiesSheet(editor.food.name, close, viewModel::close, scrolls = true) { AmountForm(editor, viewModel) }
    }
}

@Composable
private fun ColumnScope.ProductSearch(query: String, state: ShoppingState, viewModel: ShoppingViewModel) {
    FoodiesTextField(query, viewModel::search, stringResource(R.string.search_to_buy))
    LazyColumn(Modifier.weight(1f, fill = false).height(ListHeight)) {
        if (state.canAddNote) {
            item(key = "note") {
                FoodiesListItem(
                    title = stringResource(R.string.add_named, query.trim()),
                    onClick = viewModel::addNote,
                    detail = stringResource(R.string.only_in_list),
                )
            }
        }
        items(state.matches.supplies, key = { "supply ${it.name} ${it.id}" }) { supply ->
            FoodiesListItem(supply.name, { viewModel.choose(supply) }, detail = stringResource(supply.section.personLabel))
        }
        items(state.matches.foods, key = { "food ${it.id.value}" }) { food ->
            FoodiesListItem(food.name, { viewModel.choose(food) }, detail = stringResource(food.place.label))
        }
    }
}

@Composable
private fun AmountForm(editor: ShoppingEditor, viewModel: ShoppingViewModel) {
    val line = editor.line
    FoodiesTextField(
        value = editor.amount,
        onValueChange = viewModel::changeAmount,
        label = stringResource(R.string.amount),
        isNumeric = true,
        suffix = editor.food.unit.symbol(),
    )
    if (line != null) Note(stringResource(R.string.goes_to_pantry))
    FoodiesButton(
        text = stringResource(if (line == null) R.string.add_to_shopping else R.string.mark_bought),
        onClick = viewModel::confirm,
        modifier = Modifier.fillMaxWidth(),
        enabled = editor.parsed != null,
    )
    if (line?.isAddedByHand == true) SecondaryButton(R.string.remove_added, viewModel::removeExtra)
}
