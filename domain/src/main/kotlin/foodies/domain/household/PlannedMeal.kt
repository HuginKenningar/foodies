package foodies.domain.household

import foodies.domain.food.Portions
import foodies.domain.menu.MenuId

private const val SIZE_STEP = 250L
private val sizeRange = 500L..2_000L

data class PlannedDish(val menuId: MenuId, val guests: Int = 0)

data class PlannedMeal(
    val moment: MealMoment,
    val dishes: List<PlannedDish> = emptyList(),
    val guests: Int = 0,
    val isCooked: Boolean = false,
    val choices: Map<MemberId, MenuId> = emptyMap(),
    val sizes: Map<MemberId, Portions> = emptyMap(),
    val guestSizes: Map<MenuId, Portions> = emptyMap(),
) {
    fun sizeOf(member: MemberId): Portions = sizes[member] ?: Portions.ONE

    fun guestSizeOf(menu: MenuId): Portions = guestSizes[menu] ?: Portions.ONE

    fun withDish(menuId: MenuId, replaced: MenuId? = null): PlannedMeal = when {
        dishes.any { it.menuId == menuId } -> this
        replaced == null -> copy(dishes = dishes + PlannedDish(menuId))
        else -> replacing(replaced, menuId)
    }

    fun withoutDish(menuId: MenuId) = copy(
        dishes = dishes.filter { it.menuId != menuId },
        choices = choices.filterValues { it != menuId },
        guestSizes = guestSizes - menuId,
    )

    fun withSize(member: MemberId, change: Int) =
        copy(sizes = sizes.withSize(member, sizeOf(member).resized(change)))

    fun withGuestSize(menuId: MenuId, change: Int) =
        copy(guestSizes = guestSizes.withSize(menuId, guestSizeOf(menuId).resized(change)))

    fun withChoice(member: MemberId, menuId: MenuId) = copy(choices = choices + (member to menuId))

    fun withGuests(menuId: MenuId, guests: Int) =
        copy(dishes = dishes.map { if (it.menuId == menuId) it.copy(guests = guests) else it })

    private fun replacing(old: MenuId, new: MenuId) = copy(
        dishes = dishes.map { if (it.menuId == old) it.copy(menuId = new) else it },
        choices = choices.filterValues { it != old },
        guestSizes = guestSizes - old,
    )
}

private fun Portions.resized(change: Int) = Portions((thousandths + change * SIZE_STEP).coerceIn(sizeRange))

private fun <K> Map<K, Portions>.withSize(key: K, size: Portions) =
    if (size == Portions.ONE) this - key else this + (key to size)
