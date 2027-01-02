package foodies.data.database

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.FoodId
import foodies.domain.food.MeasureUnit
import java.time.LocalDate

@Entity(tableName = "diary_entry", indices = [Index("epochDay"), Index("foodId")])
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val epochDay: Long,
    val slot: String,
    val foodId: String,
    val name: String,
    val amountMg: Long,
    val unit: String,
    @Embedded val nutritionPer100: NutritionColumns,
)

@Entity(tableName = "diary_day")
data class CompleteDayEntity(@PrimaryKey val epochDay: Long)

data class RecentFoodRow(val foodId: String, val amountMg: Long)

internal fun DiaryEntry.toEntity() = DiaryEntryEntity(
    id = id,
    epochDay = date.toEpochDay(),
    slot = slot.name,
    foodId = foodId.value,
    name = name,
    amountMg = amount.milligrams,
    unit = unit.name,
    nutritionPer100 = nutritionPer100.toColumns(),
)

internal fun DiaryEntryEntity.toEntry() = DiaryEntry(
    id = id,
    date = LocalDate.ofEpochDay(epochDay),
    slot = MealSlot.valueOf(slot),
    foodId = FoodId(foodId),
    name = name,
    amount = Amount(amountMg),
    unit = MeasureUnit.valueOf(unit),
    nutritionPer100 = nutritionPer100.toNutrition(),
)
