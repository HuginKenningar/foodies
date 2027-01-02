package foodies.presentation.profile

import foodies.domain.food.Price
import foodies.presentation.FakeFoodRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FoodsViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz")
    private val own = food("own", "Arroz de casa", source = null)
    private val repository = FakeFoodRepository(own, rice)
    private val viewModel = FoodsViewModel(repository)
    private val state get() = viewModel.state.value

    @Test
    fun `filters by text and by own foods`() = observing(viewModel.state) {
        assertEquals(listOf(rice, own), state.foods)
        viewModel.search("casa")
        assertEquals(listOf(own), state.foods)
        viewModel.search("")
        viewModel.showOnlyOwn(true)
        assertEquals(listOf(own), state.foods)
    }

    @Test
    fun `AC-29-1 changes and resets a price`() = observing(viewModel.state) {
        viewModel.startPricing(rice)
        assertEquals("2,5", state.pricing?.text)
        viewModel.changePrice("3,10")
        viewModel.savePrice()
        assertEquals(mapOf(rice.id to Price(310)), repository.changedPrices)
        assertNull(state.pricing)
        viewModel.startPricing(rice)
        viewModel.resetPrice()
        assertTrue(repository.changedPrices.isEmpty())
        assertNull(state.pricing)
    }

    @Test
    fun `keeps the price open when it is wrong`() = observing(viewModel.state) {
        viewModel.startPricing(rice.copy(price = null))
        assertEquals("", state.pricing?.text)
        viewModel.savePrice()
        assertNull(state.pricing?.price)
        assertTrue(repository.changedPrices.isEmpty())
        viewModel.stopPricing()
        assertNull(state.pricing)
    }

    @Test
    fun `ignores price actions without a food`() = observing(viewModel.state) {
        viewModel.changePrice("1")
        viewModel.savePrice()
        viewModel.resetPrice()
        assertNull(state.pricing)
    }
}
