package foodies.domain.goal

import foodies.domain.profile.Body
import foodies.domain.weight.Weight
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

enum class GoalType { DEFICIT, MAINTENANCE, SURPLUS }

sealed interface GoalChoice {
    val type: GoalType

    data object Maintenance : GoalChoice {
        override val type = GoalType.MAINTENANCE
    }

    data class Percentage(override val type: GoalType, val percent: Int) : GoalChoice

    data class TargetWeight(override val type: GoalType, val weight: Weight, val date: LocalDate) : GoalChoice
}

data class Goal(
    val validFrom: LocalDate,
    val choice: GoalChoice,
    val kcal: Int,
    val macros: Macros,
    val adjustmentKcal: Int = 0,
) {
    fun recalculated(body: Body, weight: Weight, today: LocalDate, adjustmentKcal: Int = this.adjustmentKcal): Goal? {
        val result = GoalPlanner(body, weight, today, adjustmentKcal).evaluate(choice)
        if (result !is PlanResult.Accepted) return null
        val kcal = result.plan.kcal
        return Goal(today, choice, kcal, proposeMacros(choice.type, kcal, weight, body), adjustmentKcal)
    }
}

fun List<Goal>.on(date: LocalDate): Goal? = filter { it.validFrom <= date }.maxByOrNull { it.validFrom }

interface GoalRepository {
    val goals: Flow<List<Goal>>

    suspend fun save(goal: Goal)
}
