package foodies.app.menus

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.kcalText
import foodies.app.common.symbol
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesIconButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.designsystem.icon.FoodiesIcon
import foodies.domain.food.Food
import foodies.domain.menu.IngredientDraft
import foodies.presentation.menus.MenuEditorState
import foodies.presentation.menus.MenuEditorViewModel

private val ListHeight = 420.dp

@Composable
fun IngredientsEditor(state: MenuEditorState, viewModel: MenuEditorViewModel) {
    FoodiesCard {
        Text(stringResource(R.string.ingredients), style = MaterialTheme.typography.titleMedium)
        Note(stringResource(R.string.amounts_per_portion))
        state.draft.ingredients.forEachIndexed { position, item ->
            IngredientRow(
                item = item,
                onChange = { viewModel.changeAmount(position, it) },
                onRemove = { viewModel.removeIngredient(position) },
            )
        }
        FoodiesButton(
            text = stringResource(R.string.add_ingredient),
            onClick = { viewModel.searchFood("") },
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.SECONDARY,
        )
    }
}

@Composable
private fun IngredientRow(item: IngredientDraft, onChange: (String) -> Unit, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FoodiesTextField(
            value = item.amount,
            onValueChange = onChange,
            label = item.food.name,
            modifier = Modifier.weight(1f),
            isNumeric = true,
            suffix = item.food.unit.symbol(),
        )
        FoodiesIconButton(
            icon = FoodiesIcon.DELETE,
            label = stringResource(R.string.remove_ingredient, item.food.name),
            onClick = onRemove,
        )
    }
}

@Composable
fun IngredientPicker(query: String, foods: List<Food>, viewModel: MenuEditorViewModel) {
    val close = stringResource(R.string.close)
    FoodiesSheet(stringResource(R.string.add_ingredient), close, viewModel::stopSearching) {
        FoodiesTextField(query, viewModel::searchFood, stringResource(R.string.search_food))
        FoodList(foods, viewModel::addIngredient)
    }
}

@Composable
private fun ColumnScope.FoodList(foods: List<Food>, onSelect: (Food) -> Unit) {
    LazyColumn(Modifier.weight(1f, fill = false).height(ListHeight)) {
        items(foods, key = { it.id.value }) { food ->
            FoodiesListItem(food.name, { onSelect(food) }, value = kcalText(food.nutrition.wholeKcal))
        }
    }
}
