package foodies.domain.diary

import foodies.domain.food.Amount
import foodies.domain.food.FoodId
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

data class RecentFood(val foodId: FoodId, val amount: Amount)

interface DiaryRepository {
    fun entriesOn(date: LocalDate): Flow<List<DiaryEntry>>

    fun entriesBetween(days: ClosedRange<LocalDate>): Flow<List<DiaryEntry>>

    val completeDays: Flow<Set<LocalDate>>

    fun recentFoods(limit: Int): Flow<List<RecentFood>>

    suspend fun save(entry: DiaryEntry)

    suspend fun saveAll(entries: List<DiaryEntry>)

    suspend fun delete(id: Long)

    suspend fun markComplete(date: LocalDate, isComplete: Boolean)
}
