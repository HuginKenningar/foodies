package foodies.data.catalog

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import foodies.domain.food.FoodId
import foodies.domain.food.FoodProblem
import foodies.domain.food.MINIMUM_CATALOG_FOODS
import foodies.domain.food.catalogProblems
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CatalogTest {
    private val foods = ApplicationProvider.getApplicationContext<Context>().assets.readCatalogFoods()

    @Test
    fun `AC-27-1 AC-27-2 the catalog has enough foods without problems`() {
        assertTrue(foods.size >= MINIMUM_CATALOG_FOODS, "${foods.size} foods")
        assertEquals(emptyList(), catalogProblems(foods))
    }

    @Test
    fun `AC-27-3 has protein powders measured by the scoop`() {
        val powders = foods.map { it.food }.filter { it.name.startsWith("Proteína de") }
        assertEquals(setOf("proteina-suero", "proteina-soja"), powders.map { it.id.value }.toSet())
        assertTrue(powders.all { it.nutrition.protein.wholeGrams > 50 && it.piece?.weight?.grams == 30.0 })
    }

    @Test
    fun `finds every problem in a broken file`() {
        val broken = """
            [
              {"id": "a", "name": "A", "category": "meat", "unit": "g", "place": "fridge", "origin": "meat",
               "kcal": 900, "protein": 60, "carbs": 60, "fat": 0, "fiber": 0},
              {"id": "a", "name": "B", "category": "drink", "unit": "ml", "place": "pantry", "origin": "plant",
               "kcal": 0, "protein": 0, "carbs": 0, "fat": 0, "fiber": 0, "priceCents": 1, "source": "x",
               "fodmapLimits": {"lactose": 0}}
            ]
        """.trimIndent()
        val problems = catalogProblems(parseCatalogFoods(broken))
        assertEquals(FoodProblem.entries.toSet(), problems.filter { it.first == FoodId("a") }.map { it.second }.toSet())
    }
}
