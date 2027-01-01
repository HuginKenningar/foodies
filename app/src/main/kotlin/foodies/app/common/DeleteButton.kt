package foodies.app.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet

@Composable
fun DeleteButton(label: String, name: String, consequence: String, onDelete: () -> Unit) {
    var isConfirming by rememberSaveable { mutableStateOf(false) }
    FoodiesButton(
        text = label,
        onClick = { isConfirming = true },
        modifier = Modifier.fillMaxWidth(),
        style = ButtonStyle.DANGER,
    )
    if (isConfirming) {
        FoodiesSheet(
            title = stringResource(R.string.delete_question, name),
            closeLabel = stringResource(R.string.close),
            onDismiss = { isConfirming = false },
        ) {
            Note(consequence)
            FoodiesButton(
                text = stringResource(R.string.delete),
                onClick = {
                    isConfirming = false
                    onDelete()
                },
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.DANGER,
            )
        }
    }
}
