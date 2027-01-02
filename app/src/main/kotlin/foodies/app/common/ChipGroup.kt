package foodies.app.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.theme.FoodiesTheme

@Composable
fun <T> ChipGroup(
    options: List<T>,
    selected: T?,
    labelOf: (T) -> Int,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) = MultiChipGroup(options, setOfNotNull(selected), labelOf, onSelect, modifier, title)

@Composable
fun <T> MultiChipGroup(
    options: List<T>,
    selected: Set<T>,
    labelOf: (T) -> Int,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        title?.let {
            Text(it, style = MaterialTheme.typography.labelLarge, color = FoodiesTheme.colors.textSecondary)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                FoodiesChip(stringResource(labelOf(option)), option in selected, { onSelect(option) })
            }
        }
    }
}
