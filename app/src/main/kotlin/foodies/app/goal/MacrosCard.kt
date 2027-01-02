package foodies.app.goal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.ErrorNote
import foodies.app.common.Note
import foodies.app.common.kcalText
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesTextField
import foodies.presentation.goal.GoalState
import foodies.presentation.goal.GoalViewModel

@Composable
fun MacrosCard(state: GoalState, viewModel: GoalViewModel) {
    val macros = state.macros
    FoodiesCard {
        Text(stringResource(R.string.macros), style = MaterialTheme.typography.titleMedium)
        Note(stringResource(R.string.macros_detail))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val share = Modifier.weight(1f)
            GramsField(R.string.protein, macros.protein, share) { viewModel.changeMacros { copy(protein = it) } }
            GramsField(R.string.carbs, macros.carbs, share) { viewModel.changeMacros { copy(carbs = it) } }
            GramsField(R.string.fat, macros.fat, share) { viewModel.changeMacros { copy(fat = it) } }
        }
        when {
            state.macrosExcess > 0 -> ErrorNote(stringResource(R.string.macros_excess, kcalText(state.macrosExcess)))
            state.goal == null -> ErrorNote(stringResource(R.string.macros_error))
        }
    }
}

@Composable
private fun GramsField(label: Int, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    FoodiesTextField(
        value = value,
        onValueChange = onChange,
        label = stringResource(label),
        modifier = modifier,
        isNumeric = true,
        suffix = stringResource(R.string.unit_gram),
    )
}
