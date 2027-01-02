package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.food.SearchIndex
import foodies.domain.food.toText
import foodies.domain.pantry.PantryItem
import foodies.domain.pantry.PantryRepository
import foodies.domain.pantry.inOrder
import foodies.domain.product.KnownProduct
import foodies.domain.product.ProductRepository
import foodies.presentation.common.toState
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PantryState(
    val today: LocalDate,
    val items: List<PantryItem> = emptyList(),
    val query: String? = null,
    val foods: List<Food> = emptyList(),
    val editor: PantryItemEditor? = null,
)

class PantryViewModel(
    private val pantry: PantryRepository,
    private val foods: FoodRepository,
    private val products: ProductRepository,
    private val today: LocalDate = LocalDate.now(),
) : ViewModel() {
    private val input = MutableStateFlow(PantryState(today))
    private val index = foods.foods.map { SearchIndex(it, Food::name) }

    val state: StateFlow<PantryState> = combine(input, pantry.items, index) { input, items, index ->
        input.copy(items = items.inOrder(today), foods = input.query?.let(index::find).orEmpty())
    }.toState(viewModelScope, input.value)

    fun search(query: String) = input.update { it.copy(query = query) }

    fun choose(food: Food) = input.update {
        it.copy(query = null, editor = if (it.editor == null) PantryItemEditor(food) else it.editor.countAs(food))
    }

    fun open(editor: PantryItemEditor) = input.update { it.copy(query = null, editor = editor) }

    fun edit(item: PantryItem) = input.update {
        val amount = if (item.isUsedUp) "" else item.amount.toText()
        val editor = PantryItemEditor(
            food = item.food,
            id = item.id,
            amount = amount,
            place = item.place,
            expiresOn = item.expiresOn,
            product = factsOf(item.food, item.label),
        )
        it.copy(editor = editor)
    }

    fun change(change: PantryItemEditor.() -> PantryItemEditor) =
        input.update { it.copy(editor = it.editor?.change()) }

    fun close() = input.update { it.copy(query = null, editor = if (it.query == null) null else it.editor) }

    fun save() {
        val editor = input.value.editor ?: return
        val item = editor.toItem() ?: return
        val label = item.label
        viewModelScope.launch {
            if (editor.isOwnFood) foods.saveCustom(item.food)
            pantry.save(item)
            if (editor.barcode != null) products.remember(editor.barcode, KnownProduct(item.food, item.amount, item.label))
            if (!editor.isNew && label != null) products.correct(item.food.id, label)
        }
        close()
    }

    fun delete() {
        val editor = input.value.editor ?: return
        viewModelScope.launch { pantry.delete(editor.id) }
        close()
    }
}
