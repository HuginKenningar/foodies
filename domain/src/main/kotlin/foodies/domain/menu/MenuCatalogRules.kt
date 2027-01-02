package foodies.domain.menu

import foodies.domain.diary.MealSlot

const val CATALOG_MENUS = 250
val minimumMenusBySlot = mapOf(MealSlot.BREAKFAST to 30, MealSlot.SNACK to 20, MealSlot.DINNER to 50)
val minimumMenusByTags = mapOf(
    setOf(MenuTag.LOW_FODMAP) to 30,
    setOf(MenuTag.DEFICIT) to 55,
    MenuTag.entries.toSet() to 18,
)
val minimumFullyTaggedMenusBySlot = mapOf(MealSlot.BREAKFAST to 4, MealSlot.SNACK to 4, MealSlot.DINNER to 10)

private val lightKcal = 80..650
private val mainKcal = 250..1_100
private val lightSlots = setOf(MealSlot.BREAKFAST, MealSlot.SNACK)

enum class MenuCatalogProblem { DUPLICATE, MISSING_SLOT, MISSING_AMOUNT, MISSING_STEPS, UNLIKELY_ENERGY }

fun menuCatalogProblems(menus: List<Menu>): List<Pair<MenuId, MenuCatalogProblem>> {
    val ids = menus.groupingBy { it.id }.eachCount()
    val names = menus.groupingBy { it.name.lowercase() }.eachCount()
    return menus.flatMap { menu ->
        buildList {
            if (ids.getValue(menu.id) + names.getValue(menu.name.lowercase()) > 2) add(MenuCatalogProblem.DUPLICATE)
            if (menu.slots.isEmpty()) add(MenuCatalogProblem.MISSING_SLOT)
            if (menu.ingredients.any { it.amount.milligrams <= 0 }) add(MenuCatalogProblem.MISSING_AMOUNT)
            if (menu.steps.isEmpty()) add(MenuCatalogProblem.MISSING_STEPS)
            if (menu.nutrition.wholeKcal !in likelyKcal(menu)) add(MenuCatalogProblem.UNLIKELY_ENERGY)
        }.map { menu.id to it }
    }
}

private fun likelyKcal(menu: Menu) = if (lightSlots.containsAll(menu.slots)) lightKcal else mainKcal
