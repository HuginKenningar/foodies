package foodies.app.onboarding

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.ScreenColumn
import foodies.app.profile.BackupResult
import foodies.app.profile.BodyRoute
import foodies.app.profile.rememberRestoreLauncher
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.presentation.profile.BackupViewModel

@Composable
fun OnboardingScreen(container: DataContainer, onOnlyMeals: () -> Unit) {
    var wantsDiet by rememberSaveable { mutableStateOf(false) }
    if (wantsDiet) {
        BodyRoute(container, onBack = { wantsDiet = false }, onDone = {}, Modifier.safeDrawingPadding())
    } else {
        ModeChoice(container, onDiet = { wantsDiet = true }, onOnlyMeals)
    }
}

@Composable
private fun ModeChoice(container: DataContainer, onDiet: () -> Unit, onOnlyMeals: () -> Unit) {
    ScreenColumn(Modifier.safeDrawingPadding()) {
        Text(
            text = stringResource(R.string.welcome),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 24.dp).semantics { heading() },
        )
        Note(stringResource(R.string.welcome_detail))
        FoodiesCard {
            FoodiesListItem(
                title = stringResource(R.string.mode_diet),
                onClick = onDiet,
                detail = stringResource(R.string.mode_diet_detail),
            )
        }
        FoodiesCard {
            FoodiesListItem(
                title = stringResource(R.string.mode_meals),
                onClick = onOnlyMeals,
                detail = stringResource(R.string.mode_meals_detail),
            )
        }
        RestoreChoice(container)
        Note(stringResource(R.string.privacy_note))
    }
}

@Composable
private fun RestoreChoice(container: DataContainer) {
    val viewModel = viewModel { BackupViewModel(container.backup) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val restore = rememberRestoreLauncher(viewModel)
    FoodiesCard {
        FoodiesListItem(stringResource(R.string.restore_backup), { restore.launch(arrayOf("*/*")) })
        BackupResult(state)
    }
}
