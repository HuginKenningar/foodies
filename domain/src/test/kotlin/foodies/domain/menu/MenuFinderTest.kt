package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.Food
import foodies.domain.food.FoodOrigin
import foodies.domain.food.Nutrition
import foodies.domain.food.sampleFood
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuFinderTest {
    private val animal = ingredient(sampleFood("egg", origin = FoodOrigin.ANIMAL), 100.0)
    private val meat = ingredient(sampleFood("beef", origin = FoodOrigin.MEAT), 100.0)
    private val menus = listOf(
        sampleMenu("beans", minutes = 30),
        sampleMenu("eggs", slots = setOf(MealSlot.DINNER, MealSlot.LUNCH), minutes = 10, ingredients = listOf(animal)),
        sampleMenu("steak", ingredients = listOf(meat), isCustom = true),
    )

    private fun find(filter: MenuFilter) = MenuFinder(menus).find(filter).menus.map { it.name }

    @Test
    fun `AC-33-1 counts all, catalog and custom menus`() {
        val catalog = List(250) { sampleMenu("catalog $it") }
        val custom = List(3) { sampleMenu("custom $it", isCustom = true) }
        val finder = MenuFinder(catalog + custom)
        val counts = mapOf(MenuOrigin.ALL to 253, MenuOrigin.CATALOG to 250, MenuOrigin.CUSTOM to 3)
        counts.forEach { (origin, count) ->
            val matches = finder.find(MenuFilter(origin))
            assertEquals(count, matches.menus.size)
            assertEquals(counts, matches.counts)
        }
    }

    @Test
    fun `AC-33-2 combines every filter`() {
        assertEquals(listOf("beans", "eggs", "steak"), find(MenuFilter()))
        assertEquals(listOf("eggs"), find(MenuFilter(query = "EGG")))
        assertEquals(listOf("eggs"), find(MenuFilter(slot = MealSlot.DINNER)))
        assertEquals(listOf("eggs", "steak"), find(MenuFilter(maxMinutes = 20)))
        assertEquals(listOf("eggs", "steak"), find(MenuFilter(maxKcal = 200)))
        assertEquals(emptyList(), find(MenuFilter(maxKcal = 199)))
        assertEquals(listOf("eggs"), find(MenuFilter(MenuOrigin.CATALOG, maxKcal = 300, maxMinutes = 10)))
    }

    @Test
    fun `AC-33-5 meatless and vegetarian include the stricter diets`() {
        val tuna = ingredient(sampleFood("tuna", origin = FoodOrigin.FISH), 100.0)
        val finder = MenuFinder(menus + sampleMenu("tuna", ingredients = listOf(tuna)))
        val found = DietChoice.entries.associateWith { diet -> finder.find(MenuFilter(diet = diet)).menus.map { it.name } }
        val expected = mapOf(
            DietChoice.MEAT to listOf("steak"),
            DietChoice.MEATLESS to listOf("beans", "eggs", "tuna"),
            DietChoice.FISH to listOf("tuna"),
            DietChoice.VEGETARIAN to listOf("beans", "eggs"),
            DietChoice.VEGAN to listOf("beans"),
        )
        assertEquals(expected, found)
    }

    @Test
    fun `AC-33-4 finds the menus with every chosen tag`() {
        val filling = Nutrition(100.0, 10.0, 5.0, 2.0, 5.0)
        fun menuOf(name: String, food: Food) = sampleMenu(name, ingredients = listOf(ingredient(food, 100.0)))
        val both = menuOf("both", sampleFood("a", nutrition = filling, fodmapLimits = emptyMap()))
        val lowFodmap = menuOf("gentle", sampleFood("b", fodmapLimits = emptyMap()))
        val deficit = menuOf("light", sampleFood("c", nutrition = filling))
        val finder = MenuFinder(listOf(both, lowFodmap, deficit))
        fun find(filter: MenuFilter) = finder.find(filter).menus.map { it.name }
        val gentle = MenuFilter().toggled(MenuTag.LOW_FODMAP)
        assertEquals(listOf("both", "gentle"), find(gentle))
        assertEquals(listOf("both"), find(gentle.toggled(MenuTag.DEFICIT)))
        assertEquals(listOf("both", "light"), find(gentle.toggled(MenuTag.DEFICIT).toggled(MenuTag.LOW_FODMAP)))
        assertEquals(emptyList(), find(gentle.copy(diet = DietChoice.MEAT)))
    }

    @Test
    fun `AC-33-7 deficit and surplus replace each other`() {
        val deficit = MenuFilter(tags = setOf(MenuTag.LOW_FODMAP)).toggled(MenuTag.DEFICIT)
        val surplus = deficit.toggled(MenuTag.SURPLUS)
        assertEquals(setOf(MenuTag.LOW_FODMAP, MenuTag.SURPLUS), surplus.tags)
        assertEquals(deficit, surplus.toggled(MenuTag.DEFICIT))
        assertEquals(setOf(MenuTag.LOW_FODMAP), surplus.toggled(MenuTag.SURPLUS).tags)
    }
}
