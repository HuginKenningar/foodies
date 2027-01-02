package foodies.designsystem.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import foodies.designsystem.theme.DefaultShape
import foodies.designsystem.theme.FoodiesTheme
import foodies.designsystem.theme.primaryFill

@Composable
fun FoodiesChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = FoodiesTheme.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (selected) Modifier.primaryFill(colors, DefaultShape) else Modifier),
        shape = DefaultShape,
        colors = FilterChipDefaults.filterChipColors(
            labelColor = colors.text,
            selectedContainerColor = Color.Transparent,
            selectedLabelColor = colors.onPrimary,
        ),
    )
}
