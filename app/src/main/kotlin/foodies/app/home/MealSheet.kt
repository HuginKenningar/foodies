package foodies.app.home

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.Stepper
import foodies.app.common.dayName
import foodies.app.common.label
import foodies.app.menus.menuDetail
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesSwitchRow
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.household.MealAtHome
import foodies.presentation.home.WeekState
import foodies.presentation.home.WeekViewModel

private val ListHeight = 420.dp

@Composable
internal fun peopleText(meal: MealAtHome): String {
    val guests = if (meal.guests == 0) null else guestsText(meal.guests)
    val people = meal.eaters.map { it.name } + listOfNotNull(guests)
    val texts = meal.moment.meal.slot.attendance
    return if (people.isEmpty()) stringResource(texts.nobody) else stringResource(texts.people, people.joinToString())
}

@Composable
internal fun guestsText(guests: Int) = pluralStringResource(R.plurals.guests, guests, guests)

@Composable
fun MealSheet(state: WeekState, meal: MealAtHome, viewModel: WeekViewModel) {
    val query = state.query
    val close = stringResource(R.string.close)
    if (query != null) {
        FoodiesSheet(stringResource(R.string.choose_dish), close, viewModel::stopSearching) {
            DishSearch(query, state, viewModel)
        }
    } else {
        val title = stringResource(
            R.string.day_and_meal,
            dayName(meal.moment.date, state.today),
            stringResource(meal.moment.meal.slot.label).lowercase(),
        )
        FoodiesSheet(title, close, viewModel::close, scrolls = true) {
            People(meal, viewModel)
            meal.dishes.forEach { DishCard(it, meal, state.rations[it.menu.id], viewModel) }
            if (!meal.isCooked) {
                FoodiesButton(
                    text = stringResource(if (meal.dishes.isEmpty()) R.string.choose_dish else R.string.add_dish),
                    onClick = { viewModel.searchDish("") },
                    modifier = Modifier.fillMaxWidth(),
                    style = ButtonStyle.SECONDARY,
                )
            }
            if (meal.dishes.isNotEmpty()) Cooking(meal, viewModel)
        }
    }
}

@Composable
private fun People(meal: MealAtHome, viewModel: WeekViewModel) {
    val texts = meal.moment.meal.slot.attendance
    meal.attendance.forEach { (member, isHome) ->
        FoodiesSwitchRow(
            title = member.name,
            detail = stringResource(if (isHome) texts.here else texts.away),
            isOn = isHome,
            onChange = { viewModel.setHome(member, it) },
        )
    }
    if (!meal.isCooked) {
        Stepper(
            text = guestsText(meal.guests),
            lessLabel = stringResource(R.string.fewer_guests),
            moreLabel = stringResource(R.string.more_guests),
            onChange = viewModel::changeGuests,
        )
    }
}

@Composable
private fun Cooking(meal: MealAtHome, viewModel: WeekViewModel) {
    FoodiesSwitchRow(
        title = stringResource(R.string.cooked),
        detail = stringResource(R.string.cooked_detail),
        isOn = meal.isCooked,
        onChange = { if (it) viewModel.cook() else viewModel.undoCooking() },
    )
}

@Composable
private fun ColumnScope.DishSearch(query: String, state: WeekState, viewModel: WeekViewModel) {
    FoodiesTextField(query, viewModel::searchDish, stringResource(R.string.search_menu))
    LazyColumn(Modifier.weight(1f, fill = false).height(ListHeight)) {
        items(state.matches, key = { it.id.value }) { menu ->
            FoodiesListItem(menu.name, { viewModel.chooseDish(menu) }, detail = menuDetail(menu))
        }
    }
}
