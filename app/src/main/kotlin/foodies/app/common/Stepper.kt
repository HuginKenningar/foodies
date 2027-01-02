package foodies.app.common

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.designsystem.component.FoodiesIconButton
import foodies.designsystem.icon.FoodiesIcon

@Composable
fun Stepper(text: String, lessLabel: String, moreLabel: String, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FoodiesIconButton(FoodiesIcon.REMOVE, lessLabel, { onChange(-1) })
        Text(text)
        FoodiesIconButton(FoodiesIcon.ADD, moreLabel, { onChange(1) })
    }
}

@Composable
fun ServingsStepper(servings: Int, onChange: (Int) -> Unit) = Stepper(
    text = pluralStringResource(R.plurals.servings, servings, servings),
    lessLabel = stringResource(R.string.fewer_servings),
    moreLabel = stringResource(R.string.more_servings),
    onChange = onChange,
)
