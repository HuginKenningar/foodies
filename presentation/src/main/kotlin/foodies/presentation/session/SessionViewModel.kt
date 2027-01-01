package foodies.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.profile.AppMode
import foodies.domain.profile.Profile
import foodies.domain.profile.ProfileRepository
import foodies.presentation.common.toState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class Session(val isLoading: Boolean = true, val profile: Profile? = null)

class SessionViewModel(private val profiles: ProfileRepository) : ViewModel() {
    val state: StateFlow<Session> =
        profiles.profile.map { Session(isLoading = false, it) }.toState(viewModelScope, Session())

    fun useOnlyForMeals() {
        viewModelScope.launch { profiles.save(Profile(AppMode.MEALS)) }
    }
}
