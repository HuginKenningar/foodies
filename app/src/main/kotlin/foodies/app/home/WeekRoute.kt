package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.ErrorNote
import foodies.app.common.dayMonthText
import foodies.app.common.dayName
import foodies.app.common.label
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesIconButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.icon.FoodiesIcon
import foodies.domain.household.DayAtHome
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.WEEK_DAYS
import foodies.domain.household.mondayOf
import foodies.presentation.home.WeekState
import foodies.presentation.home.WeekViewModel
import java.time.LocalDate

internal val SectionPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp)

@Composable
fun WeekRoute(container: DataContainer) {
    val viewModel = viewModel {
        WeekViewModel(
            household = container.household,
            pantry = container.pantry,
            menus = container.menus,
            diary = container.diary,
            profiles = container.profile,
            family = container.family,
        )
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val monday = state.days.firstOrNull()?.date ?: mondayOf(state.today)
    val list = rememberLazyListState()
    LaunchedEffect(monday, state.days.isEmpty()) { list.scrollToItem(itemOfToday(state)) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WeekHeader(monday, viewModel::previousWeek, viewModel::nextWeek)
        LazyColumn(Modifier.weight(1f), list, SectionPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(key = "shortage") { ShortageCard(state.shortage) }
            items(state.days, key = { it.date.toEpochDay() }) { DayCard(it, state, viewModel) }
        }
    }
    state.selected?.let { MealSheet(state, it, viewModel) }
}

private fun itemOfToday(state: WeekState): Int {
    val day = state.days.indexOfFirst { it.date == state.today }
    return if (day > 0) day + 1 else 0
}

@Composable
private fun WeekHeader(monday: LocalDate, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        FoodiesIconButton(FoodiesIcon.PREVIOUS, stringResource(R.string.previous_week), onPrevious)
        Text(
            text = stringResource(R.string.week_range, dayMonthText(monday), dayMonthText(monday.plusDays(WEEK_DAYS - 1L))),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
        )
        FoodiesIconButton(FoodiesIcon.NEXT, stringResource(R.string.next_week), onNext)
    }
}

@Composable
private fun DayCard(day: DayAtHome, state: WeekState, viewModel: WeekViewModel) {
    FoodiesCard {
        Text(dayName(day.date, state.today), style = MaterialTheme.typography.titleMedium)
        day.meals.forEach { meal ->
            MealRow(meal, viewModel::select)
            state.ownAttendance(meal)?.let { own ->
                val text = stringResource(meal.moment.meal.slot.attendance.own)
                FoodiesChip(text, own.isHome, { viewModel.setOwnHome(meal.moment, !own.isHome) })
            }
        }
    }
}

@Composable
private fun MealRow(meal: MealAtHome, onSelect: (MealMoment) -> Unit) {
    val name = stringResource(meal.moment.meal.slot.label)
    val people = peopleText(meal)
    val dishes = meal.dishes.joinToString(" · ") { it.menu.name }
    FoodiesListItem(
        title = if (dishes.isEmpty()) name else stringResource(R.string.meal_with_dish, name, dishes),
        onClick = { onSelect(meal.moment) },
        detail = if (meal.isCooked) stringResource(R.string.cooked_by, people) else people,
    )
    UnsuitedNote(meal.unsuited)
}

@Composable
internal fun UnsuitedNote(members: List<Member>) {
    if (members.isNotEmpty()) ErrorNote(stringResource(R.string.unsuited, members.joinToString { it.name }))
}
