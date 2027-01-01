package foodies.app.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.Note
import foodies.app.common.ScreenColumn
import foodies.app.common.kcalText
import foodies.app.common.personLabel
import foodies.app.common.weightText
import foodies.app.navigation.BodyDestination
import foodies.app.navigation.ExercisesDestination
import foodies.app.navigation.FoodsDestination
import foodies.app.navigation.GoalDestination
import foodies.app.navigation.Navigator
import foodies.app.navigation.Tab
import foodies.app.navigation.TabTitle
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.domain.exercise.ExerciseReturn
import foodies.domain.profile.AppMode
import foodies.domain.profile.ThemeChoice
import foodies.presentation.profile.ProfileState
import foodies.presentation.profile.ProfileViewModel

@Composable
fun ProfileRoute(container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel { ProfileViewModel(container.profile, container.weights, container.goals) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ScreenColumn {
        TabTitle(Tab.PROFILE, Modifier)
        if (state.isDiet) GoalCard(state, navigator)
        CatalogCard(state.isDiet, navigator)
        SettingsCard(state, viewModel)
        BackupCard(container)
    }
}

@Composable
private fun GoalCard(state: ProfileState, navigator: Navigator) {
    val goal = state.goal
    FoodiesCard {
        Text(stringResource(R.string.goal), style = MaterialTheme.typography.titleMedium)
        if (goal != null) {
            Text(kcalText(goal.kcal), style = MaterialTheme.typography.headlineMedium)
            Note(stringResource(goal.choice.type.personLabel))
        }
        FoodiesButton(
            text = stringResource(if (goal == null) R.string.create_goal else R.string.change_goal),
            onClick = { navigator.open(GoalDestination) },
            modifier = Modifier.fillMaxWidth(),
        )
        state.weight?.let { Note(stringResource(R.string.current_weight, weightText(it))) }
        state.dailyKcal?.let { Note(stringResource(R.string.daily_expenditure, kcalText(it))) }
        FoodiesListItem(
            title = stringResource(R.string.body_data),
            onClick = { navigator.open(BodyDestination) },
            detail = stringResource(R.string.body_data_detail),
        )
    }
}

@Composable
private fun CatalogCard(isDiet: Boolean, navigator: Navigator) {
    FoodiesCard {
        FoodiesListItem(
            title = stringResource(R.string.foods_and_prices),
            onClick = { navigator.open(FoodsDestination) },
            detail = stringResource(R.string.foods_and_prices_detail),
        )
        if (isDiet) {
            FoodiesListItem(
                title = stringResource(R.string.exercises),
                onClick = { navigator.open(ExercisesDestination()) },
                detail = stringResource(R.string.exercises_detail),
            )
        }
    }
}

@Composable
private fun SettingsCard(state: ProfileState, viewModel: ProfileViewModel) {
    val profile = state.profile
    FoodiesCard {
        ChipGroup(
            options = AppMode.entries,
            selected = profile.mode,
            labelOf = AppMode::personLabel,
            onSelect = viewModel::chooseMode,
            title = stringResource(R.string.mode),
        )
        if (state.isDiet) {
            ChipGroup(
                options = ExerciseReturn.entries,
                selected = profile.exerciseReturn,
                labelOf = ExerciseReturn::personLabel,
                onSelect = viewModel::chooseExerciseReturn,
                title = stringResource(R.string.exercise_return),
            )
        }
        ChipGroup(
            options = ThemeChoice.entries,
            selected = profile.theme,
            labelOf = ThemeChoice::personLabel,
            onSelect = viewModel::chooseTheme,
            title = stringResource(R.string.theme),
        )
    }
}
