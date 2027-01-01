package foodies.app.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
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
fun DeleteFoodButton(name: String, onDelete: () -> Unit) {
    var isConfirming by rememberSaveable { mutableStateOf(false) }
    FoodiesButton(
        text = stringResource(R.string.delete_food),
        onClick = { isConfirming = true },
        modifier = Modifier.fillMaxWidth(),
        style = ButtonStyle.DANGER,
    )
    if (isConfirming) {
        FoodiesSheet(
            title = stringResource(R.string.delete_food_question, name),
            closeLabel = stringResource(R.string.close),
            onDismiss = { isConfirming = false },
        ) {
            Text(stringResource(R.string.delete_food_consequence))
            FoodiesButton(
                text = stringResource(R.string.delete),
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.DANGER,
            )
        }
    }
}
