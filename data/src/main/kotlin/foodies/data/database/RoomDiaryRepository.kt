package foodies.data.database

import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.RecentFood
import foodies.domain.food.Amount
import foodies.domain.food.FoodId
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomDiaryRepository(private val dao: DiaryDao) : DiaryRepository {
    override fun entriesOn(date: LocalDate): Flow<List<DiaryEntry>> =
        dao.observeDay(date.toEpochDay()).map { rows -> rows.map(DiaryEntryEntity::toEntry) }

    override fun recentFoods(limit: Int): Flow<List<RecentFood>> =
        dao.observeRecent(limit).map { rows -> rows.map { RecentFood(FoodId(it.foodId), Amount(it.amountMg)) } }

    override suspend fun save(entry: DiaryEntry) = saveAll(listOf(entry))

    override suspend fun saveAll(entries: List<DiaryEntry>) = dao.upsert(entries.map(DiaryEntry::toEntity))

    override suspend fun delete(id: Long) = dao.delete(id)
}
