package foodies.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalPlanner
import foodies.domain.goal.GoalRepository
import foodies.domain.goal.PlanResult
import foodies.domain.goal.on
import foodies.domain.goal.proposeMacros
import foodies.domain.profile.AppMode
import foodies.domain.profile.Body
import foodies.domain.profile.BodyDraft
import foodies.domain.profile.Profile
import foodies.domain.profile.ProfileRepository
import foodies.domain.profile.toDraft
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BodyState(
    val today: LocalDate,
    val draft: BodyDraft = BodyDraft(),
    val weight: String = "",
    val asksWeight: Boolean = false,
    val showsErrors: Boolean = false,
    val proposal: Goal? = null,
    val isDone: Boolean = false,
    val isLoading: Boolean = true,
) {
    val isMissingSex: Boolean get() = showsErrors && draft.sex == null
    val hasWrongBirthDate: Boolean get() = showsErrors && !draft.hasValidBirthDate(today)
    val hasWrongHeight: Boolean get() = showsErrors && !draft.hasValidHeight
    val hasWrongWeight: Boolean get() = showsErrors && asksWeight && Weight.parse(weight) == null
    val isMissingActivity: Boolean get() = showsErrors && draft.activity == null
}

class BodyViewModel(
    private val profiles: ProfileRepository,
    private val weights: WeightRepository,
    private val goals: GoalRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    private val mutableState = MutableStateFlow(BodyState(today()))

    val state: StateFlow<BodyState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val body = profiles.profile.first()?.body
            val draft = if (body == null) BodyDraft() else body.toDraft()
            val asksWeight = weights.history.first().latest == null
            mutableState.update { it.copy(draft = draft, asksWeight = asksWeight, isLoading = false) }
        }
    }

    fun change(change: BodyDraft.() -> BodyDraft) = mutableState.update { it.copy(draft = it.draft.change()) }

    fun changeWeight(text: String) = mutableState.update { it.copy(weight = text) }

    fun save() {
        val state = mutableState.value
        val body = state.draft.toBody(today())
        val weight = Weight.parse(state.weight)
        if (body == null || state.asksWeight && weight == null) {
            mutableState.update { it.copy(showsErrors = true) }
        } else {
            viewModelScope.launch { save(body, weight) }
        }
    }

    fun acceptProposal() {
        val proposal = mutableState.value.proposal ?: return
        viewModelScope.launch {
            goals.save(proposal)
            finish()
        }
    }

    fun finish() = mutableState.update { it.copy(proposal = null, isDone = true) }

    private suspend fun save(body: Body, weight: Weight?) {
        weight?.let { weights.save(WeightEntry(today(), it)) }
        profiles.save((profiles.profile.first() ?: Profile(AppMode.DIET)).copy(body = body))
        val proposal = newGoal(body)
        mutableState.update { it.copy(proposal = proposal, isDone = proposal == null) }
    }

    private suspend fun newGoal(body: Body): Goal? {
        val goal = goals.goals.first().on(today()) ?: return null
        val current = weights.history.first().latest ?: return null
        val result = GoalPlanner(body, current.weight, today()).evaluate(goal.choice)
        if (result !is PlanResult.Accepted || result.plan.kcal == goal.kcal) return null
        val macros = proposeMacros(goal.choice.type, result.plan.kcal, current.weight, body)
        return Goal(today(), goal.choice, result.plan.kcal, macros)
    }
}
