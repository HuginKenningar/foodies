package foodies.presentation.weight

import foodies.domain.weight.Weight
import foodies.presentation.FakeWeightRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeightViewModelTest : ViewModelTest() {
    private val weights = FakeWeightRepository()
    private val viewModel = WeightViewModel(weights) { sampleToday.plusDays(1) }
    private val state get() = viewModel.state.value

    @Test
    fun `AC-21-1 replaces the weight of the day`() {
        viewModel.open(sampleToday)
        assertEquals("70", state.text)
        assertTrue(state.isSaved)
        viewModel.change("69,8")
        viewModel.save()
        assertEquals(listOf(Weight(69_800)), weights.history.value.entries.map { it.weight })
        assertNull(state.date)
        assertFalse(state.isSaved)
    }

    @Test
    fun `AC-21-2 does not save a weight out of range`() {
        viewModel.open(sampleToday.plusDays(1))
        assertFalse(state.isSaved)
        viewModel.change("19")
        assertNull(state.weight)
        viewModel.save()
        assertEquals(1, weights.history.value.entries.size)
    }

    @Test
    fun `AC-21-3 asks for confirmation after a big change`() {
        viewModel.open(sampleToday.plusDays(1))
        viewModel.change("60")
        viewModel.save()
        assertTrue(state.asksConfirmation)
        viewModel.change("61")
        assertFalse(state.asksConfirmation)
        viewModel.save()
        assertEquals(1, weights.history.value.entries.size)
        viewModel.save()
        assertEquals(Weight(61_000), weights.history.value.latest?.weight)
    }

    @Test
    fun `AC-13-2 does not save in the future`() {
        viewModel.open(sampleToday.plusDays(2))
        viewModel.change("70")
        viewModel.save()
        assertEquals(1, weights.history.value.entries.size)
    }

    @Test
    fun `AC-03-2 deletes the weight of the day`() {
        viewModel.open(sampleToday)
        viewModel.delete()
        assertTrue(weights.history.value.entries.isEmpty())
        viewModel.delete()
        viewModel.change("70")
        viewModel.save()
        assertTrue(weights.history.value.entries.isEmpty())
    }
}
