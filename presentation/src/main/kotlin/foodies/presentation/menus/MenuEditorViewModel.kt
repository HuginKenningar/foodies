package foodies.presentation.menus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.MealSlot
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.food.SearchIndex
import foodies.domain.menu.IngredientDraft
import foodies.domain.menu.MenuDraft
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuProblem
import foodies.domain.menu.MenuRepository
import foodies.domain.menu.toDraft
import foodies.domain.menu.toDrafts
import foodies.domain.menu.toIngredients
import foodies.presentation.common.toState
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MenuSource {
    data object Empty : MenuSource

    data class Copy(val id: MenuId) : MenuSource

    data class Edition(val id: MenuId) : MenuSource

    data class RecordedMeal(val date: LocalDate, val slot: MealSlot) : MenuSource
}

data class MenuEditorState(
    val draft: MenuDraft = MenuDraft(),
    val showsProblems: Boolean = false,
    val hasDeletedFoods: Boolean = false,
    val query: String? = null,
    val foods: List<Food> = emptyList(),
    val savedId: MenuId? = null,
    val isLoading: Boolean = false,
) {
    val problems: Set<MenuProblem> get() = if (showsProblems) draft.problems else emptySet()
}

class MenuEditorViewModel(
    private val menus: MenuRepository,
    private val foods: FoodRepository,
    private val diary: DiaryRepository,
    private val source: MenuSource,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {
    private val input = MutableStateFlow(MenuEditorState(isLoading = source != MenuSource.Empty))
    private val index = foods.foods.map { foods -> SearchIndex(foods) { it.name } }

    val state: StateFlow<MenuEditorState> = combine(input, index) { input, index ->
        if (input.query == null) input else input.copy(foods = index.find(input.query))
    }.toState(viewModelScope, input.value)

    init {
        viewModelScope.launch {
            load()
            input.update { it.copy(isLoading = false) }
        }
    }

    fun change(change: MenuDraft.() -> MenuDraft) = input.update { it.copy(draft = it.draft.change()) }

    fun toggleSlot(slot: MealSlot) = change { copy(slots = if (slot in slots) slots - slot else slots + slot) }

    fun searchFood(query: String) = input.update { it.copy(query = query) }

    fun stopSearching() = input.update { it.copy(query = null) }

    fun addIngredient(food: Food) {
        change { copy(ingredients = ingredients + IngredientDraft(food, amount = "")) }
        stopSearching()
    }

    fun changeAmount(position: Int, text: String) = change {
        copy(ingredients = ingredients.mapIndexed { at, item -> if (at == position) item.copy(amount = text) else item })
    }

    fun removeIngredient(position: Int) = change {
        copy(ingredients = ingredients.filterIndexed { at, _ -> at != position })
    }

    fun save() {
        val id = if (source is MenuSource.Edition) source.id else MenuId(newId())
        val menu = input.value.draft.toMenu(id)
        if (menu == null) {
            input.update { it.copy(showsProblems = true) }
            return
        }
        viewModelScope.launch {
            menus.saveCustom(menu)
            input.update { it.copy(savedId = id) }
        }
    }

    private suspend fun load() = when (source) {
        is MenuSource.Copy -> loadMenu(source.id)
        is MenuSource.Edition -> loadMenu(source.id)
        is MenuSource.RecordedMeal -> loadMeal(source)
        else -> Unit
    }

    private suspend fun loadMenu(id: MenuId) {
        val menu = menus.menus.first().first { it.id == id }
        change { menu.toDraft() }
    }

    private suspend fun loadMeal(meal: MenuSource.RecordedMeal) {
        val entries = diary.entriesOn(meal.date).first().filter { it.slot == meal.slot }
        val ingredients = entries.toIngredients(foods.foods.first(), menus.menus.first())
        if (ingredients == null) {
            input.update { it.copy(hasDeletedFoods = true) }
        } else {
            change { copy(slots = setOf(meal.slot), ingredients = ingredients.toDrafts()) }
        }
    }
}
