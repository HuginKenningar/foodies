package foodies.presentation.home

import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySection
import foodies.domain.supply.SupplySuggestion
import foodies.presentation.FakeSupplyRepository
import foodies.presentation.ViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SuppliesViewModelTest : ViewModelTest() {
    private val shampoo = SupplySuggestion("Champú", SupplySection.TOILETRY)
    private val bleach = SupplySuggestion("Lejía", SupplySection.CLEANING)
    private val repository = FakeSupplyRepository(shampoo, bleach)
    private val viewModel = SuppliesViewModel(repository)
    private val state get() = viewModel.state.value

    @Test
    fun `AC-56-2 chooses several suggestions in a row`() = observing(viewModel.state) {
        assertTrue(state.suggestions.isEmpty())
        viewModel.search("")
        assertEquals(listOf(shampoo, bleach), state.suggestions)
        viewModel.choose(shampoo)
        assertEquals(listOf(bleach), state.suggestions)
        assertEquals(listOf(Supply(1, "Champú", SupplySection.TOILETRY)), state.supplies)
        viewModel.close()
        assertNull(state.query)
    }

    @Test
    fun `AC-56-1 AC-56-3 creates a product and changes its stock`() = observing(viewModel.state) {
        viewModel.create()
        assertEquals("", state.editor?.name)
        assertFalse(state.canSave)
        viewModel.save()
        assertTrue(state.supplies.isEmpty())
        viewModel.close()
        assertFalse(state.canSave)
        viewModel.search(" Cera ")
        viewModel.create()
        assertNull(state.query)
        assertEquals(true, state.editor?.isNew)
        viewModel.change { copy(name = " $name ", section = SupplySection.TOILETRY) }
        viewModel.save()
        val wax = Supply(1, "Cera", SupplySection.TOILETRY)
        assertEquals(listOf(wax), state.supplies)
        viewModel.choose(bleach)
        viewModel.setStock(state.supplies.last(), Stock.LOW)
        assertEquals(listOf("Lejía", "Cera"), state.supplies.map { it.name })
    }

    @Test
    fun `AC-56-1 edits and deletes a product`() = observing(viewModel.state) {
        viewModel.choose(shampoo)
        viewModel.change { copy(name = "x") }
        viewModel.save()
        viewModel.delete()
        assertEquals(listOf("Champú"), state.supplies.map { it.name })
        viewModel.edit(state.supplies.single())
        assertEquals(false, state.editor?.isNew)
        viewModel.change { copy(name = "Champú suave") }
        viewModel.save()
        assertEquals(listOf("Champú suave"), state.supplies.map { it.name })
        viewModel.edit(state.supplies.single())
        viewModel.delete()
        assertTrue(state.supplies.isEmpty())
        assertNull(state.editor)
    }
}
