package foodies.data.database

import foodies.domain.food.Portions
import foodies.domain.household.MemberId
import foodies.domain.household.PlannedDish
import foodies.domain.household.PlannedMeal
import foodies.domain.menu.MenuId

private const val PAIRS = ","
private const val VALUE = ":"

internal fun PlannedMeal.toEntity() = PlannedMealEntity(
    moment = moment.toColumns(),
    menuId = dishes.firstOrNull()?.menuId?.value,
    guests = guests,
    isCooked = isCooked,
    otherDishes = dishes.drop(1).map { it.menuId.value to it.guests.toString() }.toText(),
    choices = choices.map { (member, menu) -> member.value to menu.value }.toText(),
    sizes = sizes.map { (member, size) -> member.value to size.thousandths.toString() }.toText(),
    guestSizes = guestSizes.map { (menu, size) -> menu.value to size.thousandths.toString() }.toText(),
)

internal fun PlannedMealEntity.toPlan() = PlannedMeal(
    moment = moment.toMoment(),
    dishes = listOfNotNull(menuId?.let { PlannedDish(MenuId(it)) }) +
        otherDishes.toPairs().map { (menu, guests) -> PlannedDish(MenuId(menu), guests.toInt()) },
    guests = guests,
    isCooked = isCooked,
    choices = choices.toPairs().associate { (member, menu) -> MemberId(member) to MenuId(menu) },
    sizes = sizes.toPairs().associate { (member, size) -> MemberId(member) to Portions(size.toLong()) },
    guestSizes = guestSizes.toPairs().associate { (menu, size) -> MenuId(menu) to Portions(size.toLong()) },
)

private fun List<Pair<String, String>>.toText() = joinToString(PAIRS) { (key, value) -> key + VALUE + value }

private fun String.toPairs(): List<Pair<String, String>> =
    split(PAIRS).filter(String::isNotEmpty).map { it.substringBefore(VALUE) to it.substringAfter(VALUE) }
