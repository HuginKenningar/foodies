package foodies.app.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.data.DataContainer
import foodies.app.navigation.FoodEditorDestination
import foodies.app.navigation.Navigator
import foodies.presentation.profile.FoodsViewModel

@Composable
fun FoodsRoute(container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel { FoodsViewModel(container.foods) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoodsScreen(
        state = state,
        viewModel = viewModel,
        onBack = navigator::back,
        onOpenEditor = { id -> navigator.open(FoodEditorDestination(foodId = id)) },
    )
    state.pricing?.let { PriceSheet(it, viewModel) }
}
