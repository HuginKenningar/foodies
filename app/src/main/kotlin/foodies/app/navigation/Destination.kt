package foodies.app.navigation

import androidx.navigation3.runtime.NavKey
import foodies.domain.diary.MealSlot
import foodies.domain.menu.MenuId
import foodies.presentation.menus.MenuSource
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data object FoodsDestination : NavKey

@Serializable
data class FoodEditorDestination(val foodId: String? = null, val name: String = "") : NavKey

@Serializable
data class MenuDestination(val id: String) : NavKey

@Serializable
data class MenuEditorDestination(
    val menuId: String? = null,
    val isCopy: Boolean = false,
    val epochDay: Long = 0,
    val slot: MealSlot = MealSlot.OTHER,
) : NavKey {
    fun toSource(): MenuSource = when {
        menuId == null && epochDay == 0L -> MenuSource.Empty
        menuId == null -> MenuSource.RecordedMeal(LocalDate.ofEpochDay(epochDay), slot)
        isCopy -> MenuSource.Copy(MenuId(menuId))
        else -> MenuSource.Edition(MenuId(menuId))
    }
}

@Serializable
data object BodyDestination : NavKey

@Serializable
data object GoalDestination : NavKey

@Serializable
data class ExercisesDestination(val newName: String? = null) : NavKey
