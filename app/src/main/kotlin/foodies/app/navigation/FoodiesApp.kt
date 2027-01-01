package foodies.app.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import foodies.designsystem.component.FoodiesBackground

@Composable
fun FoodiesApp() {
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
                entryProvider = entryProvider { entry<Tab> { TabTitle(it) } },
            )
        }
    }
}

@Composable
private fun TabTitle(tab: Tab) {
    Text(
        text = stringResource(tab.title),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(16.dp).semantics { heading() },
    )
}
