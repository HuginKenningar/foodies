package foodies.app.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import foodies.domain.food.Nutrition

val LocalShowsNutrition = staticCompositionLocalOf { true }

@Composable
fun kcalInDiet(nutrition: Nutrition): String? =
    if (LocalShowsNutrition.current) kcalText(nutrition.wholeKcal) else null
