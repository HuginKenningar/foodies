package foodies.app.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import foodies.domain.food.Nutrition
import foodies.domain.menu.MenuTag

private val calorieTags = setOf(MenuTag.DEFICIT, MenuTag.SURPLUS)

val LocalShowsNutrition = staticCompositionLocalOf { true }

@Composable
fun kcalInDiet(nutrition: Nutrition): String? =
    if (LocalShowsNutrition.current) kcalText(nutrition.wholeKcal) else null

@Composable
fun tagsInDiet(tags: Set<MenuTag>): Set<MenuTag> =
    if (LocalShowsNutrition.current) tags else tags - calorieTags
