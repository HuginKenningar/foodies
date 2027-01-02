package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.Note
import foodies.app.common.personLabel
import foodies.data.DataContainer
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySection
import foodies.presentation.home.SuppliesState
import foodies.presentation.home.SuppliesViewModel
import foodies.presentation.home.isNew

private val ListHeight = 420.dp

@Composable
fun SuppliesRoute(container: DataContainer) {
    val viewModel = viewModel { SuppliesViewModel(container.supplies) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = SectionPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "add") {
            FoodiesButton(stringResource(R.string.add_supply), { viewModel.search("") }, Modifier.fillMaxWidth())
        }
        if (state.supplies.isEmpty()) item(key = "empty") { Note(stringResource(R.string.empty_supplies)) }
        items(state.supplies, key = { it.id }) { SupplyCard(it, viewModel) }
    }
    SupplySheets(state, viewModel)
}

@Composable
private fun SupplyCard(supply: Supply, viewModel: SuppliesViewModel) {
    FoodiesCard {
        FoodiesListItem(supply.name, { viewModel.edit(supply) }, detail = stringResource(supply.section.personLabel))
        ChipGroup(Stock.entries, supply.stock, Stock::personLabel, { viewModel.setStock(supply, it) })
    }
}

@Composable
private fun SupplySheets(state: SuppliesState, viewModel: SuppliesViewModel) {
    val close = stringResource(R.string.close)
    state.query?.let { query ->
        FoodiesSheet(stringResource(R.string.add_supply), close, viewModel::close) {
            SupplySearch(query, state, viewModel)
        }
    }
    state.editor?.let { supply ->
        val title = stringResource(if (supply.isNew) R.string.add_supply else R.string.edit_supply)
        FoodiesSheet(title, close, viewModel::close, scrolls = true) { SupplyForm(supply, state.canSave, viewModel) }
    }
}

@Composable
private fun ColumnScope.SupplySearch(query: String, state: SuppliesState, viewModel: SuppliesViewModel) {
    FoodiesTextField(query, viewModel::search, stringResource(R.string.search_supply))
    Note(stringResource(R.string.choose_supplies))
    LazyColumn(Modifier.weight(1f, fill = false).height(ListHeight)) {
        item(key = "create") { FoodiesListItem(stringResource(R.string.create_supply), viewModel::create) }
        items(state.suggestions, key = { it.name }) { suggestion ->
            FoodiesListItem(
                title = suggestion.name,
                onClick = { viewModel.choose(suggestion) },
                detail = stringResource(suggestion.section.personLabel),
            )
        }
    }
}

@Composable
private fun SupplyForm(supply: Supply, canSave: Boolean, viewModel: SuppliesViewModel) {
    FoodiesTextField(supply.name, { viewModel.change { copy(name = it) } }, stringResource(R.string.member_name))
    ChipGroup(SupplySection.entries, supply.section, SupplySection::personLabel, { viewModel.change { copy(section = it) } })
    FoodiesButton(stringResource(R.string.save), viewModel::save, Modifier.fillMaxWidth(), enabled = canSave)
    if (!supply.isNew) {
        FoodiesButton(stringResource(R.string.delete), viewModel::delete, Modifier.fillMaxWidth(), ButtonStyle.DANGER)
    }
}
