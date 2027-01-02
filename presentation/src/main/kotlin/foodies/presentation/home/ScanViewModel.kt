package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.food.FoodRepository
import foodies.domain.food.SearchIndex
import foodies.domain.food.toText
import foodies.domain.product.Barcode
import foodies.domain.product.ProductCatalog
import foodies.domain.product.ProductLabel
import foodies.domain.product.ProductLookup
import foodies.domain.product.ProductRepository
import foodies.domain.product.sameFood
import java.util.UUID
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
        val isOffline: Boolean,
        val foods: List<Food>,
        val query: String = "",
        val isCreating: Boolean = false,
    ) : ScanStep

    data class Ready(val editor: PantryItemEditor) : ScanStep
}

class ScanViewModel(
    private val products: ProductRepository,
    private val catalog: ProductCatalog,
    private val foods: FoodRepository,
    private val skipsNutrition: Boolean = false,
    private val newId: () -> String = { UUID.randomUUID().toString() },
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
            mutableStep.value = choosing.copy(query = query, foods = matches(query))
        }
    }

    fun create() = onChoosing { mutableStep.value = it.copy(isCreating = true) }

    fun choose(food: Food) = onChoosing { choosing ->
        val facts = factsOf(food, null) ?: blankFacts(food)
        mutableStep.value = ScanStep.Ready(PantryItemEditor(food, barcode = choosing.barcode, product = facts))
    }

    fun close() {
        searching.cancel()
        mutableStep.value = null
    }

    private fun lookUp(barcode: Barcode) = searchFor {
        val known = products.find(barcode)
        if (known == null) {
            propose(barcode)
        } else {
            val facts = factsOf(known.food, known.label) ?: askFacts(known.food, barcode)
            val editor = PantryItemEditor(known.food, amount = known.pack.toText(), barcode = barcode, product = facts)
            mutableStep.value = ScanStep.Ready(editor)
        }
    }

    private fun searchFor(search: suspend () -> Unit) {
        mutableStep.value = ScanStep.Searching
        searching = viewModelScope.launch { search() }
    }

    private suspend fun propose(barcode: Barcode) {
        val lookup = catalog.find(barcode)
        mutableStep.value = if (lookup is ProductLookup.Found) {
            ScanStep.Ready(editorOf(lookup.label, barcode))
        } else {
            ScanStep.Choosing(barcode, isOffline = lookup == ProductLookup.Unavailable, foods = emptyList())
        }
    }

    private suspend fun editorOf(label: ProductLabel, barcode: Barcode): PantryItemEditor {
        val ownId = FoodId(newId())
        val draft = label.toDraft().copy(skipsNutrition = skipsNutrition)
        val own = PantryItemEditor(
            food = draft.toPartialFood(ownId),
            amount = label.pack?.toText().orEmpty(),
            barcode = barcode,
            product = ProductFacts(draft, ownId, isOwnFood = true),
        )
        val same = sameFood(label, foods.foods.first())
        return if (same == null) own else own.countAs(same)
    }

    private suspend fun askFacts(food: Food, barcode: Barcode): ProductFacts {
        val answer = catalog.find(barcode)
        val isUseful = answer is ProductLookup.Found && answer.label.unit == food.unit
        return if (isUseful) ProductFacts(answer.label.toDraft()) else blankFacts(food)
    }

    private suspend fun matches(query: String): List<Food> = SearchIndex(foods.foods.first(), Food::name).find(query)

    private fun onChoosing(action: (ScanStep.Choosing) -> Unit) {
        (mutableStep.value as? ScanStep.Choosing)?.let(action)
    }
}
