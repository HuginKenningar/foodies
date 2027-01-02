package foodies.domain.goal

import foodies.domain.profile.Sex
import kotlin.math.ceil
import kotlin.math.floor

private const val MIN_KCAL_FEMALE = 1_200.0
private const val MIN_KCAL_MALE = 1_500.0
private const val MAX_DEFICIT = 0.25
private const val MAX_SURPLUS = 0.15
private const val MAX_WEEKLY_LOSS = 0.01
private const val MAX_WEEKLY_GAIN = 0.005

enum class SafetyLimit { MIN_KCAL, MAX_DEFICIT, MAX_LOSS_RATE, MAX_SURPLUS, MAX_GAIN_RATE }

internal class SafeIntake(type: GoalType, dailyKcal: Double, kilos: Double, sex: Sex) {
    private val isDeficit = type == GoalType.DEFICIT

    private val limits: Map<SafetyLimit, Double> = if (isDeficit) {
        mapOf(
            SafetyLimit.MIN_KCAL to if (sex == Sex.FEMALE) MIN_KCAL_FEMALE else MIN_KCAL_MALE,
            SafetyLimit.MAX_DEFICIT to dailyKcal * (1 - MAX_DEFICIT),
            SafetyLimit.MAX_LOSS_RATE to dailyKcal - kcalPerDay(kilos * MAX_WEEKLY_LOSS),
        )
    } else {
        mapOf(
            SafetyLimit.MAX_SURPLUS to dailyKcal * (1 + MAX_SURPLUS),
            SafetyLimit.MAX_GAIN_RATE to dailyKcal + kcalPerDay(kilos * MAX_WEEKLY_GAIN),
        )
    }

    val extremeKcal: Int = if (isDeficit) ceil(limits.values.max()).toInt() else floor(limits.values.min()).toInt()

    fun brokenBy(kcal: Int): Set<SafetyLimit> =
        limits.filterValues { limit -> if (isDeficit) kcal < floor(limit) else kcal > ceil(limit) }.keys
}
