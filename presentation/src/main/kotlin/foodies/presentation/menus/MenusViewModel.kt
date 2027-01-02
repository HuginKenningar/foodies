package foodies.presentation.menus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.summaryOn
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.goal.GoalRepository
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuFilter
import foodies.domain.menu.MenuFinder
import foodies.domain.menu.MenuMatches
import foodies.domain.menu.MenuOrigin
import foodies.domain.menu.MenuRepository
import foodies.domain.menu.MenuTag
import foodies.domain.profile.ProfileRepository
import foodies.presentation.common.toState
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class MenusState(
    val filter: MenuFilter = MenuFilter(),
    val onlyFitting: Boolean = false,
    val remainingKcal: Int? = null,
    val menus: List<Menu> = emptyList(),
    val counts: Map<MenuOrigin, Int> = emptyMap(),
) {
    val activeFilters: Int
        get() = listOf(filter.slot, filter.diet, filter.maxMinutes, filter.maxKcal).count { it != null } + filter.tags.size +
            if (onlyFitting) 1 else 0
}

class MenusViewModel(
    menus: MenuRepository,
    diary: DiaryRepository,
    exercises: ExerciseRepository,
    profiles: ProfileRepository,
    goals: GoalRepository,
    today: LocalDate = LocalDate.now(),
) : ViewModel() {
    private val input = MutableStateFlow(MenusState())
    private val finder = menus.menus.map(::MenuFinder)
    private val remainingKcal = combine(
        diary.entriesOn(today),
        exercises.entriesOn(today),
        profiles.profile,
        goals.goals,
    ) { entries, exercises, profile, goals -> summaryOn(today, entries, exercises, profile, goals).remainingKcal }

    val state: StateFlow<MenusState> = combine(input, finder, remainingKcal) { input, finder, remaining ->
        val (menus, counts) = input.findIn(finder, remaining)
        input.copy(remainingKcal = remaining, menus = menus, counts = counts)
    }.toState(viewModelScope, MenusState())

    fun change(change: MenuFilter.() -> MenuFilter) = input.update { it.copy(filter = it.filter.change()) }

    fun toggle(tag: MenuTag) = change { toggled(tag) }

    fun showOnlyFitting(onlyFitting: Boolean) = input.update { it.copy(onlyFitting = onlyFitting) }

    fun clearFilters() = input.update {
        MenusState(MenuFilter(origin = it.filter.origin, query = it.filter.query))
    }
}

private fun MenusState.findIn(finder: MenuFinder, remainingKcal: Int?): MenuMatches {
    val limits = listOfNotNull(filter.maxKcal, remainingKcal.takeIf { onlyFitting })
    return finder.find(filter.copy(maxKcal = limits.minOrNull()))
}
