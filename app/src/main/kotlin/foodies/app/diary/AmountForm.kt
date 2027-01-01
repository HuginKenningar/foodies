package foodies.app.diary

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.kcalText
import foodies.app.common.macrosText
import foodies.app.common.symbol
import foodies.designsystem.component.FoodiesTextField
import foodies.designsystem.theme.FoodiesTheme
import foodies.presentation.diary.AmountEditor

fun pieceLabel(editor: AmountEditor): Int = if (editor.isMenu) R.string.portions else R.string.pieces

@Composable
fun AmountForm(editor: AmountEditor, onChange: (String) -> Unit) {
    val nutrition = editor.nutrition
    FoodiesTextField(
        value = editor.text,
        onValueChange = onChange,
        label = stringResource(R.string.amount),
        isNumeric = true,
        suffix = if (editor.inPieces) stringResource(pieceLabel(editor)) else editor.unit.symbol(),
        error = if (nutrition == null) stringResource(R.string.amount_error) else null,
    )
    if (nutrition != null) {
        Text(kcalText(nutrition.wholeKcal), style = MaterialTheme.typography.titleLarge)
        Text(
            text = macrosText(nutrition),
            style = MaterialTheme.typography.bodyMedium,
            color = FoodiesTheme.colors.textSecondary,
        )
    }
}
