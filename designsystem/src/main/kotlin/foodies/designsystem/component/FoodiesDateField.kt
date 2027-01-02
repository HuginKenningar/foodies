package foodies.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import foodies.designsystem.theme.FoodiesTheme
import java.time.LocalDate

data class DateFieldTexts(val label: String, val confirm: String, val cancel: String, val error: String? = null)

@Composable
fun FoodiesDateField(
    value: String?,
    initial: LocalDate,
    range: ClosedRange<LocalDate>,
    texts: DateFieldTexts,
    onPick: (LocalDate) -> Unit,
) {
    var isPicking by rememberSaveable { mutableStateOf(false) }
    FoodiesButton(
        text = if (value == null) texts.label else "${texts.label}: $value",
        onClick = { isPicking = true },
        modifier = Modifier.fillMaxWidth(),
        style = ButtonStyle.SECONDARY,
    )
    texts.error?.let { Text(it, color = FoodiesTheme.colors.error) }
    if (isPicking) {
        FoodiesDatePicker(
            initial = initial,
            range = range,
            confirmLabel = texts.confirm,
            cancelLabel = texts.cancel,
            onPick = { date ->
                onPick(date)
                isPicking = false
            },
            onDismiss = { isPicking = false },
        )
    }
}
