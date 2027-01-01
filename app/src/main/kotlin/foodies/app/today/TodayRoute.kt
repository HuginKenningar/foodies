package foodies.app.today

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.data.DataContainer
import foodies.app.diary.AddFoodSheet
import foodies.app.navigation.FoodEditorDestination
import foodies.app.navigation.Navigator
import foodies.app.navigation.Tab
import foodies.presentation.diary.AddFoodViewModel
import foodies.presentation.today.TodayViewModel

@Composable
fun TodayRoute(container: DataContainer, navigator: Navigator) {
    val today = viewModel { TodayViewModel(container.diary) }
    val addFood = viewModel { AddFoodViewModel(container.foods, container.diary) }
    val state by today.state.collectAsStateWithLifecycle()
    val addState by addFood.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today.refreshToday() }
    TodayScreen(
        state = state,
        viewModel = today,
        onAdd = { slot -> addFood.open(state.date, slot) },
        onCreateGoal = { navigator.select(Tab.PROFILE) },
    )
    if (addState.isOpen) {
        AddFoodSheet(addState, addFood) { name -> navigator.open(FoodEditorDestination(name = name)) }
    }
    state.editing?.let { EditEntrySheet(it, today) }
    state.copying?.let { CopyMealSheet(it, state, today) }
}
