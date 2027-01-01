package foodies.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val ButtonShape = RoundedCornerShape(10.dp)
val CardShape = RoundedCornerShape(16.dp)
val DefaultShape = RoundedCornerShape(8.dp)

internal val foodiesShapes = Shapes(
    extraSmall = DefaultShape,
    small = DefaultShape,
    medium = CardShape,
    large = CardShape,
    extraLarge = CardShape,
)
