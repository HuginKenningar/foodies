package foodies.domain.goal

import foodies.domain.profile.Body
import foodies.domain.weight.Weight
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private const val MIN_BODY_MASS_INDEX = 18.5
private const val MAX_PLAN_DAYS = 1_825
private const val CURVE_DAYS = 90
private const val SEARCH_STEPS = 40
private const val MAX_SEARCH_KCAL = 20_000.0
private const val PERCENT = 100

class GoalPlanner(
    private val body: Body,
    private val weight: Weight,
    private val today: LocalDate,
    adjustmentKcal: Int = 0,
) {
    private val energy = EnergyExpenditure(body, today, adjustmentKcal)
    private val dailyKcal = energy.dailyKcal(weight.kilos)

    fun evaluate(choice: GoalChoice): PlanResult {
        if (!body.canHaveGoal(today)) return PlanResult.Rejected(Rejection.NOT_ALLOWED)
        return when {
            choice is GoalChoice.Percentage -> evaluatePercentage(choice)
            choice is GoalChoice.TargetWeight -> evaluateTarget(choice)
            else -> PlanResult.Accepted(plan(choice, dailyKcal.roundToInt(), CURVE_DAYS))
        }
    }

    private fun evaluatePercentage(choice: GoalChoice.Percentage): PlanResult {
        if (choice.percent !in 1..PERCENT) return PlanResult.Rejected(Rejection.INVALID_PERCENT)
        return checked(percentagePlan(choice)) { safe ->
            val margin = (safe.extremeKcal - dailyKcal) * signOf(choice.type)
            val percent = (margin * PERCENT / dailyKcal).toInt()
            if (percent > 0) listOf(percentagePlan(choice.copy(percent = percent))) else emptyList()
        }
    }

    private fun evaluateTarget(choice: GoalChoice.TargetWeight): PlanResult {
        rejectionOf(choice)?.let { return PlanResult.Rejected(it) }
        return checked(targetPlan(choice)) { safe ->
            listOfNotNull(firstSafeDate(choice, safe.extremeKcal), reachableWeight(choice, safe.extremeKcal))
        }
    }

    private fun rejectionOf(choice: GoalChoice.TargetWeight): Rejection? = when {
        !isTowards(choice.type, choice.weight) -> Rejection.CONTRADICTS_TYPE
        choice.weight.kilos < kilosForBodyMassIndex(MIN_BODY_MASS_INDEX, body) -> Rejection.UNDERWEIGHT
        daysUntil(choice.date) !in 1..MAX_PLAN_DAYS -> Rejection.INVALID_DATE
        else -> null
    }

    private fun checked(plan: Plan, alternatives: (SafeIntake) -> List<Plan>): PlanResult {
        val safe = SafeIntake(plan.choice.type, dailyKcal, weight.kilos, body.sex)
        val broken = safe.brokenBy(plan.kcal)
        return if (broken.isEmpty()) PlanResult.Accepted(plan) else PlanResult.Unsafe(broken, alternatives(safe))
    }

    private fun firstSafeDate(choice: GoalChoice.TargetWeight, kcal: Int): Plan? {
        val days = energy.weightsEating(kcal.toDouble(), weight.kilos)
            .take(MAX_PLAN_DAYS + 1)
            .indexOfFirst { kilos -> (kilos - choice.weight.kilos) * signOf(choice.type) >= 0 }
        return if (days < 0) null else targetPlan(choice.copy(date = today.plusDays(days.toLong())))
    }

    private fun reachableWeight(choice: GoalChoice.TargetWeight, kcal: Int): Plan? {
        val kilos = energy.weightAfter(daysUntil(choice.date).toInt(), kcal.toDouble(), weight.kilos)
        val reachable = Weight.ofKilosTowards(weight, kilos)
        return if (isTowards(choice.type, reachable)) targetPlan(choice.copy(weight = reachable)) else null
    }

    private fun isTowards(type: GoalType, target: Weight) =
        if (type == GoalType.DEFICIT) target < weight else target > weight

    private fun kcalToReach(target: Weight, days: Int): Int {
        var low = 0.0
        var high = MAX_SEARCH_KCAL
        repeat(SEARCH_STEPS) {
            val middle = (low + high) / 2
            if (energy.weightAfter(days, middle, weight.kilos) > target.kilos) high = middle else low = middle
        }
        return low.roundToInt()
    }

    private fun daysUntil(date: LocalDate) = ChronoUnit.DAYS.between(today, date)

    private fun targetPlan(choice: GoalChoice.TargetWeight): Plan {
        val days = daysUntil(choice.date).toInt()
        return plan(choice, kcalToReach(choice.weight, days), days)
    }

    private fun percentagePlan(choice: GoalChoice.Percentage): Plan {
        val percent = PERCENT + signOf(choice.type) * choice.percent
        return plan(choice, (dailyKcal * percent / PERCENT).roundToInt(), CURVE_DAYS)
    }

    private fun signOf(type: GoalType) = if (type == GoalType.DEFICIT) -1 else 1

    private fun plan(choice: GoalChoice, kcal: Int, days: Int) = Plan(
        choice = choice,
        kcal = kcal,
        dailyKcal = dailyKcal.roundToInt(),
        curve = energy.weightsEating(kcal.toDouble(), weight.kilos).take(days + 1).toList(),
    )
}
