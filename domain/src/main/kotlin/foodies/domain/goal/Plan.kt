package foodies.domain.goal

data class Plan(val choice: GoalChoice, val kcal: Int, val dailyKcal: Int, val curve: List<Double>) {
    val difference: Int get() = kcal - dailyKcal

    val kilosPerWeek: Double get() = (curve.last() - curve.first()) / (curve.size - 1) * DAYS_PER_WEEK
}

enum class Rejection { NOT_ALLOWED, CONTRADICTS_TYPE, UNDERWEIGHT, INVALID_DATE, INVALID_PERCENT }

sealed interface PlanResult {
    data class Accepted(val plan: Plan) : PlanResult

    data class Unsafe(val broken: Set<SafetyLimit>, val alternatives: List<Plan>) : PlanResult

    data class Rejected(val reason: Rejection) : PlanResult
}
