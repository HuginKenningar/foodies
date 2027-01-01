package foodies.app.weight

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import foodies.app.R
import foodies.app.common.ErrorNote
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.presentation.weight.WeightState
import foodies.presentation.weight.WeightViewModel

@Composable
fun WeightSheet(viewModel: WeightViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.date == null) return
    FoodiesSheet(stringResource(R.string.record_weight), stringResource(R.string.close), viewModel::close) {
        WeightField(state, viewModel::change)
        if (state.asksConfirmation) ErrorNote(stringResource(R.string.weight_confirmation))
        FoodiesButton(
            text = stringResource(if (state.asksConfirmation) R.string.save_anyway else R.string.save),
            onClick = viewModel::save,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.weight != null,
        )
        if (state.isSaved) {
            FoodiesButton(
                text = stringResource(R.string.delete),
                onClick = viewModel::delete,
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.DANGER,
            )
        }
    }
}

@Composable
private fun WeightField(state: WeightState, onChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    FoodiesTextField(
        value = state.text,
        onValueChange = onChange,
        label = stringResource(R.string.weight),
        modifier = Modifier.focusRequester(focus),
        isNumeric = true,
        suffix = stringResource(R.string.unit_kilo),
        error = if (state.text.isNotEmpty() && state.weight == null) stringResource(R.string.weight_error) else null,
    )
}
