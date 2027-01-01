package foodies.domain.progress

import foodies.domain.diary.DiaryEntry
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.food.Nutrition
import foodies.domain.food.total
import java.time.LocalDate

data class DayRecord(
    val date: LocalDate,
    val consumed: Nutrition,
    val exerciseKcal: Int = 0,
    val isComplete: Boolean = false,
)

data class Average(val consumed: Nutrition, val days: Int)

fun dayRecords(
    entries: List<DiaryEntry>,
    exercises: List<ExerciseEntry>,
    completeDays: Set<LocalDate>,
): List<DayRecord> {
    val exerciseKcal = exercises.groupBy { it.date }.mapValues { (_, done) -> done.sumOf { it.kcal } }
    return entries.groupBy { it.date }.map { (date, eaten) ->
        DayRecord(date, eaten.map(DiaryEntry::nutrition).total(), exerciseKcal[date] ?: 0, date in completeDays)
    }
}

fun averageOf(records: List<DayRecord>, today: LocalDate, days: Int): Average? {
    val recent = records.filter { it.date in lastDays(days, today) }
    if (recent.isEmpty()) return null
    return Average(recent.map { it.consumed }.total().averagedOver(recent.size), recent.size)
}

internal fun lastDays(days: Int, today: LocalDate) = today.minusDays(days - 1L)..today
