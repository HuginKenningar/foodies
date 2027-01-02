package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.SearchIndex

enum class MenuOrigin { ALL, CATALOG, CUSTOM }

enum class DietChoice(internal val diets: Set<Diet>) {
    MEAT(setOf(Diet.MEAT)),
    MEATLESS(Diet.entries.toSet() - Diet.MEAT),
    FISH(setOf(Diet.FISH)),
    VEGETARIAN(setOf(Diet.VEGETARIAN, Diet.VEGAN)),
    VEGAN(setOf(Diet.VEGAN)),
}

data class MenuFilter(
    val origin: MenuOrigin = MenuOrigin.ALL,
    val query: String = "",
    val slot: MealSlot? = null,
    val diet: DietChoice? = null,
    val maxMinutes: Int? = null,
    val maxKcal: Int? = null,
    val tags: Set<MenuTag> = emptySet(),
) {
    fun accepts(menu: Menu): Boolean =
        (slot == null || slot in menu.slots) &&
            (diet == null || menu.diet in diet.diets) &&
            (maxMinutes == null || menu.minutes <= maxMinutes) &&
            (maxKcal == null || menu.nutrition.wholeKcal <= maxKcal) &&
            menu.tags.containsAll(tags)

    fun toggled(tag: MenuTag) = copy(tags = if (tag in tags) tags - tag else tags - setOfNotNull(tag.opposite) + tag)
}

class MenuFinder(menus: List<Menu>) {
    private val index = SearchIndex(menus, Menu::name)

    fun find(filter: MenuFilter): MenuMatches {
        val matches = index.find(filter.query).filter(filter::accepts)
        val byOrigin = mapOf(
            MenuOrigin.ALL to matches,
            MenuOrigin.CATALOG to matches.filterNot(Menu::isCustom),
            MenuOrigin.CUSTOM to matches.filter(Menu::isCustom),
        )
        return MenuMatches(byOrigin.getValue(filter.origin), byOrigin.mapValues { it.value.size })
    }
}

data class MenuMatches(val menus: List<Menu>, val counts: Map<MenuOrigin, Int>)
