package foodies.data.database

import foodies.data.catalog.CatalogLoader
import foodies.domain.food.Amount
import foodies.domain.food.Fodmap
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Piece
import foodies.domain.food.Price
import foodies.domain.food.StoragePlace
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FoodStorageTest {
    @get:Rule
    val storage = TestDatabase()

    private val dao = storage.database.foodDao()
    private val repository = RoomFoodRepository(dao)
    private val loader = CatalogLoader(storage.context.assets, storage.database)
    private val chicken = FoodId("pollo-pechuga")
    private val custom = Food(
        FoodId("mine"), "Pan casero", FoodCategory.BREAD, MeasureUnit.GRAM, StoragePlace.PANTRY, FoodOrigin.PLANT,
        Nutrition(250.0, 9.0, 48.0, 2.0, 3.0), Price(200), Piece(Amount.ofGrams(50.0), "rebanada"), source = null,
    )

    private suspend fun food(id: FoodId) = repository.foods.first().singleOrNull { it.id == id }

    @Test
    fun `AC-46-1 loading the catalog again keeps own foods and prices`() = databaseTest {
        loader.loadIfNeeded(version = 1)
        val size = repository.foods.first().size
        repository.saveCustom(custom)
        repository.changePrice(chicken, Price(999))
        loader.loadIfNeeded(version = 2)
        assertEquals(size + 1, repository.foods.first().size)
        assertEquals(custom, food(custom.id))
        assertEquals(Price(999), food(chicken)?.price)
    }

    @Test
    fun `loads the same version only once`() = databaseTest {
        loader.loadIfNeeded(version = 1)
        dao.upsert(listOf(custom.copy(id = chicken, source = "changed").toEntity()))
        loader.loadIfNeeded(version = 1)
        assertEquals("Pan casero", food(chicken)?.name)
        loader.loadIfNeeded(version = 2)
        assertEquals("Pechuga de pollo", food(chicken)?.name)
    }

    @Test
    fun `AC-29-1 resetting a price returns to the reference`() = databaseTest {
        loader.loadIfNeeded(version = 1)
        val reference = food(chicken)?.price
        repository.changePrice(chicken, Price(999))
        repository.resetPrice(chicken)
        assertEquals(reference, food(chicken)?.price)
    }

    @Test
    fun `AC-54-1 AC-54-2 stores the FODMAP limits of a food`() = databaseTest {
        val limits = mapOf(Fodmap.FRUCTOSE to Amount.ofGrams(45.0), Fodmap.OLIGOSACCHARIDES to Amount.ofGrams(40.0))
        listOf(null, emptyMap(), limits).forEach {
            repository.saveCustom(custom.copy(fodmapLimits = it))
            assertEquals(it, food(custom.id)?.fodmapLimits)
        }
    }

    @Test
    fun `AC-28-3 stores a food without price or piece`() = databaseTest {
        val bare = custom.copy(price = null, piece = null)
        repository.saveCustom(bare)
        assertEquals(bare, food(custom.id))
    }

    @Test
    fun `deletes only own foods`() = databaseTest {
        loader.loadIfNeeded(version = 1)
        repository.saveCustom(custom)
        repository.deleteCustom(custom.id)
        repository.deleteCustom(chicken)
        assertNull(food(custom.id))
        assertEquals("Pechuga de pollo", food(chicken)?.name)
    }

    @Test
    fun `opens the database on disk`() = databaseTest {
        val database = FoodiesDatabase.open(storage.context, "test.db")
        assertTrue(RoomFoodRepository(database.foodDao()).foods.first().isEmpty())
        database.close()
    }
}
