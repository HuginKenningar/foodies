package foodies.app.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.amountText
import foodies.app.common.kcalText
import foodies.app.common.label
import foodies.app.common.macrosText
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesIconButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.icon.FoodiesIcon
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.Meal
import foodies.domain.diary.MealSlot

@Composable
fun MealCard(
    meal: Meal,
    onAdd: (MealSlot) -> Unit,
    onEdit: (DiaryEntry) -> Unit,
    onCopy: (Meal) -> Unit,
    onSaveAsMenu: (MealSlot) -> Unit,
) {
    val name = stringResource(meal.slot.label)
    FoodiesCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = mealDetail(meal),
                    style = MaterialTheme.typography.bodyMedium,
                    color = FoodiesTheme.colors.textSecondary,
                )
            }
            if (meal.entries.isNotEmpty()) {
                FoodiesIconButton(FoodiesIcon.COPY, stringResource(R.string.copy_meal, name), { onCopy(meal) })
            }
            FoodiesIconButton(FoodiesIcon.ADD, stringResource(R.string.add_to_meal, name), { onAdd(meal.slot) })
        }
        meal.entries.forEach { entry ->
            FoodiesListItem(
                title = entry.name,
                onClick = { onEdit(entry) },
                detail = amountText(entry.amount, entry.unit),
                value = kcalText(entry.nutrition.wholeKcal),
            )
        }
        if (meal.entries.size > 1) {
            TextButton(onClick = { onSaveAsMenu(meal.slot) }) { Text(stringResource(R.string.save_as_menu)) }
        }
    }
}

@Composable
private fun mealDetail(meal: Meal): String {
    if (meal.entries.isEmpty()) return stringResource(R.string.empty_meal)
    val nutrition = meal.nutrition
    return stringResource(R.string.meal_summary, kcalText(nutrition.wholeKcal), macrosText(nutrition))
}
