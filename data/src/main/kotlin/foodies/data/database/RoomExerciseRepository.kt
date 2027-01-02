package foodies.data.database

import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseId
import foodies.domain.exercise.ExerciseRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomExerciseRepository(private val dao: ExerciseDao) : ExerciseRepository {
    override val exercises: Flow<List<Exercise>> =
        dao.observeAll().map { rows -> rows.map(ExerciseEntity::toExercise) }

    override fun entriesOn(date: LocalDate): Flow<List<ExerciseEntry>> =
        dao.observeDay(date.toEpochDay()).map { rows -> rows.map(ExerciseEntryEntity::toEntry) }

    override fun entriesBetween(days: ClosedRange<LocalDate>): Flow<List<ExerciseEntry>> =
        dao.observeBetween(days.start.toEpochDay(), days.endInclusive.toEpochDay())
            .map { rows -> rows.map(ExerciseEntryEntity::toEntry) }

    override suspend fun saveCustom(exercise: Exercise) = dao.upsert(listOf(exercise.copy(source = null).toEntity()))

    override suspend fun deleteCustom(id: ExerciseId) = dao.deleteCustom(id.value)

    override suspend fun saveEntry(entry: ExerciseEntry) = dao.upsertEntry(entry.toEntity())

    override suspend fun deleteEntry(id: Long) = dao.deleteEntry(id)
}
