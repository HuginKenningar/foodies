package foodies.presentation.home

import foodies.domain.household.Attendance
import foodies.domain.household.DayAtHome
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.MemberId
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuFilter
import foodies.domain.menu.MenuFinder
import foodies.domain.menu.MenuId
import foodies.domain.pantry.PantryItem
import foodies.domain.pantry.Shortage
import foodies.domain.pantry.shortageFor
import java.time.LocalDate

enum class Ration { OFFERED, RECORDED }

data class WeekState(
    val today: LocalDate,
    val days: List<DayAtHome> = emptyList(),
    val shortage: Shortage = Shortage(),
    val selected: MealAtHome? = null,
    val query: String? = null,
    val matches: List<Menu> = emptyList(),
    val rations: Map<MenuId, Ration> = emptyMap(),
    val me: MemberId? = null,
) {
    fun ownAttendance(meal: MealAtHome): Attendance? {
        val owner = me ?: return null
        return if (meal.moment.date < today) null else meal.attendance.find { it.member.id == owner }
    }
}

internal data class WeekInput(
    val firstDay: LocalDate,
    val selected: MealMoment? = null,
    val query: String? = null,
    val replaced: MenuId? = null,
)

internal fun matches(input: WeekInput, menus: List<Menu>): List<Menu> {
    if (input.query == null || input.selected == null) return emptyList()
    val slot = if (input.query.isBlank()) input.selected.meal.slot else null
    return MenuFinder(menus).find(MenuFilter(query = input.query, slot = slot)).menus
}

internal fun shortageFrom(today: LocalDate, week: List<DayAtHome>, items: List<PantryItem>): Shortage =
    items.shortageFor(week.filter { it.date >= today }.flatMap { it.meals })
