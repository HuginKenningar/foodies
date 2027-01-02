package foodies.app.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.amountText
import foodies.app.common.costText
import foodies.app.common.personLabel
import foodies.app.home.SecondaryButton
import foodies.app.home.SectionPadding
import foodies.data.DataContainer
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesCheckRow
import foodies.domain.shopping.FoodToBuy
import foodies.domain.shopping.Purchase
import foodies.domain.shopping.ShoppingList
import foodies.domain.shopping.ShoppingNote
import foodies.domain.supply.Supply
import foodies.presentation.home.ShoppingViewModel

@Composable
fun ShoppingRoute(container: DataContainer) {
    val viewModel = viewModel {
        with(container) { ShoppingViewModel(shopping, supplies, pantry, household, menus, foods) }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = SectionPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "add") {
            FoodiesButton(stringResource(R.string.add_to_shopping), { viewModel.search("") }, Modifier.fillMaxWidth())
        }
        if (state.list.isEmpty) item(key = "empty") { Note(stringResource(R.string.empty_shopping)) }
        if (state.list.foods.isNotEmpty()) item(key = "foods") { FoodsCard(state.list, viewModel) }
        if (state.list.supplies.isNotEmpty()) item(key = "supplies") { SuppliesCard(state.list.supplies, viewModel::buy) }
        if (state.list.notes.isNotEmpty()) item(key = "notes") { NotesCard(state.list.notes, viewModel) }
        if (state.purchases.isNotEmpty()) item(key = "bought") { PurchasesCard(state.purchases, viewModel) }
    }
    ShoppingSheets(state, viewModel)
}

@Composable
private fun FoodsCard(list: ShoppingList, viewModel: ShoppingViewModel) {
    FoodiesCard {
        CardTitle(R.string.shopping_foods)
        Note(stringResource(R.string.approximate_cost, costText(list.cost)))
        list.foods.forEach { line ->
            FoodiesCheckRow(line.food.name, isChecked = false, { viewModel.buy(line) }, detail = originText(line)) {
                FoodiesButton(amountText(line.amount, line.food.unit), { viewModel.open(line) }, style = ButtonStyle.SECONDARY)
            }
        }
    }
}

@Composable
private fun originText(line: FoodToBuy): String = stringResource(
    when {
        !line.isAddedByHand -> R.string.needed_this_week
        line.missing.milligrams == 0L -> R.string.added_by_hand
        else -> R.string.needed_and_added
    },
)

@Composable
private fun SuppliesCard(supplies: List<Supply>, onBuy: (Supply) -> Unit) {
    FoodiesCard {
        CardTitle(R.string.supplies)
        supplies.forEach { supply ->
            FoodiesCheckRow(supply.name, isChecked = false, { onBuy(supply) }, detail = stringResource(supply.stock.personLabel))
        }
    }
}

@Composable
private fun NotesCard(notes: List<ShoppingNote>, viewModel: ShoppingViewModel) {
    FoodiesCard {
        CardTitle(R.string.other_things)
        notes.forEach { note ->
            FoodiesCheckRow(note.name, isChecked = false, { viewModel.buy(note) }) {
                FoodiesButton(stringResource(R.string.remove), { viewModel.remove(note) }, style = ButtonStyle.SECONDARY)
            }
        }
    }
}

@Composable
private fun PurchasesCard(purchases: List<Purchase>, viewModel: ShoppingViewModel) {
    FoodiesCard {
        CardTitle(R.string.bought)
        Note(stringResource(R.string.bought_detail))
        purchases.forEach { purchase ->
            FoodiesCheckRow(purchase.name, isChecked = true, { viewModel.undo(purchase) }, detail = boughtAmount(purchase))
        }
        SecondaryButton(R.string.clear_bought, viewModel::clearPurchases)
    }
}

@Composable
private fun boughtAmount(purchase: Purchase): String? {
    val food = purchase.food ?: return null
    return purchase.amount?.let { amountText(it, food.unit) }
}

@Composable
private fun CardTitle(title: Int) = Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
