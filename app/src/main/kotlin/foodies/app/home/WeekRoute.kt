package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import foodies.app.common.dayName
import foodies.app.common.label
import foodies.app.common.shortDateText
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesIconButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.icon.FoodiesIcon
import foodies.domain.household.DayAtHome
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.presentation.home.WeekViewModel
import java.time.LocalDate

internal val SectionPadding = PaddingValues(16.dp)

@Composable
fun WeekRoute(container: DataContainer) {
    val viewModel = viewModel {
        WeekViewModel(container.household, container.pantry, container.menus, container.diary, container.profile)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = SectionPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "header") {
            WeekHeader(state.days.firstOrNull()?.date ?: state.today, viewModel::previousWeek, viewModel::nextWeek)
        }
        item(key = "shortage") { ShortageCard(state.shortage) }
        items(state.days, key = { it.date.toEpochDay() }) { DayCard(it, state.today, viewModel::select) }
    }
    state.selected?.let { MealSheet(state, it, viewModel) }
}

@Composable
private fun WeekHeader(firstDay: LocalDate, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        FoodiesIconButton(FoodiesIcon.PREVIOUS, stringResource(R.string.previous_week), onPrevious)
        Text(
            text = stringResource(R.string.next_days, shortDateText(firstDay)),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
        )
        FoodiesIconButton(FoodiesIcon.NEXT, stringResource(R.string.next_week), onNext)
    }
}

@Composable
private fun DayCard(day: DayAtHome, today: LocalDate, onSelect: (MealMoment) -> Unit) {
    FoodiesCard {
        Text(dayName(day.date, today), style = MaterialTheme.typography.titleMedium)
        day.meals.forEach { MealRow(it, onSelect) }
    }
}

@Composable
private fun MealRow(meal: MealAtHome, onSelect: (MealMoment) -> Unit) {
    val name = stringResource(meal.moment.meal.slot.label)
    val people = peopleText(meal)
    FoodiesListItem(
        title = meal.menu?.let { stringResource(R.string.meal_with_dish, name, it.name) } ?: name,
        onClick = { onSelect(meal.moment) },
        detail = if (meal.isCooked) stringResource(R.string.cooked_by, people) else people,
    )
    UnsuitedNote(meal)
}

@Composable
internal fun UnsuitedNote(meal: MealAtHome) {
    if (meal.unsuited.isNotEmpty()) {
        ErrorNote(stringResource(R.string.unsuited, meal.unsuited.joinToString { it.name }))
    }
}
