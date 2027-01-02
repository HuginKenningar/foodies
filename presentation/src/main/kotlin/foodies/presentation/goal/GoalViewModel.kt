package foodies.presentation.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalPlanner
import foodies.domain.goal.GoalRepository
import foodies.domain.goal.GoalType
import foodies.domain.goal.PlanResult
import foodies.domain.goal.on
import foodies.domain.goal.proposeMacros
import foodies.domain.profile.Body
import foodies.domain.profile.ProfileRepository
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GoalViewModel(
    private val profiles: ProfileRepository,
    private val weights: WeightRepository,
    private val goals: GoalRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    private class Person(val body: Body, val weight: Weight)

    private val mutableState = MutableStateFlow(GoalState(today = today()))
    private var person: Person? = null
    private var hasAcceptedNotice = false

    val state: StateFlow<GoalState> = mutableState.asStateFlow()

    fun reloadIfMissing() {
        if (person == null) viewModelScope.launch { load() }
    }

    fun change(change: GoalInput.() -> GoalInput) = evaluate(mutableState.value.input.change())

    fun choose(choice: GoalChoice) = evaluate(choice.toInput())

    fun changeMacros(change: MacrosInput.() -> MacrosInput) =
        mutableState.update { it.copy(macros = it.macros.change()) }

    fun save() {
        val isMaintenance = mutableState.value.input.type == GoalType.MAINTENANCE
        if (isMaintenance || hasAcceptedNotice) {
            acceptNotice()
        } else {
            mutableState.update { it.copy(asksNotice = it.goal != null) }
        }
    }

    fun dismissNotice() = mutableState.update { it.copy(asksNotice = false) }

    fun acceptNotice() {
        val goal = mutableState.value.goal ?: return
        viewModelScope.launch {
            goals.save(goal)
            mutableState.update { it.copy(step = GoalStep.DONE, asksNotice = false) }
        }
    }

    private suspend fun load() {
        val body = profiles.profile.first()?.body
        val weight = weights.history.first().latest?.weight
        when {
            body == null -> show(GoalStep.NEEDS_BODY)
            !body.canHaveGoal(today()) -> show(GoalStep.NOT_ALLOWED)
            weight == null -> show(GoalStep.NEEDS_WEIGHT)
            else -> edit(body, weight)
        }
    }

    private suspend fun edit(body: Body, weight: Weight) {
        val previous = goals.goals.first()
        val current = previous.on(today())
        person = Person(body, weight)
        hasAcceptedNotice = previous.any { it.choice.type != GoalType.MAINTENANCE }
        mutableState.update { 
            it.copy(
                step = GoalStep.EDITING,
                currentWeight = weight,
                adjustmentKcal = if (current == null) 0 else current.adjustmentKcal,
            )
        }
        evaluate(if (current == null) GoalInput() else current.choice.toInput())
    }

    private fun show(step: GoalStep) = mutableState.update { it.copy(step = step) }

    private fun evaluate(input: GoalInput) {
        val person = person ?: return
        val planner = GoalPlanner(person.body, person.weight, today(), mutableState.value.adjustmentKcal)
        val result = input.toChoice()?.let(planner::evaluate)
        mutableState.update { it.copy(input = input, result = result, macros = macrosFor(person, result)) }
    }

    private fun macrosFor(person: Person, result: PlanResult?): MacrosInput {
        if (result !is PlanResult.Accepted) return MacrosInput()
        val (choice, kcal) = result.plan
        return proposeMacros(choice.type, kcal, person.weight, person.body).toInput()
    }
}
