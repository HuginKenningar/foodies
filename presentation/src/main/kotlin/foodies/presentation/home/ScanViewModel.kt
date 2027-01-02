package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.food.SearchIndex
import foodies.domain.food.toText
import foodies.domain.product.Barcode
import foodies.domain.product.FoodLabel
import foodies.domain.product.ProductCatalog
import foodies.domain.product.ProductLabel
import foodies.domain.product.ProductLookup
import foodies.domain.product.ProductRepository
import foodies.domain.product.suggestFoods
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface ScanStep {
    data class Reading(val text: String = "", val isWrong: Boolean = false) : ScanStep

    data object Searching : ScanStep

    data class Choosing(
        val barcode: Barcode,
        val lookup: ProductLookup,
        val foods: List<Food>,
        val query: String = "",
        val isCreating: Boolean = false,
    ) : ScanStep {
        val label: ProductLabel? get() = (lookup as? ProductLookup.Found)?.label
    }

    data class Ready(val editor: PantryItemEditor) : ScanStep
}

class ScanViewModel(
    private val products: ProductRepository,
    private val catalog: ProductCatalog,
    private val foods: FoodRepository,
) : ViewModel() {
    private val mutableStep = MutableStateFlow<ScanStep?>(null)
    private var searching: Job = Job()

    val step: StateFlow<ScanStep?> = mutableStep.asStateFlow()

    fun start() {
        mutableStep.value = ScanStep.Reading()
    }

    fun changeText(text: String) {
        mutableStep.value = ScanStep.Reading(text)
    }

    fun read(code: String) {
        if (mutableStep.value is ScanStep.Reading) Barcode.parse(code)?.let(::lookUp)
    }

    fun submit() {
        val reading = mutableStep.value as? ScanStep.Reading ?: return
        mutableStep.value = reading.copy(isWrong = true)
        read(reading.text)
    }

    fun search(query: String) = onChoosing { choosing ->
        searching.cancel()
        mutableStep.value = choosing.copy(query = query)
        searching = viewModelScope.launch {
            mutableStep.value = choosing.copy(query = query, foods = matches(query, choosing.label))
        }
    }

    fun create() = onChoosing { mutableStep.value = it.copy(isCreating = true) }

    fun choose(food: Food) = onChoosing { choosing ->
        prepare(food, choosing.label?.packFor(food), choosing.barcode, choosing.label?.factsFor(food))
    }

    fun correct(barcode: Barcode) = searchFor { ask(barcode) }

    fun close() {
        searching.cancel()
        mutableStep.value = null
    }

    private fun lookUp(barcode: Barcode) = searchFor {
        val known = products.find(barcode)
        if (known == null) {
            ask(barcode)
        } else {
            prepare(known.food, known.pack, barcode, known.label ?: askLabel(known.food, barcode))
        }
    }

    private fun searchFor(search: suspend () -> Unit) {
        mutableStep.value = ScanStep.Searching
        searching = viewModelScope.launch { search() }
    }

    private suspend fun ask(barcode: Barcode) {
        val lookup = catalog.find(barcode)
        val choosing = ScanStep.Choosing(barcode, lookup, emptyList())
        mutableStep.value = choosing.copy(foods = matches("", choosing.label))
    }

    private suspend fun askLabel(food: Food, barcode: Barcode): FoodLabel? {
        val answer = if (food.isCustom) ProductLookup.Missing else catalog.find(barcode)
        return if (answer is ProductLookup.Found) answer.label.factsFor(food) else null
    }

    private suspend fun matches(query: String, label: ProductLabel?): List<Food> {
        val all = foods.foods.first()
        return if (query.isBlank()) suggestFoods(label?.name.orEmpty(), all) else SearchIndex(all, Food::name).find(query)
    }

    private fun prepare(food: Food, pack: Amount?, barcode: Barcode, label: FoodLabel?) {
        val editor = PantryItemEditor(food, amount = pack?.toText().orEmpty(), barcode = barcode, label = label)
        mutableStep.value = ScanStep.Ready(editor)
    }

    private fun onChoosing(action: (ScanStep.Choosing) -> Unit) {
        (mutableStep.value as? ScanStep.Choosing)?.let(action)
    }
}
