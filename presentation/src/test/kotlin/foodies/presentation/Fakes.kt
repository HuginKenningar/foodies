package foodies.presentation

import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.NEW_ENTRY_ID
import foodies.domain.diary.RecentFood
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.FoodRepository
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Piece
import foodies.domain.food.Price
import foodies.domain.food.StoragePlace
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeFoodRepository(vararg initial: Food) : FoodRepository {
    private val base = MutableStateFlow(initial.toList())
    private val prices = MutableStateFlow(emptyMap<FoodId, Price>())

    override val foods: Flow<List<Food>> = base.map { it }

    val changedPrices get() = prices.value
    val stored get() = base.value

    override suspend fun saveCustom(food: Food) = base.update { foods -> foods.filter { it.id != food.id } + food }

    override suspend fun deleteCustom(id: FoodId) = base.update { foods -> foods.filter { it.id != id } }

    override suspend fun changePrice(id: FoodId, price: Price) = prices.update { it + (id to price) }

    override suspend fun resetPrice(id: FoodId) = prices.update { it - id }
}

class FakeDiaryRepository : DiaryRepository {
    private val entries = MutableStateFlow(emptyList<DiaryEntry>())
    private var lastId = NEW_ENTRY_ID

    val stored get() = entries.value

    override fun entriesOn(date: LocalDate) = entries.map { all -> all.filter { it.date == date } }

    override fun recentFoods(limit: Int) = entries.map { all ->
        all.reversed().distinctBy { it.foodId }.take(limit).map { RecentFood(it.foodId, it.amount) }
    }

    override suspend fun save(entry: DiaryEntry) = entries.update { all ->
        val saved = if (entry.id == NEW_ENTRY_ID) entry.copy(id = ++lastId) else entry
        (all.filter { it.id != saved.id } + saved).sortedBy { it.id }
    }

    override suspend fun saveAll(entries: List<DiaryEntry>) = entries.forEach { save(it) }

    override suspend fun delete(id: Long) = entries.update { all -> all.filter { it.id != id } }
}

fun food(id: String, name: String, kcal: Double = 200.0, piece: Piece? = null, source: String? = "sample") = Food(
    FoodId(id), name, FoodCategory.GRAIN, MeasureUnit.GRAM, StoragePlace.PANTRY, FoodOrigin.PLANT,
    Nutrition(kcal, 5.0, 40.0, 2.0, 1.0), Price(250), piece, source,
)
