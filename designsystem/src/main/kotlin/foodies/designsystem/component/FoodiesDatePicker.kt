package foodies.designsystem.component

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.getSelectedDate
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodiesDatePicker(
    initial: LocalDate,
    range: ClosedRange<LocalDate>,
    confirmLabel: String,
    cancelLabel: String,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDate = initial,
        yearRange = range.start.year..range.endInclusive.year,
        selectableDates = DatesIn(range),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.getSelectedDate()?.let(onPick) }) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
    ) {
        DatePicker(state)
    }
}

private fun LocalDate.toUtcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

@OptIn(ExperimentalMaterial3Api::class)
private class DatesIn(private val range: ClosedRange<LocalDate>) : SelectableDates {
    private val millis = range.start.toUtcMillis()..range.endInclusive.toUtcMillis()

    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis in millis

    override fun isSelectableYear(year: Int) = year in range.start.year..range.endInclusive.year
}
