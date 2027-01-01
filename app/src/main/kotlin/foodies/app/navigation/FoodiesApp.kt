package foodies.app.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import foodies.data.DataContainer
import foodies.app.profile.FoodEditorRoute
import foodies.app.profile.FoodsRoute
import foodies.app.profile.ProfileScreen
import foodies.app.today.TodayRoute
import foodies.designsystem.component.FoodiesBackground

@Composable
fun FoodiesApp(container: DataContainer) {
    val backStack = rememberNavBackStack(Tab.TODAY)
    val navigator = remember(backStack) { Navigator(backStack) }
    FoodiesBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { FoodiesNavigationBar(navigator.currentTab, navigator::select) },
        ) { padding ->
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.padding(padding).consumeWindowInsets(padding),
                onBack = navigator::back,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider<NavKey> {
                    entry<Tab> { TabContent(it, container, navigator) }
                    entry<FoodsDestination> { FoodsRoute(container, navigator) }
                    entry<FoodEditorDestination> { FoodEditorRoute(it, container, navigator) }
                },
            )
        }
    }
}

@Composable
private fun TabContent(tab: Tab, container: DataContainer, navigator: Navigator) {
    when (tab) {
        Tab.TODAY -> TodayRoute(container, navigator)
        Tab.PROFILE -> ProfileScreen(onOpenFoods = { navigator.open(FoodsDestination) })
        else -> TabTitle(tab)
    }
}
