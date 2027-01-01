package foodies.app.common

import androidx.annotation.StringRes
import foodies.app.R
import foodies.domain.diary.Macro
import foodies.domain.exercise.ExerciseReturn
import foodies.domain.exercise.Intensity
import foodies.domain.goal.GoalType
import foodies.domain.goal.Rejection
import foodies.domain.goal.SafetyLimit
import foodies.domain.profile.Activity
import foodies.domain.profile.AppMode
import foodies.domain.profile.Sex
import foodies.domain.profile.ThemeChoice

private val labels: Map<Enum<*>, Int> = mapOf(
    Sex.FEMALE to R.string.sex_female,
    Sex.MALE to R.string.sex_male,
    Activity.SEDENTARY to R.string.activity_sedentary,
    Activity.LIGHT to R.string.activity_light,
    Activity.ACTIVE to R.string.activity_active,
    Activity.VERY_ACTIVE to R.string.activity_very_active,
    AppMode.DIET to R.string.mode_diet,
    AppMode.MEALS to R.string.mode_meals,
    ThemeChoice.DARK to R.string.theme_dark,
    ThemeChoice.LIGHT to R.string.theme_light,
    ThemeChoice.SYSTEM to R.string.theme_system,
    ExerciseReturn.ALL to R.string.return_all,
    ExerciseReturn.HALF to R.string.return_half,
    ExerciseReturn.NONE to R.string.return_none,
    Intensity.LIGHT to R.string.intensity_light,
    Intensity.MODERATE to R.string.intensity_moderate,
    Intensity.VIGOROUS to R.string.intensity_vigorous,
    GoalType.DEFICIT to R.string.goal_deficit,
    GoalType.MAINTENANCE to R.string.goal_maintenance,
    GoalType.SURPLUS to R.string.goal_surplus,
    Macro.PROTEIN to R.string.protein,
    Macro.CARBS to R.string.carbs,
    Macro.FAT to R.string.fat,
    SafetyLimit.MIN_KCAL to R.string.limit_min_kcal,
    SafetyLimit.MAX_DEFICIT to R.string.limit_max_deficit,
    SafetyLimit.MAX_LOSS_RATE to R.string.limit_max_loss,
    SafetyLimit.MAX_SURPLUS to R.string.limit_max_surplus,
    SafetyLimit.MAX_GAIN_RATE to R.string.limit_max_gain,
    Rejection.NOT_ALLOWED to R.string.rejection_not_allowed,
    Rejection.CONTRADICTS_TYPE to R.string.rejection_contradicts,
    Rejection.UNDERWEIGHT to R.string.rejection_underweight,
    Rejection.INVALID_DATE to R.string.rejection_date,
    Rejection.INVALID_PERCENT to R.string.rejection_percent,
)

@get:StringRes
val Enum<*>.personLabel: Int get() = labels.getValue(this)
