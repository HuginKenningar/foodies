package foodies.data.database

import foodies.data.catalog.CatalogLoader
import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.MealSlot
import foodies.domain.diary.RecentFood
import foodies.domain.diary.toEntry
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.food.Nutrition
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DiaryStorageTest {
    @get:Rule
    val storage = TestDatabase()

    private val foods = RoomFoodRepository(storage.database.foodDao())
    private val diary = RoomDiaryRepository(storage.database.diaryDao())
    private val monday = LocalDate.of(2026, 3, 2)

    private suspend fun catalogFood(id: String): Food {
        CatalogLoader(storage.context.assets, storage.database).loadIfNeeded(version = 1)
        return foods.foods.first().single { it.id == FoodId(id) }
    }

    private suspend fun entries(date: LocalDate = monday): List<DiaryEntry> = diary.entriesOn(date).first()

    @Test
    fun `AC-18-1 changing or deleting a food keeps the old entry`() = databaseTest {
        val own = catalogFood("arroz-largo").copy(id = FoodId("mine"), source = null)
        foods.saveCustom(own)
        diary.save(own.toEntry(Amount.ofGrams(100.0), monday, MealSlot.LUNCH))
        foods.saveCustom(own.copy(nutrition = Nutrition(730.0, 0.0, 0.0, 0.0, 0.0)))
        assertEquals(365, entries().single().nutrition.wholeKcal)
        foods.deleteCustom(own.id)
        assertEquals(own.name, entries().single().name)
    }

    @Test
    fun `saves, edits and deletes an entry of its day`() = databaseTest {
        val entry = catalogFood("platano").toEntry(Amount.ofGrams(120.0), monday, MealSlot.SNACK)
        diary.save(entry)
        val saved = entries().single()
        assertEquals(entry.copy(id = saved.id), saved)
        assertEquals(emptyList(), entries(monday.plusDays(1)))
        diary.save(saved.copy(amount = Amount.ofGrams(60.0)))
        assertEquals(Amount.ofGrams(60.0), entries().single().amount)
        diary.delete(saved.id)
        assertEquals(emptyList(), entries())
    }

    @Test
    fun `AC-20-1 saving a deleted entry restores it with the same values`() = databaseTest {
        diary.save(catalogFood("platano").toEntry(Amount.ofGrams(120.0), monday, MealSlot.SNACK))
        val saved = entries().single()
        diary.delete(saved.id)
        diary.save(saved)
        assertEquals(listOf(saved), entries())
    }

    @Test
    fun `AC-15-2 lists recent foods once with their last amount`() = databaseTest {
        val banana = catalogFood("platano")
        val rice = catalogFood("arroz-largo")
        diary.save(banana.toEntry(Amount.ofGrams(120.0), monday, MealSlot.SNACK))
        diary.save(rice.toEntry(Amount.ofGrams(80.0), monday, MealSlot.LUNCH))
        diary.save(banana.toEntry(Amount.ofGrams(90.0), monday, MealSlot.DINNER))
        val recent = listOf(
            RecentFood(banana.id, Amount.ofGrams(90.0)),
            RecentFood(rice.id, Amount.ofGrams(80.0)),
        )
        assertEquals(recent, diary.recentFoods(20).first())
        assertEquals(recent.take(1), diary.recentFoods(1).first())
    }

    @Test
    fun `AC-19-1 marks a day as complete and lists the entries between two days`() = databaseTest {
        diary.markComplete(monday, isComplete = true)
        diary.markComplete(monday, isComplete = true)
        diary.markComplete(monday.plusDays(1), isComplete = true)
        assertEquals(setOf(monday, monday.plusDays(1)), diary.completeDays.first())
        diary.markComplete(monday, isComplete = false)
        assertEquals(setOf(monday.plusDays(1)), diary.completeDays.first())
        val banana = catalogFood("platano")
        listOf(0L, 1L, 2L).forEach { day ->
            diary.save(banana.toEntry(Amount.ofGrams(120.0), monday.plusDays(day), MealSlot.SNACK))
        }
        val days = diary.entriesBetween(monday..monday.plusDays(1)).first().map { it.date }
        assertEquals(listOf(monday, monday.plusDays(1)), days)
    }
}
