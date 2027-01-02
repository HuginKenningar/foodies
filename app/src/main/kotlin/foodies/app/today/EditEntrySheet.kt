package foodies.app.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.diary.AmountForm
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet
import foodies.presentation.today.TodayState
import foodies.presentation.today.TodayViewModel

@Composable
fun EditEntrySheet(editing: TodayState.EditingEntry, viewModel: TodayViewModel) {
    FoodiesSheet(editing.entry.name, stringResource(R.string.close), viewModel::closeEditor) {
        AmountForm(editing.editor, viewModel::changeAmount)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FoodiesButton(
                text = stringResource(R.string.delete),
                onClick = viewModel::deleteEdited,
                modifier = Modifier.weight(1f),
                style = ButtonStyle.DANGER,
            )
            FoodiesButton(
                text = stringResource(R.string.save),
                onClick = viewModel::saveEdited,
                modifier = Modifier.weight(1f),
                enabled = editing.editor.amount != null,
            )
        }
    }
}
