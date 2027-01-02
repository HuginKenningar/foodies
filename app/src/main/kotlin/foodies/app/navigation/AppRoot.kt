package foodies.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.common.LocalShowsNutrition
import foodies.app.onboarding.OnboardingScreen
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesBackground
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.profile.AppMode
import foodies.domain.profile.ThemeChoice
import foodies.presentation.session.SessionViewModel

@Composable
fun AppRoot(container: DataContainer) {
    val viewModel = viewModel { SessionViewModel(container.profile) }
    val session by viewModel.state.collectAsStateWithLifecycle()
    val profile = session.profile
    FoodiesTheme(isDark = isDark(profile?.theme)) {
        FoodiesBackground {
            when {
                session.isLoading -> Unit
                profile == null -> OnboardingScreen(container, viewModel::useOnlyForMeals)
                else -> CompositionLocalProvider(LocalShowsNutrition provides (profile.mode == AppMode.DIET)) {
                    FoodiesApp(container, profile.mode)
                }
            }
        }
    }
}

@Composable
private fun isDark(theme: ThemeChoice?): Boolean = when (theme) {
    ThemeChoice.LIGHT -> false
    ThemeChoice.SYSTEM -> isSystemInDarkTheme()
    else -> true
}
