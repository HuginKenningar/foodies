package foodies.app.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.kcalText
import foodies.app.common.macrosText
import foodies.app.common.symbol
import foodies.domain.food.Nutrition
import foodies.domain.food.toText
import foodies.presentation.home.PantryItemEditor

@Composable
internal fun NutritionFacts(editor: PantryItemEditor) {
    Facts(stringResource(R.string.nutrition_per_100, editor.food.unit.symbol()), editor.nutrition, preciseMacrosText(editor.nutrition))
    editor.total?.let { Facts(stringResource(R.string.nutrition_total), it, macrosText(it)) }
    val label = editor.label
    Note(
        if (label == null) {
            stringResource(R.string.nutrition_from_food, editor.food.name)
        } else {
            stringResource(R.string.nutrition_from_label, label.name)
        },
    )
}

@Composable
private fun Facts(title: String, nutrition: Nutrition, macros: String) =
    Note(title + ": " + kcalText(nutrition.wholeKcal) + " · " + macros)

@Composable
private fun preciseMacrosText(nutrition: Nutrition): String = stringResource(
    R.string.precise_macros,
    nutrition.protein.toText(),
    nutrition.carbs.toText(),
    nutrition.fat.toText(),
)
