package foodies.domain.exercise

import foodies.domain.weight.Weight
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExerciseTest {
    @Test
    fun `AC-24-1 discounts what would have been spent at rest`() {
        val exercise = Exercise(ExerciseId("run"), "Correr", met = 8.0)
        val entry = exercise.toEntry(LocalDate.of(2026, 3, 2), Weight(70_000), minutes = 30)
        assertEquals(245, entry.kcal)
        assertEquals(exercise, Exercise(entry.exerciseId, entry.name, entry.met))
        assertEquals(listOf(30, 70_000), listOf(entry.minutes, entry.weight.grams))
        assertEquals(NEW_EXERCISE_ENTRY_ID, entry.id)
        assertEquals(LocalDate.of(2026, 3, 2), entry.date)
    }

    @Test
    fun `AC-26-1 returns the chosen part`() {
        assertEquals(listOf(300, 150, 0), ExerciseReturn.entries.map { it.of(300) })
    }

    @Test
    fun `an exercise without source is custom`() {
        val exercise = Exercise(ExerciseId("run"), "Correr", met = 8.0)
        assertTrue(exercise.isCustom)
        assertFalse(exercise.copy(source = "NCI").isCustom)
    }

    @Test
    fun `AC-25-1 accepts intensities from 1,1 to 20 MET`() {
        assertEquals(listOf(1.1, 20.0, 7.5), listOf("1,1", "20", "7.5").map(::parseMet))
        listOf("1", "20,1", "", "x").forEach { assertNull(parseMet(it)) }
        assertEquals(listOf(2.5, 4.5, 7.5), Intensity.entries.map { it.met })
    }

    @Test
    fun `AC-25-1 an own exercise needs a name and an intensity`() {
        val draft = ExerciseDraft(" Remo ", "4,5")
        val exercise = Exercise(ExerciseId("own"), "Remo", met = 4.5)
        assertTrue(draft.hasValidMet)
        assertEquals(Intensity.MODERATE, draft.intensity)
        assertEquals(exercise, draft.toExercise(ExerciseId("own")))
        assertEquals(ExerciseDraft("Remo", "4,5"), exercise.toDraft())
        assertEquals("8", metText(8.0))
        assertNull(draft.copy(name = " ").toExercise(ExerciseId("own")))
        assertNull(draft.copy(met = "1").toExercise(ExerciseId("own")))
        assertFalse(draft.copy(met = "1").hasValidMet)
        assertNull(draft.copy(met = "1").intensity)
    }

    @Test
    fun `finds repeated and invalid exercises in the catalog`() {
        val run = Exercise(ExerciseId("run"), "Correr", met = 8.0, source = "NCI")
        val others = listOf(
            run.copy(id = ExerciseId("again"), name = "correr"),
            run.copy(id = ExerciseId("own"), name = "Propio", source = null),
            run.copy(id = ExerciseId("extreme"), name = "Extremo", met = 21.0),
        )
        assertEquals(listOf("correr", "own", "extreme"), exerciseProblems(others + run))
        assertEquals(emptyList(), exerciseProblems(listOf(run)))
    }
}
