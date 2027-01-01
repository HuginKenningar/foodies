package foodies.app.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.priceSuffix
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.presentation.profile.FoodsState
import foodies.presentation.profile.FoodsViewModel

@Composable
fun PriceSheet(pricing: FoodsState.Pricing, viewModel: FoodsViewModel) {
    val isValid = pricing.price != null
    FoodiesSheet(pricing.food.name, stringResource(R.string.close), viewModel::stopPricing) {
        FoodiesTextField(
            value = pricing.text,
            onValueChange = viewModel::changePrice,
            label = stringResource(R.string.price),
            isNumeric = true,
            suffix = stringResource(pricing.food.unit.priceSuffix),
            error = if (isValid) null else stringResource(R.string.price_error),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FoodiesButton(
                text = stringResource(R.string.reset_price),
                onClick = viewModel::resetPrice,
                modifier = Modifier.weight(1f),
                style = ButtonStyle.SECONDARY,
            )
            FoodiesButton(
                text = stringResource(R.string.save),
                onClick = viewModel::savePrice,
                modifier = Modifier.weight(1f),
                enabled = isValid,
            )
        }
    }
}
