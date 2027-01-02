package foodies.data.catalog

import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class ExerciseJson(val id: String, val name: String, val met: Double, val source: String)

internal fun parseCatalogExercises(json: String): List<Exercise> =
    Json.decodeFromString<List<ExerciseJson>>(json).map { Exercise(ExerciseId(it.id), it.name, it.met, it.source) }
