package foodies.domain.diary

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import java.time.LocalDate

const val NEW_ENTRY_ID = 0L

enum class MealSlot { BREAKFAST, LUNCH, SNACK, DINNER, OTHER }

data class DiaryEntry(
    val id: Long,
    val date: LocalDate,
    val slot: MealSlot,
    val foodId: FoodId,
    val name: String,
    val amount: Amount,
    val unit: MeasureUnit,
    val nutritionPer100: Nutrition,
) {
    val nutrition: Nutrition get() = nutritionPer100.forAmount(amount)

    fun copiedTo(date: LocalDate, slot: MealSlot = this.slot) = copy(id = NEW_ENTRY_ID, date = date, slot = slot)
}

fun Food.toEntry(amount: Amount, date: LocalDate, slot: MealSlot) = DiaryEntry(
    id = NEW_ENTRY_ID,
    date = date,
    slot = slot,
    foodId = id,
    name = name,
    amount = amount,
    unit = unit,
    nutritionPer100 = nutrition,
)
