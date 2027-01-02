package foodies.app.diary

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.amountText
import foodies.app.common.kcalText
import foodies.app.common.label
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesTextField
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.diary.FoodMatch
import foodies.presentation.diary.AddFoodState
import foodies.presentation.diary.AddFoodViewModel

@Composable
fun ColumnScope.FoodSearch(state: AddFoodState, viewModel: AddFoodViewModel, onCreateFood: (String) -> Unit) {
    FoodiesTextField(state.query, viewModel::search, stringResource(R.string.search_food))
    searchHint(state)?.let {
        Text(
            text = stringResource(it),
            style = MaterialTheme.typography.bodyMedium,
            color = FoodiesTheme.colors.textSecondary,
        )
    }
    if (state.canCreateFood) {
        FoodiesButton(
            text = stringResource(R.string.create_food_named, state.query.trim()),
            onClick = { onCreateFood(state.query.trim()) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    LazyColumn(Modifier.weight(1f, fill = false).height(ListHeight)) {
        items(state.matches, key = { it.food.id.value }) { MatchRow(it, viewModel::select) }
    }
}

private val ListHeight = 420.dp

private fun searchHint(state: AddFoodState): Int? = when {
    state.canCreateFood -> R.string.no_results
    state.query.isNotBlank() -> null
    state.matches.isEmpty() -> R.string.no_recents
    else -> R.string.recents
}

@Composable
private fun MatchRow(match: FoodMatch, onSelect: (FoodMatch) -> Unit) {
    val amount = match.lastAmount
    FoodiesListItem(
        title = match.food.name,
        onClick = { onSelect(match) },
        detail = if (amount == null) {
            stringResource(match.food.unit.label)
        } else {
            stringResource(R.string.last_amount, amountText(amount, match.food.unit))
        },
        value = kcalText(match.nutrition.wholeKcal),
    )
}
