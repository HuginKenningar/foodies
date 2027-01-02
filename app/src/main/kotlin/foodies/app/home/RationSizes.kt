package foodies.app.home

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.LocalShowsNutrition
import foodies.app.common.Note
import foodies.app.common.Stepper
import foodies.app.common.kcalText
import foodies.domain.food.Portions
import foodies.domain.food.toText
import foodies.domain.household.DishAtHome
import foodies.domain.household.MealAtHome
import foodies.domain.household.Serving
import foodies.presentation.home.WeekViewModel

@Composable
internal fun rationsText(portions: Portions): String =
    pluralStringResource(R.plurals.rations, if (portions == Portions.ONE) 1 else 2, portions.toText())

@Composable
internal fun RationSizes(dish: DishAtHome, meal: MealAtHome, viewModel: WeekViewModel) {
    if (dish.eaters.isEmpty() && dish.guests == 0) return
    Note(stringResource(R.string.ration_sizes))
    dish.eaters.forEach { member ->
        RationSize(member.name, meal.servingOf(member, dish), meal.isCooked) { viewModel.resize(member, it) }
    }
    if (dish.guests > 0) {
        RationSize(stringResource(R.string.each_guest), meal.guestServingOf(dish), meal.isCooked) {
            viewModel.resizeGuests(dish.menu, it)
        }
    }
}

@Composable
private fun RationSize(name: String, serving: Serving, isFixed: Boolean, onChange: (Int) -> Unit) {
    val size = rationsText(serving.size)
    val detail = if (LocalShowsNutrition.current) size + " · " + kcalText(serving.kcal) else size
    val text = stringResource(R.string.ration_of, name, detail)
    if (isFixed) {
        Text(text)
    } else {
        Stepper(
            text = text,
            lessLabel = stringResource(R.string.smaller_ration, name, serving.menu.name),
            moreLabel = stringResource(R.string.bigger_ration, name, serving.menu.name),
            onChange = onChange,
        )
    }
}
