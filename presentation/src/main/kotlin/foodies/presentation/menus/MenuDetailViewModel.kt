package foodies.presentation.menus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuRepository
import foodies.domain.profile.AppMode
import foodies.domain.profile.ProfileRepository
import foodies.presentation.common.toState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val servingsRange = 1..20

data class MenuDetailState(
    val menu: Menu? = null,
    val servings: Int = 1,
    val canRecord: Boolean = false,
    val isDeleted: Boolean = false,
) {
    val prepared: Menu? = menu?.forServings(servings)
}

class MenuDetailViewModel(
    private val repository: MenuRepository,
    profiles: ProfileRepository,
    private val id: MenuId,
) : ViewModel() {
    private val input = MutableStateFlow(MenuDetailState())

    val state: StateFlow<MenuDetailState> =
        combine(repository.menus, profiles.profile, input) { menus, profile, input ->
            input.copy(menu = menus.find { it.id == id }, canRecord = profile?.mode == AppMode.DIET)
        }.toState(viewModelScope, MenuDetailState())

    fun changeServings(change: Int) = 
        input.update { it.copy(servings = (it.servings + change).coerceIn(servingsRange)) }

    fun delete() {
        viewModelScope.launch {
            repository.deleteCustom(id)
            input.update { it.copy(isDeleted = true) }
        }
    }
}
