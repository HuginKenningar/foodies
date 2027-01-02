package foodies.app.menus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.ServingsStepper
import foodies.app.common.amountText
import foodies.app.common.costText
import foodies.app.common.kcalInDiet
import foodies.app.common.label
import foodies.app.common.macrosText
import foodies.app.common.personLabel
import foodies.app.common.tagsInDiet
import foodies.designsystem.component.FoodiesCard
import foodies.domain.menu.Menu

@Composable
fun menuDetail(menu: Menu): String {
    val minutes = if (menu.minutes == 0) null else stringResource(R.string.minutes_value, menu.minutes)
    val slots = menu.slots.map { stringResource(it.label) }
    val tags = tagsInDiet(menu.tags).map { stringResource(it.personLabel) }
    return (listOfNotNull(minutes, stringResource(menu.diet.personLabel)) + slots + tags).joinToString(" · ")
}

@Composable
fun PortionCard(menu: Menu) {
    FoodiesCard {
        Text(stringResource(R.string.per_portion), style = MaterialTheme.typography.titleMedium)
        Totals(menu)
    }
}

@Composable
private fun Totals(menu: Menu) {
    kcalInDiet(menu.nutrition)?.let {
        Text(it, style = MaterialTheme.typography.headlineMedium)
        Note(macrosText(menu.nutrition))
    }
    Note(stringResource(R.string.approximate_cost, costText(menu.cost)))
}

@Composable
fun IngredientsCard(prepared: Menu, servings: Int, onChangeServings: (Int) -> Unit) {
    FoodiesCard {
        Text(stringResource(R.string.ingredients), style = MaterialTheme.typography.titleMedium)
        ServingsStepper(servings, onChangeServings)
        prepared.ingredients.forEach { (food, amount) ->
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                Text(food.name, Modifier.weight(1f))
                Text(amountText(amount, food.unit), style = MaterialTheme.typography.labelLarge)
            }
        }
        if (servings > 1) {
            Text(stringResource(R.string.total), style = MaterialTheme.typography.titleMedium)
            Totals(prepared)
        }
    }
}

@Composable
fun StepsCard(steps: List<String>) {
    FoodiesCard {
        Text(stringResource(R.string.steps), style = MaterialTheme.typography.titleMedium)
        steps.forEachIndexed { index, step ->
            Row(Modifier.padding(vertical = 2.dp), Arrangement.spacedBy(12.dp)) {
                Text("${index + 1}", style = MaterialTheme.typography.labelLarge)
                Text(step, Modifier.weight(1f))
            }
        }
    }
}
