package foodies.presentation.goal

import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.goal.Plan
import foodies.domain.goal.PlanResult
import foodies.domain.weight.Weight
import java.time.LocalDate

enum class GoalStep { LOADING, NEEDS_BODY, NEEDS_WEIGHT, NOT_ALLOWED, EDITING, DONE }

data class GoalInput(
    val type: GoalType = GoalType.DEFICIT,
    val isByDate: Boolean = true,
    val weight: String = "",
    val date: LocalDate? = null,
    val percent: String = "",
) {
    fun toChoice(): GoalChoice? = when {
        type == GoalType.MAINTENANCE -> GoalChoice.Maintenance
        isByDate -> Weight.parse(weight)?.let { target -> date?.let { GoalChoice.TargetWeight(type, target, it) } }
        else -> percent.trim().toIntOrNull()?.let { GoalChoice.Percentage(type, it) }
    }
}

internal fun GoalChoice.toInput(): GoalInput = when {
    this is GoalChoice.TargetWeight -> GoalInput(type, isByDate = true, weight = weight.toText(), date = date)
    this is GoalChoice.Percentage -> GoalInput(type, isByDate = false, percent = percent.toString())
    else -> GoalInput(type)
}

data class MacrosInput(val protein: String = "", val carbs: String = "", val fat: String = "") {
    fun toMacros(): Macros? = Macros(
        proteinGrams = gramsOf(protein) ?: return null,
        carbsGrams = gramsOf(carbs) ?: return null,
        fatGrams = gramsOf(fat) ?: return null,
    )

    private fun gramsOf(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in 0..MAX_GRAMS }

    private companion object {
        const val MAX_GRAMS = 2_000
    }
}

internal fun Macros.toInput() = MacrosInput("$proteinGrams", "$carbsGrams", "$fatGrams")

data class GoalState(
    val step: GoalStep = GoalStep.LOADING,
    val today: LocalDate,
    val currentWeight: Weight? = null,
    val adjustmentKcal: Int = 0,
    val input: GoalInput = GoalInput(),
    val result: PlanResult? = null,
    val macros: MacrosInput = MacrosInput(),
    val asksNotice: Boolean = false,
) {
    val plan: Plan? get() = if (result is PlanResult.Accepted) result.plan else null

    val macrosExcess: Int
        get() {
            val target = plan ?: return 0
            return (macros.toMacros() ?: return 0).excessOver(target.kcal)
        }

    val goal: Goal?
        get() {
            val target = plan ?: return null
            val grams = macros.toMacros() ?: return null
            return if (macrosExcess == 0) Goal(today, target.choice, target.kcal, grams, adjustmentKcal) else null
        }
}
