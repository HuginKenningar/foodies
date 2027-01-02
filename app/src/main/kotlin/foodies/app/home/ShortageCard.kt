package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.amountText
import foodies.app.common.costText
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.Shortage

@Composable
fun ShortageCard(shortage: Shortage) {
    var showsList by rememberSaveable { mutableStateOf(false) }
    val count = shortage.missing.size
    FoodiesCard {
        if (count == 0) {
            Text(stringResource(R.string.shortage), style = MaterialTheme.typography.titleMedium)
            Note(stringResource(R.string.nothing_missing))
        } else {
            FoodiesListItem(
                title = stringResource(R.string.shortage),
                onClick = { showsList = !showsList },
                detail = pluralStringResource(R.plurals.missing_foods, count, count, costText(shortage.cost)),
                value = stringResource(if (showsList) R.string.hide_list else R.string.see_list),
            )
            if (showsList) shortage.missing.forEach { MissingRow(it) }
        }
    }
}

@Composable
private fun MissingRow(ingredient: MenuIngredient) {
    val (food, amount) = ingredient
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Text(food.name, Modifier.weight(1f))
        Text(amountText(amount, food.unit), style = MaterialTheme.typography.labelLarge)
    }
}
