package foodies.domain.profile

import foodies.domain.exercise.ExerciseReturn

enum class AppMode { DIET, MEALS }

enum class ThemeChoice { DARK, LIGHT, SYSTEM }

data class Profile(
    val mode: AppMode,
    val body: Body? = null,
    val exerciseReturn: ExerciseReturn = ExerciseReturn.ALL,
    val theme: ThemeChoice = ThemeChoice.DARK,
)
