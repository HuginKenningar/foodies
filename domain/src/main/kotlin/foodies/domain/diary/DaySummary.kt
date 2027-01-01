package foodies.domain.diary

import foodies.domain.exercise.ExerciseEntry
import foodies.domain.food.Mass
import foodies.domain.food.Nutrition
import foodies.domain.food.total
import foodies.domain.goal.Goal
import foodies.domain.goal.on
import foodies.domain.profile.Profile
import java.time.LocalDate

enum class Macro { PROTEIN, CARBS, FAT }

data class MacroProgress(val macro: Macro, val consumed: Mass, val targetGrams: Int?) {
    val progress: Float get() = fractionOf(consumed.wholeGrams, targetGrams ?: return 0f)
}

data class DaySummary(val consumed: Nutrition, val goal: Goal? = null, val returnedKcal: Int = 0) {
    val remainingKcal: Int? get() = goal?.let { it.kcal + returnedKcal - consumed.wholeKcal }

    val progress: Float get() = fractionOf(consumed.wholeKcal, returnedKcal + (goal ?: return 0f).kcal)

    val macros: List<MacroProgress>
        get() {
            val targets = goal?.macros
            return listOf(
                MacroProgress(Macro.PROTEIN, consumed.protein, targets?.proteinGrams),
                MacroProgress(Macro.CARBS, consumed.carbs, targets?.carbsGrams),
                MacroProgress(Macro.FAT, consumed.fat, targets?.fatGrams),
            )
        }
}

fun summaryOn(
    date: LocalDate,
    entries: List<DiaryEntry>,
    exercises: List<ExerciseEntry>,
    profile: Profile?,
    goals: List<Goal>,
) = DaySummary(
    consumed = entries.map(DiaryEntry::nutrition).total(),
    goal = goals.on(date).takeIf { profile?.body?.canHaveGoal(date) == true },
    returnedKcal = if (profile == null) 0 else profile.exerciseReturn.of(exercises.sumOf { it.kcal }),
)

private fun fractionOf(part: Int, whole: Int): Float = if (whole <= 0) 1f else part.toFloat() / whole

data class Meal(val slot: MealSlot, val entries: List<DiaryEntry>) {
    val nutrition: Nutrition get() = entries.map(DiaryEntry::nutrition).total()
}

fun List<DiaryEntry>.toMeals(): List<Meal> = MealSlot.entries.map { slot -> Meal(slot, filter { it.slot == slot }) }
