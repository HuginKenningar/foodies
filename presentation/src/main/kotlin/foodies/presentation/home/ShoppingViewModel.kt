package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.weekFrom
import foodies.domain.menu.MenuRepository
import foodies.domain.pantry.PantryRepository
import foodies.domain.pantry.shortageFor
import foodies.domain.shopping.FoodToBuy
import foodies.domain.shopping.Purchase
import foodies.domain.shopping.ShoppingList
import foodies.domain.shopping.ShoppingNote
import foodies.domain.shopping.ShoppingRepository
import foodies.domain.shopping.foodsToBuy
import foodies.domain.shopping.suppliesToBuy
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplyRepository
import foodies.presentation.common.toState
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShoppingViewModel(
    private val shopping: ShoppingRepository,
    private val supplies: SupplyRepository,
    pantry: PantryRepository,
    household: HouseholdRepository,
    menus: MenuRepository,
    foods: FoodRepository,
    today: LocalDate = LocalDate.now(),
) : ViewModel() {
    private val input = MutableStateFlow(ShoppingInput())
    private val week = combine(flowOf(today), household.household, household.plans, menus.menus, ::weekFrom)
    private val shortage = combine(pantry.items, week) { items, week -> items.shortageFor(week.flatMap { it.meals }) }
    private val list = combine(shortage, shopping.extras, supplies.supplies, shopping.notes) { shortage, extras, supplies, notes ->
        ShoppingList(foodsToBuy(shortage.missing, extras), suppliesToBuy(supplies), notes)
    }
    private val search = combine(foods.foods, supplies.supplies, supplies.suggestions, ::ShoppingSearch)

    val state: StateFlow<ShoppingState> =
        combine(input, list, shopping.purchases, search) { input, list, purchases, search ->
            ShoppingState(list, purchases, input.query, search.find(input.query), input.editor)
        }.toState(viewModelScope, ShoppingState())

    fun search(query: String) = input.update { it.copy(query = query) }

    fun choose(food: Food) = input.update { ShoppingInput(editor = ShoppingEditor(food)) }

    fun choose(supply: Supply) = closeAfter { supplies.save(supply.copy(stock = Stock.OUT)) }

    fun addNote() {
        val name = input.value.query.orEmpty().trim()
        if (name.isNotEmpty()) closeAfter { shopping.addNote(name) }
    }

    fun open(line: FoodToBuy) = input.update { it.copy(editor = line.toEditor()) }

    fun changeAmount(amount: String) = input.update { it.copy(editor = it.editor?.copy(amount = amount)) }

    fun close() = input.update { ShoppingInput() }

    fun confirm() {
        val editor = input.value.editor ?: return
        val amount = editor.parsed ?: return
        closeAfter { if (editor.line == null) shopping.add(editor.food, amount) else shopping.buy(editor.food, amount) }
    }

    fun removeExtra() {
        val editor = input.value.editor ?: return
        closeAfter { shopping.removeExtra(editor.food.id) }
    }

    fun buy(line: FoodToBuy) = run { shopping.buy(line.food, line.amount) }

    fun buy(supply: Supply) = run { shopping.buy(supply) }

    fun buy(note: ShoppingNote) = run { shopping.buy(note) }

    fun remove(note: ShoppingNote) = run { shopping.removeNote(note.id) }

    fun undo(purchase: Purchase) = run { shopping.undo(purchase) }

    fun clearPurchases() = run { shopping.clearPurchases() }

    private fun closeAfter(action: suspend () -> Unit) {
        run(action)
        close()
    }

    private fun run(action: suspend () -> Unit) {
        viewModelScope.launch { action() }
    }
}
