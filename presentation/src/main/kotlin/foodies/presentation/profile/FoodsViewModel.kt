package foodies.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.food.Price
import foodies.domain.food.SearchIndex
import foodies.domain.food.parsePrice
import foodies.domain.food.toText
import foodies.presentation.common.toState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FoodsState(
    val query: String = "",
    val onlyOwn: Boolean = false,
    val foods: List<Food> = emptyList(),
    val pricing: Pricing? = null,
) {
    data class Pricing(val food: Food, val text: String) {
        val price: Price? get() = parsePrice(text)
    }
}

class FoodsViewModel(private val repository: FoodRepository) : ViewModel() {
    private val input = MutableStateFlow(FoodsState())
    private val index = repository.foods.map { foods -> SearchIndex(foods) { it.name } }

    val state: StateFlow<FoodsState> = combine(input, index) { input, index ->
        input.copy(foods = index.find(input.query).filter { it.isCustom || !input.onlyOwn })
    }.toState(viewModelScope, FoodsState())

    fun search(query: String) = input.update { it.copy(query = query) }

    fun showOnlyOwn(onlyOwn: Boolean) = input.update { it.copy(onlyOwn = onlyOwn) }

    fun startPricing(food: Food) =
        input.update { it.copy(pricing = FoodsState.Pricing(food, food.price?.toText().orEmpty())) }

    fun changePrice(text: String) = input.update { it.copy(pricing = it.pricing?.copy(text = text)) }

    fun stopPricing() = input.update { it.copy(pricing = null) }

    fun savePrice() {
        val pricing = input.value.pricing ?: return
        val price = pricing.price ?: return
        viewModelScope.launch { repository.changePrice(pricing.food.id, price) }
        stopPricing()
    }

    fun resetPrice() {
        val (food) = input.value.pricing ?: return
        viewModelScope.launch { repository.resetPrice(food.id) }
        stopPricing()
    }
}
