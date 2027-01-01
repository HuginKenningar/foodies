package foodies.domain.diary

import foodies.domain.food.Nutrition
import foodies.domain.food.total

data class DaySummary(val consumed: Nutrition, val targetKcal: Int? = null, val returnedKcal: Int = 0) {
    val remainingKcal: Int? get() = targetKcal?.let { it + returnedKcal - consumed.wholeKcal }

    val progress: Float
        get() {
            val available = (targetKcal ?: return 0f) + returnedKcal
            return if (available <= 0) 1f else consumed.wholeKcal.toFloat() / available
        }
}

data class Meal(val slot: MealSlot, val entries: List<DiaryEntry>) {
    val nutrition: Nutrition get() = entries.map(DiaryEntry::nutrition).total()
}

fun List<DiaryEntry>.toMeals(): List<Meal> = MealSlot.entries.map { slot -> Meal(slot, filter { it.slot == slot }) }
