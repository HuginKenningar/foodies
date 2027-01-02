package foodies.domain.household

import foodies.domain.menu.MenuId

data class PlannedDish(val menuId: MenuId, val guests: Int = 0)

data class PlannedMeal(
    val moment: MealMoment,
    val dishes: List<PlannedDish> = emptyList(),
    val guests: Int = 0,
    val isCooked: Boolean = false,
    val choices: Map<MemberId, MenuId> = emptyMap(),
) {
    fun withDish(menuId: MenuId, replaced: MenuId? = null): PlannedMeal = when {
        dishes.any { it.menuId == menuId } -> this
        replaced == null -> copy(dishes = dishes + PlannedDish(menuId))
        else -> replacing(replaced, menuId)
    }

    fun withoutDish(menuId: MenuId) =
        copy(dishes = dishes.filter { it.menuId != menuId }, choices = choices.filterValues { it != menuId })

    fun withChoice(member: MemberId, menuId: MenuId) = copy(choices = choices + (member to menuId))

    fun withGuests(menuId: MenuId, guests: Int) =
        copy(dishes = dishes.map { if (it.menuId == menuId) it.copy(guests = guests) else it })

    private fun replacing(old: MenuId, new: MenuId) = copy(
        dishes = dishes.map { if (it.menuId == old) it.copy(menuId = new) else it },
        choices = choices.filterValues { it != old },
    )
}
