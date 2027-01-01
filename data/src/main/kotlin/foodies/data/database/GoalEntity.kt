package foodies.data.database

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.weight.Weight
import java.time.LocalDate

@Entity(tableName = "goal")
data class GoalEntity(
    @PrimaryKey val validFromEpochDay: Long,
    val type: String,
    val percent: Int?,
    val targetGrams: Int?,
    val targetEpochDay: Long?,
    val kcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    @ColumnInfo(defaultValue = "0") val adjustmentKcal: Int,
)

internal fun Goal.toEntity() = GoalEntity(
    validFromEpochDay = validFrom.toEpochDay(),
    type = choice.type.name,
    percent = (choice as? GoalChoice.Percentage)?.percent,
    targetGrams = (choice as? GoalChoice.TargetWeight)?.run { weight.grams },
    targetEpochDay = (choice as? GoalChoice.TargetWeight)?.run { date.toEpochDay() },
    kcal = kcal,
    proteinGrams = macros.proteinGrams,
    carbsGrams = macros.carbsGrams,
    fatGrams = macros.fatGrams,
    adjustmentKcal = adjustmentKcal,
)

internal fun GoalEntity.toGoal() = Goal(
    validFrom = LocalDate.ofEpochDay(validFromEpochDay),
    choice = choice(),
    kcal = kcal,
    macros = Macros(proteinGrams, carbsGrams, fatGrams),
    adjustmentKcal = adjustmentKcal,
)

private fun GoalEntity.choice(): GoalChoice {
    val goalType = GoalType.valueOf(type)
    return when {
        percent != null -> GoalChoice.Percentage(goalType, percent)
        targetGrams != null && targetEpochDay != null ->
            GoalChoice.TargetWeight(goalType, Weight(targetGrams), LocalDate.ofEpochDay(targetEpochDay))
        else -> GoalChoice.Maintenance
    }
}
