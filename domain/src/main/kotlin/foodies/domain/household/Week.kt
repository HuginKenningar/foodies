package foodies.domain.household

import foodies.domain.menu.Menu
import java.time.DayOfWeek
import java.time.LocalDate

const val WEEK_DAYS = 7

data class DayAtHome(val date: LocalDate, val meals: List<MealAtHome>)

fun mondayOf(date: LocalDate): LocalDate = date.with(DayOfWeek.MONDAY)

fun weekFrom(firstDay: LocalDate, household: Household, plans: List<PlannedMeal>, menus: List<Menu>): List<DayAtHome> {
    val plansByMoment = plans.associateBy { it.moment }
    val menusById = menus.associateBy { it.id }
    return List(WEEK_DAYS) { day ->
        val date = firstDay.plusDays(day.toLong())
        DayAtHome(date, HomeMeal.entries.map { meal ->
            val moment = MealMoment(date, meal)
            val plan = plansByMoment[moment] ?: PlannedMeal(moment)
            val dishes = plan.dishes.filter { it.menuId in menusById }
            MealAtHome(
                plan = plan.copy(dishes = dishes),
                attendance = household.members.map { Attendance(it, household.isHome(it, moment)) },
                menus = dishes.mapNotNull { menusById[it.menuId] },
            )
        })
    }
}
