package foodies.data.database

import foodies.data.catalog.CatalogLoader
import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseId
import foodies.domain.exercise.MINIMUM_CATALOG_EXERCISES
import foodies.domain.exercise.exerciseProblems
import foodies.domain.weight.Weight
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExerciseStorageTest {
    @get:Rule
    val storage = TestDatabase()

    private val monday = LocalDate.of(2026, 3, 2)
    private val repository by lazy { RoomExerciseRepository(storage.database.exerciseDao()) }
    private val own = Exercise(ExerciseId("own"), "Remo en casa", met = 6.0)

    @Test
    fun `loads at least 40 exercises without problems`() = databaseTest {
        CatalogLoader(storage.context.assets, storage.database).loadIfNeeded(version = 1)
        val exercises = repository.exercises.first()
        assertTrue(exercises.size >= MINIMUM_CATALOG_EXERCISES)
        assertEquals(emptyList(), exerciseProblems(exercises))
        repository.deleteCustom(exercises.first().id)
        assertEquals(exercises, repository.exercises.first())
    }

    @Test
    fun `AC-25-2 saves and deletes an own exercise`() = databaseTest {
        repository.saveCustom(own)
        assertEquals(listOf(own), repository.exercises.first())
        repository.deleteCustom(own.id)
        assertEquals(emptyList(), repository.exercises.first())
    }

    @Test
    fun `saves and deletes the exercise of a day`() = databaseTest {
        val entry = ExerciseEntry(0, monday, own.id, own.name, own.met, Weight(70_000), minutes = 30, kcal = 175)
        repository.saveEntry(entry)
        val saved = repository.entriesOn(monday).first().single()
        assertEquals(entry, saved.copy(id = 0))
        assertEquals(emptyList(), repository.entriesOn(monday.plusDays(1)).first())
        assertEquals(listOf(saved), repository.entriesBetween(monday..monday).first())
        assertEquals(emptyList(), repository.entriesBetween(monday.minusDays(2)..monday.minusDays(1)).first())
        repository.deleteEntry(saved.id)
        assertEquals(emptyList(), repository.entriesOn(monday).first())
    }
}
