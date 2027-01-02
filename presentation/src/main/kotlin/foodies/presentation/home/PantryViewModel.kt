package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.food.Nutrition
import foodies.domain.food.SearchIndex
import foodies.domain.food.StoragePlace
import foodies.domain.food.toText
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.pantry.PantryRepository
import foodies.domain.pantry.inOrder
import foodies.domain.product.Barcode
import foodies.domain.product.FoodLabel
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

data class PantryItemEditor(
    val food: Food,
    val id: Long = NEW_ITEM_ID,
    val amount: String = "",
    val place: StoragePlace = food.place,
    val expiresOn: LocalDate? = null,
    val barcode: Barcode? = null,
    val label: FoodLabel? = null,
) {
    val nutrition: Nutrition get() = if (label == null) food.nutrition else label.nutrition

    val total: Nutrition? get() = Amount.parse(amount)?.let(nutrition::forAmount)

    val isNew: Boolean get() = id == NEW_ITEM_ID

    fun toItem(): PantryItem? = Amount.parse(amount)?.let { PantryItem(id, food, it, place, expiresOn, label) }
}

data class PantryState(
    val today: LocalDate,
    val items: List<PantryItem> = emptyList(),
    val query: String? = null,
    val foods: List<Food> = emptyList(),
    val editor: PantryItemEditor? = null,
)

class PantryViewModel(
    private val pantry: PantryRepository,
    foods: FoodRepository,
    private val products: ProductRepository,
    private val today: LocalDate = LocalDate.now(),
) : ViewModel() {
    private val input = MutableStateFlow(PantryState(today))
    private val index = foods.foods.map { SearchIndex(it, Food::name) }

    val state: StateFlow<PantryState> = combine(input, pantry.items, index) { input, items, index ->
        input.copy(items = items.inOrder(today), foods = input.query?.let(index::find).orEmpty())
    }.toState(viewModelScope, input.value)

    fun search(query: String) = input.update { it.copy(query = query) }

    fun add(food: Food) = open(PantryItemEditor(food))

    fun open(editor: PantryItemEditor) = input.update { it.copy(query = null, editor = editor) }

    fun edit(item: PantryItem) = input.update {
        val amount = if (item.isUsedUp) "" else item.amount.toText()
        it.copy(editor = PantryItemEditor(item.food, item.id, amount, item.place, item.expiresOn, label = item.label))
    }

    fun change(change: PantryItemEditor.() -> PantryItemEditor) =
        input.update { it.copy(editor = it.editor?.change()) }

    fun close() = input.update { it.copy(query = null, editor = null) }

    fun save() {
        val editor = input.value.editor ?: return
        val item = editor.toItem() ?: return
        viewModelScope.launch {
            pantry.save(item)
            if (editor.barcode != null) products.remember(editor.barcode, KnownProduct(item.food, item.amount, item.label))
        }
        close()
    }

    fun delete() {
        val editor = input.value.editor ?: return
        viewModelScope.launch { pantry.delete(editor.id) }
        close()
    }
}
