package foodies.app.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.designsystem.icon.FoodiesIcon
import foodies.designsystem.theme.ButtonShape
import foodies.designsystem.theme.FoodiesTheme
import foodies.designsystem.theme.primaryFill
import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.MealSlot
import foodies.domain.exercise.ExerciseEntry
import foodies.presentation.today.TodayState
import foodies.presentation.today.TodayViewModel

private val ListPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp)

class TodayActions(
    val onAddFood: (MealSlot?) -> Unit,
    val onSaveAsMenu: (MealSlot) -> Unit,
    val onCreateGoal: () -> Unit,
    val onWeight: () -> Unit,
    val onAddExercise: () -> Unit,
    val onEditExercise: (ExerciseEntry) -> Unit,
)

@Composable
fun TodayScreen(state: TodayState, viewModel: TodayViewModel, actions: TodayActions) {
    val snackbar = remember { SnackbarHostState() }
    DeletedEntryNotice(state.deleted, snackbar, viewModel)
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = FoodiesTheme.colors.text,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = { AddButton { actions.onAddFood(null) } },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ListPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "day") { DayHeader(state, viewModel) }
            item(key = "summary") { SummaryCard(state.summary, actions.onCreateGoal) }
            items(state.meals, key = { it.slot }) { meal ->
                MealCard(meal, actions.onAddFood, viewModel::edit, viewModel::startCopying, actions.onSaveAsMenu)
            }
            item(key = "complete") { CompleteDayCard(state.isComplete, viewModel::markComplete) }
            item(key = "exercise") { ExerciseCard(state, actions) }
            item(key = "weight") { WeightCard(state, actions.onWeight) }
        }
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = Modifier.primaryFill(FoodiesTheme.colors, ButtonShape),
        shape = ButtonShape,
        containerColor = Color.Transparent,
        contentColor = FoodiesTheme.colors.onPrimary,
        elevation = FloatingActionButtonDefaults.loweredElevation(0.dp, 0.dp, 0.dp, 0.dp),
    ) {
        Icon(painterResource(FoodiesIcon.ADD.drawable), contentDescription = null)
        Text(stringResource(R.string.add), Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun DeletedEntryNotice(deleted: DiaryEntry?, snackbar: SnackbarHostState, viewModel: TodayViewModel) {
    val message = stringResource(R.string.entry_deleted, deleted?.name.orEmpty())
    val undo = stringResource(R.string.undo)
    LaunchedEffect(deleted) {
        if (deleted == null) return@LaunchedEffect
        val result = snackbar.showSnackbar(message, undo, duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete() else viewModel.forgetDeleted()
    }
}
