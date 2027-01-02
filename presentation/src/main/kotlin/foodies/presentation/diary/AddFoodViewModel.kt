package foodies.presentation.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.FoodFinder
import foodies.domain.diary.FoodMatch
import foodies.domain.diary.MealSlot
import foodies.domain.diary.RECENT_LIMIT
import foodies.domain.diary.suggestedSlot
import foodies.domain.diary.toEntry
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuRepository
import foodies.domain.menu.toFood
import foodies.presentation.common.toState
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddFoodState(
    val target: Target? = null,
    val query: String = "",
    val matches: List<FoodMatch> = emptyList(),
    val selected: SelectedFood? = null,
) {
    data class Target(val date: LocalDate, val slot: MealSlot)

    data class SelectedFood(val food: Food, val editor: AmountEditor)

    val isOpen: Boolean get() = target != null
    val canCreateFood: Boolean get() = query.isNotBlank() && matches.isEmpty()
}

class AddFoodViewModel(
    foods: FoodRepository,
    menus: MenuRepository,
    private val diary: DiaryRepository,
    private val now: () -> LocalTime = LocalTime::now,
) : ViewModel() {
    private val input = MutableStateFlow(AddFoodState())
    private val finder = combine(
        foods.foods,
        menus.menus,
        diary.recentFoods(RECENT_LIMIT),
    ) { foods, menus, recent -> FoodFinder(foods + menus.map(Menu::toFood), recent) }
    private val matches = combine(finder, input.map { it.query }.distinctUntilChanged(), FoodFinder::find)

    val state: StateFlow<AddFoodState> =
        combine(input, matches) { state, found -> state.copy(matches = found) }.toState(viewModelScope, AddFoodState())

    fun open(date: LocalDate, slot: MealSlot? = null) {
        input.value = AddFoodState(AddFoodState.Target(date, slot ?: suggestedSlot(now())))
    }

    fun openWith(menu: Menu, date: LocalDate) {
        open(date)
        select(FoodMatch(menu.toFood(), lastAmount = null))
    }

    fun close() {
        input.value = AddFoodState()
    }

    fun search(query: String) = input.update { it.copy(query = query) }

    fun chooseSlot(slot: MealSlot) = input.update { it.copy(target = it.target?.copy(slot = slot)) }

    fun select(match: FoodMatch) =
        input.update { it.copy(selected = AddFoodState.SelectedFood(match.food, match.toEditor())) }

    fun backToSearch() = input.update { it.copy(selected = null) }

    fun changeAmount(text: String) = updateEditor { it.copy(text = text) }

    fun measureInPieces(inPieces: Boolean) = updateEditor { it.measuredInPieces(inPieces) }

    fun save() {
        val (date, slot) = input.value.target ?: return
        val (food, editor) = input.value.selected ?: return
        val amount = editor.amount ?: return
        viewModelScope.launch { diary.save(food.toEntry(amount, date, slot)) }
        close()
    }

    private fun updateEditor(change: (AmountEditor) -> AmountEditor) = input.update { state ->
        state.copy(selected = state.selected?.let { it.copy(editor = change(it.editor)) })
    }
}
