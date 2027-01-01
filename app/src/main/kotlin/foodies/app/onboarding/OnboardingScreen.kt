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
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.ScreenColumn
import foodies.app.profile.BodyRoute
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem

@Composable
fun OnboardingScreen(container: DataContainer, onOnlyMeals: () -> Unit) {
    var wantsDiet by rememberSaveable { mutableStateOf(false) }
    if (wantsDiet) {
        BodyRoute(container, onBack = { wantsDiet = false }, onDone = {}, Modifier.safeDrawingPadding())
    } else {
        ModeChoice(onDiet = { wantsDiet = true }, onOnlyMeals)
    }
}

@Composable
private fun ModeChoice(onDiet: () -> Unit, onOnlyMeals: () -> Unit) {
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
        Note(stringResource(R.string.privacy_note))
    }
}
