package foodies.app.today

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.data.DataContainer
import foodies.app.diary.AddFoodSheet
import foodies.app.exercise.ExerciseSheet
import foodies.app.navigation.ExercisesDestination
import foodies.app.navigation.FoodEditorDestination
import foodies.app.navigation.GoalDestination
import foodies.app.navigation.MenuEditorDestination
import foodies.app.navigation.Navigator
import foodies.app.weight.WeightSheet
import foodies.presentation.diary.AddFoodViewModel
import foodies.presentation.exercise.AddExerciseViewModel
import foodies.presentation.today.TodayViewModel
import foodies.presentation.weight.WeightViewModel

@Composable
fun TodayRoute(container: DataContainer, navigator: Navigator) {
    val today = viewModel { 
        TodayViewModel(container.diary, container.exercises, container.weights, container.profile, container.goals)
    }
    val addFood = viewModel { AddFoodViewModel(container.foods, container.menus, container.diary) }
    val weight = viewModel { WeightViewModel(container.weights) }
    val addExercise = viewModel { AddExerciseViewModel(container.exercises, container.weights) }
    val state by today.state.collectAsStateWithLifecycle()
    val addState by addFood.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today.refreshToday() }
    TodayScreen(
        state = state,
        viewModel = today,
        actions = TodayActions(
            onAddFood = { slot -> addFood.open(state.date, slot) },
            onSaveAsMenu = { slot ->
                navigator.open(MenuEditorDestination(epochDay = state.date.toEpochDay(), slot = slot))
            },
            onCreateGoal = { navigator.open(GoalDestination) },
            onWeight = { weight.open(state.date) },
            onAddExercise = { addExercise.open(state.date) },
            onEditExercise = addExercise::edit,
        ),
    )
    if (addState.isOpen) {
        AddFoodSheet(addState, addFood) { name -> navigator.open(FoodEditorDestination(name = name)) }
    }
    WeightSheet(weight)
    ExerciseSheet(
        viewModel = addExercise,
        onAddWeight = { weight.open(state.date) },
        onCreate = { name -> navigator.open(ExercisesDestination(newName = name)) },
    )
    state.editing?.let { EditEntrySheet(it, today) }
    state.copying?.let { CopyMealSheet(it, state, today) }
}
