package foodies.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import foodies.designsystem.theme.CardShape
import foodies.designsystem.theme.FoodiesTheme
import foodies.designsystem.theme.cardFill

@Composable
fun FoodiesCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = FoodiesTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .cardFill(colors, CardShape)
            .border(1.dp, colors.cardBorder, CardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}
