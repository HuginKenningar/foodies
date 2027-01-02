package foodies.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import foodies.designsystem.icon.FoodiesIcon
import foodies.designsystem.theme.ButtonShape
import foodies.designsystem.theme.FoodiesTheme
import foodies.designsystem.theme.primaryFill

enum class ButtonStyle { PRIMARY, SECONDARY, DANGER }

private val MinimumTouchHeight = 48.dp

@Composable
fun FoodiesButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.PRIMARY,
    enabled: Boolean = true,
) {
    val colors = FoodiesTheme.colors
    val content = when (style) {
        ButtonStyle.PRIMARY -> colors.onPrimary
        ButtonStyle.SECONDARY -> colors.primary
        ButtonStyle.DANGER -> colors.error
    }
    val isFilled = style == ButtonStyle.PRIMARY
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = MinimumTouchHeight)
            .then(if (isFilled && enabled) Modifier.primaryFill(colors, ButtonShape) else Modifier),
        enabled = enabled,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = content,
        ),
        border = if (isFilled) null else BorderStroke(1.dp, colors.cardBorder),
    ) {
        Text(text)
    }
}

@Composable
fun FoodiesIconButton(
    icon: FoodiesIcon,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Icon(painterResource(icon.drawable), contentDescription = label)
    }
}
