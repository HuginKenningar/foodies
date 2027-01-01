package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.SearchIndex

enum class MenuOrigin { ALL, CATALOG, CUSTOM }

data class MenuFilter(
    val origin: MenuOrigin = MenuOrigin.ALL,
    val query: String = "",
    val slot: MealSlot? = null,
    val diet: Diet? = null,
    val maxMinutes: Int? = null,
    val maxKcal: Int? = null,
) {
    fun accepts(menu: Menu): Boolean =
        (slot == null || slot in menu.slots) &&
            (diet == null || menu.suits(diet)) &&
            (maxMinutes == null || menu.minutes <= maxMinutes) &&
            (maxKcal == null || menu.nutrition.wholeKcal <= maxKcal)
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

private fun Menu.suits(wanted: Diet) = diet == wanted || (wanted == Diet.VEGETARIAN && diet == Diet.VEGAN)
