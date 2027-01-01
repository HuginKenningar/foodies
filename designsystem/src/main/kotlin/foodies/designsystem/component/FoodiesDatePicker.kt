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
    latest: LocalDate,
    confirmLabel: String,
    cancelLabel: String,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDate = initial,
        yearRange = FIRST_YEAR..latest.year,
        selectableDates = DatesUntil(latest),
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

private const val FIRST_YEAR = 2020

@OptIn(ExperimentalMaterial3Api::class)
private class DatesUntil(private val latest: LocalDate) : SelectableDates {
    private val latestMillis = latest.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= latestMillis

    override fun isSelectableYear(year: Int) = year <= latest.year
}
