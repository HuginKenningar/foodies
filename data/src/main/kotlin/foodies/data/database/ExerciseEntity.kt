package foodies.data.database

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseId
import foodies.domain.weight.Weight
import java.time.LocalDate

@Entity(tableName = "exercise")
data class ExerciseEntity(@PrimaryKey val id: String, val name: String, val met: Double, val source: String?)

@Entity(tableName = "exercise_entry", indices = [Index("epochDay")])
data class ExerciseEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val epochDay: Long,
    val exerciseId: String,
    val name: String,
    val met: Double,
    val weightGrams: Int,
    val minutes: Int,
    val kcal: Int,
)

internal fun Exercise.toEntity() = ExerciseEntity(id.value, name, met, source)

internal fun ExerciseEntity.toExercise() = Exercise(ExerciseId(id), name, met, source)

internal fun ExerciseEntry.toEntity() = ExerciseEntryEntity(
    id = id,
    epochDay = date.toEpochDay(),
    exerciseId = exerciseId.value,
    name = name,
    met = met,
    weightGrams = weight.grams,
    minutes = minutes,
    kcal = kcal,
)

internal fun ExerciseEntryEntity.toEntry() = ExerciseEntry(
    id = id,
    date = LocalDate.ofEpochDay(epochDay),
    exerciseId = ExerciseId(exerciseId),
    name = name,
    met = met,
    weight = Weight(weightGrams),
    minutes = minutes,
    kcal = kcal,
)
