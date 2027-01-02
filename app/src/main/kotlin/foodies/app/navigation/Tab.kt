package foodies.app.navigation

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import foodies.app.R
import foodies.designsystem.icon.FoodiesIcon
import foodies.domain.profile.AppMode
import kotlinx.serialization.Serializable

@Serializable
enum class Tab(@param:StringRes val title: Int, val icon: FoodiesIcon) : NavKey {
    TODAY(R.string.tab_today, FoodiesIcon.TODAY),
    MENUS(R.string.tab_menus, FoodiesIcon.MENUS),
    HOME(R.string.tab_home, FoodiesIcon.HOME),
    PROGRESS(R.string.tab_progress, FoodiesIcon.PROGRESS),
    PROFILE(R.string.tab_profile, FoodiesIcon.PROFILE);

    companion object {
        fun forMode(mode: AppMode): List<Tab> = if (mode == AppMode.DIET) entries else listOf(MENUS, HOME, PROFILE)
    }
}
