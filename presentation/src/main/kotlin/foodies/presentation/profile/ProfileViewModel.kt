package foodies.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.exercise.ExerciseReturn
import foodies.domain.goal.EnergyExpenditure
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalRepository
import foodies.domain.goal.on
import foodies.domain.profile.AppMode
import foodies.domain.profile.Profile
import foodies.domain.profile.ProfileRepository
import foodies.domain.profile.ThemeChoice
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightHistory
import foodies.domain.weight.WeightRepository
import foodies.presentation.common.toState
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ProfileState(
    val profile: Profile = Profile(AppMode.DIET),
    val weight: Weight? = null,
    val goal: Goal? = null,
    val dailyKcal: Int? = null,
) {
    val isDiet: Boolean get() = profile.mode == AppMode.DIET
}

class ProfileViewModel(
    private val profiles: ProfileRepository,
    weights: WeightRepository,
    goals: GoalRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    val state: StateFlow<ProfileState> =
        combine(profiles.profile, weights.history, goals.goals, ::stateOf).toState(viewModelScope, ProfileState())

    fun chooseMode(mode: AppMode) = change { it.copy(mode = mode) }

    fun chooseTheme(theme: ThemeChoice) = change { it.copy(theme = theme) }

    fun chooseExerciseReturn(exerciseReturn: ExerciseReturn) = change { it.copy(exerciseReturn = exerciseReturn) }

    private fun change(change: (Profile) -> Profile) {
        viewModelScope.launch { profiles.save(change(profiles.profile.first() ?: return@launch)) }
    }

    private fun stateOf(stored: Profile?, history: WeightHistory, goals: List<Goal>): ProfileState {
        val profile = stored ?: Profile(AppMode.DIET)
        val weight = history.latest?.weight
        val goal = goals.on(today())
        val energy = profile.body?.let { EnergyExpenditure(it, today(), goal?.adjustmentKcal ?: 0) }
        return ProfileState(
            profile = profile,
            weight = weight,
            goal = goal.takeIf { profile.body?.canHaveGoal(today()) == true },
            dailyKcal = weight?.let { energy?.dailyKcal(it.kilos) }?.roundToInt(),
        )
    }
}
