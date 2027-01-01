package foodies.app.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet

@Composable
fun ConfirmSheet(
    title: String,
    consequence: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    action: String = stringResource(R.string.confirm),
) {
    FoodiesSheet(title, stringResource(R.string.close), onDismiss, scrolls = true) {
        Note(consequence)
        FoodiesButton(
            text = action,
            onClick = {
                onDismiss()
                onConfirm()
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
