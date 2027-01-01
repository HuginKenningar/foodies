package foodies.domain.household

import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import java.time.LocalDate

const val WEEK_DAYS = 7

data class PlannedMeal(
    val moment: MealMoment,
    val menuId: MenuId? = null,
    val guests: Int = 0,
    val isCooked: Boolean = false,
)

data class Attendance(val member: Member, val isHome: Boolean)

data class MealAtHome(
    val moment: MealMoment,
    val attendance: List<Attendance>,
    val guests: Int = 0,
    val menu: Menu? = null,
    val isCooked: Boolean = false,
) {
    val eaters: List<Member> get() = attendance.filter { it.isHome }.map { it.member }

    val people: Int get() = eaters.size + guests

    val servings: Int get() = people.coerceAtLeast(1)

    val unsuited: List<Member> get() = if (menu == null) emptyList() else eaters.filterNot { it.canEat(menu.diet) }

    val dish: Menu? get() = menu?.forServings(servings)

    val plan: PlannedMeal get() = PlannedMeal(moment, menu?.id, guests, isCooked)
}

data class DayAtHome(val date: LocalDate, val meals: List<MealAtHome>)

fun weekFrom(firstDay: LocalDate, household: Household, plans: List<PlannedMeal>, menus: List<Menu>): List<DayAtHome> {
    val plansByMoment = plans.associateBy { it.moment }
    val menusById = menus.associateBy { it.id }
    return List(WEEK_DAYS) { day ->
        val date = firstDay.plusDays(day.toLong())
        DayAtHome(date, HomeMeal.entries.map { meal ->
            val moment = MealMoment(date, meal)
            val plan = plansByMoment[moment] ?: PlannedMeal(moment)
            MealAtHome(
                moment = moment,
                attendance = household.members.map { Attendance(it, household.isHome(it, moment)) },
                guests = plan.guests,
                menu = menusById[plan.menuId],
                isCooked = plan.isCooked,
            )
        })
    }
}
