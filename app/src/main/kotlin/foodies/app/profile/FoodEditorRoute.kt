package foodies.app.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.data.DataContainer
import foodies.app.navigation.FoodEditorDestination
import foodies.app.navigation.Navigator
import foodies.domain.food.FoodId
import foodies.presentation.profile.FoodEditorViewModel

@Composable
fun FoodEditorRoute(destination: FoodEditorDestination, container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel {
        FoodEditorViewModel(container.foods, destination.foodId?.let(::FoodId), destination.name)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isDone) { if (state.isDone) navigator.back() }
    FoodEditorScreen(state, viewModel, navigator::back)
}
