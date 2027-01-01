package foodies.presentation.exercise

import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.NEW_EXERCISE_ENTRY_ID
import foodies.domain.exercise.exerciseKcal

private val minutesRange = 1..1_440
private val kcalRange = 0..10_000

data class ExerciseEditor(val entry: ExerciseEntry, val minutes: String, val kcal: String?) {
    val isNew: Boolean get() = entry.id == NEW_EXERCISE_ENTRY_ID

    val kcalText: String get() = kcal ?: estimatedKcal()

    val hasValidMinutes: Boolean get() = validMinutes != null

    val hasValidKcal: Boolean get() = validKcal != null

    private val validMinutes get() = minutes.trim().toIntOrNull()?.takeIf { it in minutesRange }

    private val validKcal get() = kcalText.trim().toIntOrNull()?.takeIf { it in kcalRange }

    private fun estimatedKcal(): String {
        val minutes = validMinutes ?: return ""
        return exerciseKcal(entry.met, entry.weight, minutes).toString()
    }

    fun toEntry(): ExerciseEntry? =
        entry.copy(minutes = validMinutes ?: return null, kcal = validKcal ?: return null)
}

internal fun ExerciseEntry.toEditor() = ExerciseEditor(this, minutes.toString(), kcal.toString())
