package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.Stepper
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesChip
import foodies.domain.household.DishAtHome
import foodies.domain.household.MealAtHome
import foodies.presentation.home.Ration
import foodies.presentation.home.WeekViewModel

@Composable
internal fun DishCard(dish: DishAtHome, meal: MealAtHome, ration: Ration?, viewModel: WeekViewModel) {
    FoodiesCard {
        Text(dish.menu.name, style = MaterialTheme.typography.titleMedium)
        Note(rationsText(dish.servings))
        UnsuitedNote(dish.unsuited)
        if (!meal.isCooked && meal.dishes.size > 1) Sharing(dish, meal, viewModel)
        RationSizes(dish, meal, viewModel)
        if (!meal.isCooked) {
            DishButtons(dish, viewModel)
        }
        if (ration == Ration.OFFERED) {
            FoodiesButton(
                text = stringResource(R.string.add_own_ration),
                onClick = { viewModel.recordRation(dish.menu) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (ration == Ration.RECORDED) Note(stringResource(R.string.ration_recorded))
    }
}

@Composable
private fun Sharing(dish: DishAtHome, meal: MealAtHome, viewModel: WeekViewModel) {
    if (meal.eaters.isNotEmpty()) {
        Note(stringResource(meal.moment.meal.slot.attendance.choose))
        Chips {
            meal.eaters.forEach { member ->
                FoodiesChip(member.name, member in dish.eaters, { viewModel.serve(member, dish.menu) })
            }
        }
    }
    if (meal.guests == 0) return
    if (dish == meal.dishes.first()) {
        if (dish.guests > 0) Note(guestsText(dish.guests))
    } else {
        Stepper(
            text = guestsText(dish.guests),
            lessLabel = stringResource(R.string.fewer_dish_guests, dish.menu.name),
            moreLabel = stringResource(R.string.more_dish_guests, dish.menu.name),
            onChange = { viewModel.changeDishGuests(dish, it) },
        )
    }
}

@Composable
private fun DishButtons(dish: DishAtHome, viewModel: WeekViewModel) = Chips {
    FoodiesButton(stringResource(R.string.change_dish), { viewModel.replaceDish(dish.menu) }, style = ButtonStyle.SECONDARY)
    FoodiesButton(stringResource(R.string.remove_dish), { viewModel.removeDish(dish.menu) }, style = ButtonStyle.SECONDARY)
}

@Composable
private fun Chips(content: @Composable () -> Unit) =
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
