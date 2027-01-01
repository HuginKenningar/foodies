package foodies.presentation.exercise

import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseId
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightHistory
import foodies.presentation.FakeExerciseRepository
import foodies.presentation.FakeWeightRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.sampleToday
import foodies.presentation.sampleWeight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddExerciseViewModelTest : ViewModelTest() {
    private val run = Exercise(ExerciseId("run"), "Correr", met = 8.0, source = "sample")
    private val repository = FakeExerciseRepository(run)
    private val weights = FakeWeightRepository()
    private val viewModel = AddExerciseViewModel(repository, weights) { sampleToday }
    private val state get() = viewModel.state.value

    @Test
    fun `AC-24-1 estimates and saves the calories`() = observing(viewModel.state) {
        assertFalse(state.isOpen)
        viewModel.open(sampleToday)
        viewModel.select(run)
        assertEquals("245", state.editor?.kcalText)
        viewModel.changeMinutes("60")
        assertEquals("490", state.editor?.kcalText)
        assertEquals(listOf(true, true, true), state.run { listOf(isOpen, editor?.hasValidMinutes, editor?.hasValidKcal) })
        viewModel.save()
        assertEquals(listOf(60 to 490), repository.entries.value.map { it.minutes to it.kcal })
        assertFalse(state.isOpen)
    }

    @Test
    fun `AC-24-2 corrects the calories by hand and edits them later`() = observing(viewModel.state) {
        viewModel.open(sampleToday)
        viewModel.select(run)
        assertEquals(true, state.editor?.isNew)
        viewModel.changeKcal("200")
        viewModel.save()
        viewModel.edit(repository.entries.value.single())
        assertEquals(listOf("30", "200"), listOf(state.editor?.minutes, state.editor?.kcalText))
        assertEquals(false, state.editor?.isNew)
        viewModel.changeKcal("210")
        viewModel.save()
        assertEquals(listOf(210), repository.entries.value.map { it.kcal })
        weights.history.value = WeightHistory()
        viewModel.edit(repository.entries.value.single())
        assertFalse(state.needsWeight)
        viewModel.delete()
        assertTrue(repository.entries.value.isEmpty())
    }

    @Test
    fun `AC-24-3 asks for a weight before estimating`() = observing(viewModel.state) {
        weights.history.value = WeightHistory()
        viewModel.select(run)
        viewModel.open(sampleToday)
        assertTrue(state.needsWeight)
        viewModel.select(run)
        assertNull(state.editor)
        weights.save(WeightEntry(sampleToday.plusDays(1), Weight(80_000)))
        assertEquals(Weight(80_000), state.weight)
        weights.save(sampleWeight)
        assertEquals(sampleWeight.weight, state.weight)
        viewModel.select(run)
        assertFalse(state.needsWeight)
    }

    @Test
    fun `does not save wrong values or future days`() = observing(viewModel.state) {
        viewModel.open(sampleToday)
        viewModel.select(run)
        viewModel.changeKcal("-1")
        assertEquals(false, state.editor?.hasValidKcal)
        listOf("0", "1441", "x").forEach {
            viewModel.changeMinutes(it)
            assertEquals(false, state.editor?.hasValidMinutes)
            assertEquals("", state.editor?.kcalText)
            viewModel.save()
        }
        viewModel.changeMinutes("30")
        viewModel.changeKcal("x")
        assertEquals(false, state.editor?.hasValidKcal)
        viewModel.changeKcal("10001")
        assertEquals(false, state.editor?.hasValidKcal)
        viewModel.save()
        viewModel.open(sampleToday.plusDays(1))
        viewModel.select(run)
        viewModel.save()
        assertTrue(repository.entries.value.isEmpty())
    }

    @Test
    fun `AC-25-2 offers to create what was not found`() = observing(viewModel.state) {
        viewModel.open(sampleToday)
        assertFalse(state.canCreateExercise)
        viewModel.search("remo")
        assertTrue(state.canCreateExercise)
        repository.saveCustom(Exercise(ExerciseId("own"), "Remo", met = 6.0))
        assertEquals(listOf("Remo"), state.matches.map { it.name })
        assertFalse(state.canCreateExercise)
    }

    @Test
    fun `ignores actions without an exercise`() = observing(viewModel.state) {
        viewModel.changeKcal("1")
        viewModel.save()
        viewModel.delete()
        assertNull(state.editor)
    }
}
