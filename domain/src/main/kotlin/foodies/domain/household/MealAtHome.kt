package foodies.domain.household

import foodies.domain.food.Portions
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuIngredient

data class Attendance(val member: Member, val isHome: Boolean)

data class Serving(val size: Portions, val menu: Menu) {
    val kcal: Int get() = menu.nutrition.forPortions(size).wholeKcal
}

data class DishAtHome(
    val menu: Menu,
    val eaters: List<Member>,
    val guests: Int,
    val servings: Portions,
) {
    val unsuited: List<Member> get() = eaters.filterNot { it.canEat(menu.diet) }
}

data class MealAtHome(
    val plan: PlannedMeal,
    val attendance: List<Attendance> = emptyList(),
    val menus: List<Menu> = emptyList(),
) {
    val moment: MealMoment get() = plan.moment

    val guests: Int get() = plan.guests

    val isCooked: Boolean get() = plan.isCooked

    val eaters: List<Member> = attendance.filter { it.isHome }.map { it.member }

    val dishes: List<DishAtHome> = serve()

    val unsuited: List<Member> get() = dishes.flatMap { it.unsuited }

    val ingredients: List<MenuIngredient> get() = dishes.flatMap { it.menu.forPortions(it.servings).ingredients }

    fun servingOf(member: Member, dish: DishAtHome) = Serving(plan.sizeOf(member.id), dish.menu)

    fun guestServingOf(dish: DishAtHome) = Serving(plan.guestSizeOf(dish.menu.id), dish.menu)

    private fun serve(): List<DishAtHome> {
        val eatersByMenu = eaters.groupBy { menuFor(it)?.id }
        val guestsByMenu = guestsByMenu()
        val isNobodyHome = eaters.isEmpty() && guests == 0
        return menus.map { menu ->
            val dishEaters = eatersByMenu[menu.id].orEmpty()
            val dishGuests = guestsByMenu.getValue(menu.id)
            val eaten = dishEaters.sumOf { plan.sizeOf(it.id).thousandths } +
                dishGuests * plan.guestSizeOf(menu.id).thousandths
            DishAtHome(menu, dishEaters, dishGuests, if (isNobodyHome) Portions.ONE else Portions(eaten))
        }
    }

    private fun menuFor(member: Member): Menu? =
        menus.find { it.id == plan.choices[member.id] }
            ?: menus.filter { member.canEat(it.diet) }.minByOrNull { it.diet }
            ?: menus.firstOrNull()

    private fun guestsByMenu(): Map<MenuId, Int> {
        var left = guests
        val others = plan.dishes.drop(1).associate { dish ->
            val taken = dish.guests.coerceAtMost(left)
            left -= taken
            dish.menuId to taken
        }
        return plan.dishes.take(1).associate { it.menuId to left } + others
    }
}
