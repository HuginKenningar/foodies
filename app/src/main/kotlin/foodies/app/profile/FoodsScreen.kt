package foodies.app.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.kcalText
import foodies.app.common.priceText
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesTextField
import foodies.designsystem.component.ScreenHeader
import foodies.domain.food.Food
import foodies.presentation.profile.FoodsState
import foodies.presentation.profile.FoodsViewModel

@Composable
fun FoodsScreen(
    state: FoodsState,
    viewModel: FoodsViewModel,
    onBack: () -> Unit,
    onOpenEditor: (String?) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScreenHeader(stringResource(R.string.foods_and_prices), stringResource(R.string.back), onBack)
        FoodiesTextField(state.query, viewModel::search, stringResource(R.string.search_food))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            FoodiesChip(
                text = stringResource(R.string.only_own),
                selected = state.onlyOwn,
                onClick = { viewModel.showOnlyOwn(!state.onlyOwn) },
            )
            FoodiesButton(stringResource(R.string.create_food), { onOpenEditor(null) })
        }
        LazyColumn(Modifier.weight(1f)) {
            items(state.foods, key = { it.id.value }) { food ->
                FoodRow(food) {
                    if (food.isCustom) onOpenEditor(food.id.value) else viewModel.startPricing(food)
                }
            }
        }
    }
}

@Composable
private fun FoodRow(food: Food, onClick: () -> Unit) {
    val price = priceText(food)
    FoodiesListItem(
        title = food.name,
        onClick = onClick,
        detail = if (food.isCustom) stringResource(R.string.own_food_detail, price) else price,
        value = kcalText(food.nutrition.wholeKcal),
    )
}
