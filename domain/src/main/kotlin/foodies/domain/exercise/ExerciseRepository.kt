package foodies.domain.exercise

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    val exercises: Flow<List<Exercise>>

    fun entriesOn(date: LocalDate): Flow<List<ExerciseEntry>>

    fun entriesBetween(days: ClosedRange<LocalDate>): Flow<List<ExerciseEntry>>

    suspend fun saveCustom(exercise: Exercise)

    suspend fun deleteCustom(id: ExerciseId)

    suspend fun saveEntry(entry: ExerciseEntry)

    suspend fun deleteEntry(id: Long)
}
