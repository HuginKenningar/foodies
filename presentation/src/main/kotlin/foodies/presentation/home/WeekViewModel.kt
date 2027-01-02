package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.toEntry
import foodies.domain.food.Portions
import foodies.domain.household.DishAtHome
import foodies.domain.household.FamilyLink
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.PlannedMeal
import foodies.domain.household.WEEK_DAYS
import foodies.domain.household.mondayOf
import foodies.domain.household.weekFrom
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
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
    family: FamilyLinkRepository,
    private val today: LocalDate = LocalDate.now(),
) : ViewModel() {
    private val input = MutableStateFlow(WeekInput(firstDay = mondayOf(today)))
    private val firstDay = input.map { it.firstDay }.distinctUntilChanged()
    private val week = combine(firstDay, household.household, household.plans, menus.menus, ::weekFrom)
    private val ownDiary = firstDay
        .flatMapLatest { combine(diary.entriesBetween(it..it.plusDays(WEEK_DAYS - 1L)), profiles.profile, family.link, ::OwnDiary) }

    val state: StateFlow<WeekState> =
        combine(input, week, pantry.items, menus.menus, ownDiary) { input, week, items, menus, own ->
            val selected = week.flatMap { it.meals }.find { it.moment == input.selected }
            WeekState(
                today = today,
                days = week,
                shortage = shortageFrom(today, week, items),
                selected = selected,
                query = input.query,
                matches = matches(input, menus),
                rations = own.rations(selected),
                me = own.link?.member,
            )
        }.toState(viewModelScope, WeekState(today))

    private class OwnDiary(val entries: List<DiaryEntry>, val profile: Profile?, val link: FamilyLink?) {
        fun rations(meal: MealAtHome?): Map<MenuId, Ration> {
            if (profile?.mode != AppMode.DIET || meal == null || !meal.isCooked) return emptyMap()
            return meal.menus.associate { menu ->
                menu.id to if (entries.any { it.isFrom(meal.moment, menu) }) Ration.RECORDED else Ration.OFFERED
            }
        }

        private fun DiaryEntry.isFrom(moment: MealMoment, menu: Menu) =
            date == moment.date && slot == moment.meal.slot && foodId == menu.id.asFood
    }

    fun previousWeek() = moveWeek(-WEEK_DAYS)

    fun nextWeek() = moveWeek(WEEK_DAYS)

    fun select(moment: MealMoment) = input.update { it.copy(selected = moment) }

    fun close() = input.update { it.copy(selected = null, query = null, replaced = null) }

    fun searchDish(query: String) = input.update { it.copy(query = query) }

    fun replaceDish(menu: Menu) = input.update { it.copy(query = "", replaced = menu.id) }

    fun stopSearching() = input.update { it.copy(query = null, replaced = null) }

    fun setHome(member: Member, isHome: Boolean) = withSelected { meal ->
        household.change { it.setHome(member.id, meal.moment, isHome) }
    }

    fun setOwnHome(moment: MealMoment, isHome: Boolean) {
        val me = state.value.me ?: return
        viewModelScope.launch { household.change { it.setHome(me, moment, isHome) } }
    }

    fun changeGuests(change: Int) =
        changePlan { it.copy(guests = (it.guests + change).coerceIn(guestsRange)) }

    fun chooseDish(menu: Menu) {
        val replaced = input.value.replaced
        changePlan { it.withDish(menu.id, replaced) }
        stopSearching()
    }

    fun removeDish(menu: Menu) = changePlan { it.withoutDish(menu.id) }

    fun serve(member: Member, menu: Menu) = changePlan { it.withChoice(member.id, menu.id) }

    fun resize(member: Member, change: Int) = changePlan { it.withSize(member.id, change) }

    fun resizeGuests(menu: Menu, change: Int) = changePlan { it.withGuestSize(menu.id, change) }

    fun changeDishGuests(dish: DishAtHome, change: Int) = changePlan { plan ->
        plan.withGuests(dish.menu.id, (dish.guests + change).coerceIn(0..plan.guests))
    }

    fun cook() = withSelected { if (it.menus.isNotEmpty() && !it.isCooked) pantry.cook(it) }

    fun undoCooking() = withSelected { pantry.undoCooking(it.moment) }

    fun recordRation(menu: Menu) = withSelected { meal ->
        if (state.value.rations[menu.id] == Ration.OFFERED) {
            val eaten = menu.weight.times(state.value.me?.let(meal.plan::sizeOf) ?: Portions.ONE)
            diary.save(menu.toFood().toEntry(eaten, meal.moment.date, meal.moment.meal.slot))
        }
    }

    private fun changePlan(change: (PlannedMeal) -> PlannedMeal) =
        withSelected { meal ->
            household.changePlan(meal.moment) { if (it.isCooked) it else change(it) }
        }

    private fun withSelected(action: suspend (MealAtHome) -> Unit) {
        val meal = state.value.selected ?: return
        viewModelScope.launch { action(meal) }
    }

    private fun moveWeek(days: Int) = input.update { it.copy(firstDay = it.firstDay.plusDays(days.toLong())) }
}
