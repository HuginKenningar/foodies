package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.toEntry
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.PlannedMeal
import foodies.domain.household.WEEK_DAYS
import foodies.domain.household.weekFrom
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuRepository
import foodies.domain.menu.asFood
import foodies.domain.menu.toFood
import foodies.domain.pantry.PantryRepository
import foodies.domain.profile.AppMode
import foodies.domain.profile.Profile
import foodies.domain.profile.ProfileRepository
import foodies.presentation.common.toState
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val guestsRange = 0..20

@OptIn(ExperimentalCoroutinesApi::class)
class WeekViewModel(
    private val household: HouseholdRepository,
    private val pantry: PantryRepository,
    menus: MenuRepository,
    private val diary: DiaryRepository,
    profiles: ProfileRepository,
    private val today: LocalDate = LocalDate.now(),
) : ViewModel() {
    private val input = MutableStateFlow(WeekInput(firstDay = today))
    private val firstDay = input.map { it.firstDay }.distinctUntilChanged()
    private val week = combine(firstDay, household.household, household.plans, menus.menus, ::weekFrom)
    private val ownDiary = firstDay
        .flatMapLatest { combine(diary.entriesBetween(it..it.plusDays(WEEK_DAYS - 1L)), profiles.profile, ::OwnDiary) }

    val state: StateFlow<WeekState> =
        combine(input, week, pantry.items, menus.menus, ownDiary) { input, week, items, menus, own ->
            val selected = week.flatMap { it.meals }.find { it.moment == input.selected }
            WeekState(today, week, shortageFrom(today, week, items), selected, input.query, matches(input, menus), own.ration(selected))
        }.toState(viewModelScope, WeekState(today))

    private class OwnDiary(val entries: List<DiaryEntry>, val profile: Profile?) {
        fun ration(meal: MealAtHome?): Ration {
            val menu = meal?.menu
            return when {
                profile?.mode != AppMode.DIET || menu == null || !meal.isCooked -> Ration.NOT_OFFERED
                entries.any { it.isFrom(meal.moment, menu) } -> Ration.RECORDED
                else -> Ration.OFFERED
            }
        }

        private fun DiaryEntry.isFrom(moment: MealMoment, menu: Menu) =
            date == moment.date && slot == moment.meal.slot && foodId == menu.id.asFood
    }

    fun previousWeek() = moveWeek(-WEEK_DAYS)

    fun nextWeek() = moveWeek(WEEK_DAYS)

    fun select(moment: MealMoment) = input.update { it.copy(selected = moment) }

    fun close() = input.update { it.copy(selected = null, query = null) }

    fun searchDish(query: String) = input.update { it.copy(query = query) }

    fun stopSearching() = input.update { it.copy(query = null) }

    fun setHome(member: Member, isHome: Boolean) = withSelected { meal ->
        household.change { it.setHome(member.id, meal.moment, isHome) }
    }

    fun changeGuests(change: Int) =
        changePlan { it.copy(guests = (it.guests + change).coerceIn(guestsRange)) }

    fun chooseDish(menu: Menu) {
        changePlan { it.copy(menuId = menu.id) }
        stopSearching()
    }

    fun removeDish() = changePlan { it.copy(menuId = null) }

    fun cook() = withSelected { if (it.menu != null && !it.isCooked) pantry.cook(it) }

    fun undoCooking() = withSelected { pantry.undoCooking(it.moment) }

    fun recordRation() = withSelected { meal ->
        val menu = meal.menu ?: return@withSelected
        if (state.value.ration == Ration.OFFERED) {
            diary.save(menu.toFood().toEntry(menu.weight, meal.moment.date, meal.moment.meal.slot))
        }
    }

    private fun changePlan(change: (PlannedMeal) -> PlannedMeal) =
        withSelected { if (!it.isCooked) household.save(change(it.plan)) }

    private fun withSelected(action: suspend (MealAtHome) -> Unit) {
        val meal = state.value.selected ?: return
        viewModelScope.launch { action(meal) }
    }

    private fun moveWeek(days: Int) = input.update { it.copy(firstDay = it.firstDay.plusDays(days.toLong())) }
}
