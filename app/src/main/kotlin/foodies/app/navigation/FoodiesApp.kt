package foodies.app.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import foodies.app.exercise.ExercisesRoute
import foodies.app.goal.GoalRoute
import foodies.app.home.HomeRoute
import foodies.app.menus.MenuDetailRoute
import foodies.app.menus.MenuEditorRoute
import foodies.app.menus.MenusRoute
import foodies.app.profile.BodyRoute
import foodies.app.profile.FoodEditorRoute
import foodies.app.profile.FoodsRoute
import foodies.app.profile.ProfileRoute
import foodies.app.progress.ProgressRoute
import foodies.app.today.TodayRoute
import foodies.data.DataContainer
import foodies.domain.profile.AppMode

@Composable
fun FoodiesApp(container: DataContainer, mode: AppMode) {
    val tabs = Tab.forMode(mode)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(container) { lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { container.sync.run() } }
    val backStack = rememberNavBackStack(tabs.first())
    val navigator = remember(backStack, mode) { Navigator(backStack, tabs.first()) }
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = { FoodiesNavigationBar(tabs, navigator.currentTab, navigator::select) },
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
                menuEntries(container, navigator)
                profileEntries(container, navigator)
            },
        )
    }
}

private fun EntryProviderScope<NavKey>.menuEntries(container: DataContainer, navigator: Navigator) {
    entry<MenuDestination> { MenuDetailRoute(it, container, navigator) }
    entry<MenuEditorDestination> { MenuEditorRoute(it, container, navigator) }
}

private fun EntryProviderScope<NavKey>.profileEntries(container: DataContainer, navigator: Navigator) {
    entry<FoodsDestination> { FoodsRoute(container, navigator) }
    entry<FoodEditorDestination> { FoodEditorRoute(it, container, navigator) }
    entry<BodyDestination> { BodyRoute(container, onBack = navigator::back, onDone = navigator::back) }
    entry<GoalDestination> { GoalRoute(container, navigator) }
    entry<ExercisesDestination> { ExercisesRoute(it, container, navigator) }
}

@Composable
private fun TabContent(tab: Tab, container: DataContainer, navigator: Navigator) {
    when (tab) {
        Tab.TODAY -> TodayRoute(container, navigator)
        Tab.MENUS -> MenusRoute(container, navigator)
        Tab.HOME -> HomeRoute(container, navigator)
        Tab.PROGRESS -> ProgressRoute(container)
        else -> ProfileRoute(container, navigator)
    }
}
