package foodies.presentation.exercise

import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseId
import foodies.domain.exercise.Intensity
import foodies.presentation.FakeExerciseRepository
import foodies.presentation.ViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExercisesViewModelTest : ViewModelTest() {
    private val run = Exercise(ExerciseId("run"), "Correr", met = 7.5, source = "sample")
    private val own = Exercise(ExerciseId("own"), "Remo", met = 6.0)
    private val repository = FakeExerciseRepository(run, own)
    private val viewModel = ExercisesViewModel(repository) { "new" }
    private val state get() = viewModel.state.value

    @Test
    fun `AC-25-1 creates an exercise with an intensity`() = observing(viewModel.state) {
        assertEquals(listOf(own, run), state.exercises)
        viewModel.create("Andar con pesas")
        viewModel.chooseIntensity(Intensity.MODERATE)
        viewModel.save()
        assertEquals(Exercise(ExerciseId("new"), "Andar con pesas", met = 4.5), repository.exercises.value.last())
        assertNull(state.editing)
    }

    @Test
    fun `AC-25-1 points at the wrong fields`() = observing(viewModel.state) {
        viewModel.create()
        assertEquals(listOf(false, false), state.editing?.run { listOf(hasWrongName, hasWrongMet) })
        viewModel.save()
        assertEquals(listOf(true, true), state.editing?.run { listOf(hasWrongName, hasWrongMet) })
        viewModel.changeName("Remo")
        viewModel.changeMet("20")
        assertEquals(listOf(false, false), state.editing?.run { listOf(hasWrongName, hasWrongMet) })
        viewModel.delete()
        assertEquals(2, repository.exercises.value.size)
    }

    @Test
    fun `edits and deletes an own exercise`() = observing(viewModel.state) {
        viewModel.edit(own)
        viewModel.changeMet("5")
        viewModel.save()
        assertEquals(listOf(run, own.copy(met = 5.0)), repository.exercises.value)
        viewModel.edit(own)
        viewModel.delete()
        assertEquals(listOf(run), repository.exercises.value)
    }

    @Test
    fun `ignores actions without an editor`() = observing(viewModel.state) {
        viewModel.changeName("x")
        viewModel.save()
        viewModel.delete()
        assertTrue(state.editing == null)
        assertEquals(2, repository.exercises.value.size)
    }
}
