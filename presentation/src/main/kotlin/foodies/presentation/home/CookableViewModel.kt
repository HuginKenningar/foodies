package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.household.HouseholdRepository
import foodies.domain.menu.MenuRepository
import foodies.domain.pantry.CookableMenu
import foodies.domain.pantry.PantryRepository
import foodies.domain.pantry.cookable
import foodies.presentation.common.toState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

private val servingsRange = 1..20

data class CookableState(
    val servings: Int = 1,
    val ready: List<CookableMenu> = emptyList(),
    val almost: List<CookableMenu> = emptyList(),
)

class CookableViewModel(
    pantry: PantryRepository,
    menus: MenuRepository,
    household: HouseholdRepository,
) : ViewModel() {
    private val chosenServings = MutableStateFlow<Int?>(null)
    private val servings = combine(chosenServings, household.household) { chosen, household ->
        chosen ?: household.members.size.coerceIn(servingsRange)
    }

    val state: StateFlow<CookableState> =
        combine(pantry.items, menus.menus, servings) { items, menus, servings ->
            val (ready, almost) = items.cookable(menus, servings).partition(CookableMenu::isReady)
            CookableState(servings, ready, almost)
        }.toState(viewModelScope, CookableState())

    fun changeServings(change: Int) {
        chosenServings.value = (state.value.servings + change).coerceIn(servingsRange)
    }
}
