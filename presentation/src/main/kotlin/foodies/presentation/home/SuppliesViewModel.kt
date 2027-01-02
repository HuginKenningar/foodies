package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.SearchIndex
import foodies.domain.supply.NEW_SUPPLY_ID
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplyRepository
import foodies.domain.supply.SupplySection
import foodies.domain.supply.SupplySuggestion
import foodies.domain.supply.inOrder
import foodies.domain.supply.missingFrom
import foodies.presentation.common.toState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SuppliesState(
    val supplies: List<Supply> = emptyList(),
    val query: String? = null,
    val suggestions: List<SupplySuggestion> = emptyList(),
    val editor: Supply? = null,
) {
    val canSave: Boolean get() = !editor?.name.isNullOrBlank()
}

val Supply.isNew: Boolean get() = id == NEW_SUPPLY_ID

class SuppliesViewModel(private val repository: SupplyRepository) : ViewModel() {
    private val input = MutableStateFlow(SuppliesState())

    val state: StateFlow<SuppliesState> =
        combine(input, repository.supplies, repository.suggestions) { input, supplies, suggestions ->
            val matches = input.query?.let { SearchIndex(suggestions.missingFrom(supplies), SupplySuggestion::name).find(it) }
            input.copy(supplies = supplies.inOrder(), suggestions = matches.orEmpty())
        }.toState(viewModelScope, SuppliesState())

    fun search(query: String) = input.update { it.copy(query = query) }

    fun choose(suggestion: SupplySuggestion) = store(suggestion.toSupply(Stock.ENOUGH))

    fun create() = input.update {
        it.copy(query = null, editor = Supply(NEW_SUPPLY_ID, it.query.orEmpty().trim(), SupplySection.CLEANING))
    }

    fun setStock(supply: Supply, stock: Stock) = store(supply.copy(stock = stock))

    fun edit(supply: Supply) = input.update { it.copy(editor = supply) }

    fun change(change: Supply.() -> Supply) = input.update { it.copy(editor = it.editor?.change()) }

    fun close() = input.update { SuppliesState() }

    fun save() {
        val editor = input.value.editor ?: return
        if (!input.value.canSave) return
        store(editor.copy(name = editor.name.trim()))
        close()
    }

    fun delete() {
        val editor = input.value.editor ?: return
        viewModelScope.launch { repository.delete(editor.id) }
        close()
    }

    private fun store(supply: Supply) {
        viewModelScope.launch { repository.save(supply) }
    }
}
