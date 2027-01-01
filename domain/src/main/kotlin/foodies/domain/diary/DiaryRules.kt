package foodies.domain.diary

import java.time.LocalDate
import java.time.LocalTime

fun canRecordOn(date: LocalDate, today: LocalDate): Boolean = !date.isAfter(today)

private val breakfastStart = LocalTime.of(4, 0)
private val lunchStart = LocalTime.of(12, 0)
private val snackStart = LocalTime.of(17, 0)
private val dinnerStart = LocalTime.of(20, 0)

fun suggestedSlot(time: LocalTime): MealSlot = when {
    time < breakfastStart -> MealSlot.OTHER
    time < lunchStart -> MealSlot.BREAKFAST
    time < snackStart -> MealSlot.LUNCH
    time < dinnerStart -> MealSlot.SNACK
    else -> MealSlot.DINNER
}
