package foodies.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val MINIMUM_CONTRAST = 4.5
private const val SHEEN_AT_TEXT = 0.83f

@RunWith(RobolectricTestRunner::class)
class PaletteContrastTest {
    private fun contrast(one: Color, other: Color): Double {
        val (dark, light) = listOf(one.luminance(), other.luminance()).sorted()
        return (light + 0.05) / (dark + 0.05)
    }

    private fun surfaces(palette: Palette) = with(palette) {
        val bases = listOf(
            background,
            halo.compositeOver(background),
            accentHalo.compositeOver(background),
            secondaryHalo.compositeOver(background),
        )
        val cards = bases.map(card::compositeOver)
        val shiningCard = sheen.copy(alpha = sheen.alpha * SHEEN_AT_TEXT).compositeOver(card.compositeOver(secondaryHalo.compositeOver(background)))
        bases + cards + shiningCard + sheet
    }

    private fun foregrounds(palette: Palette) = with(palette) {
        listOf(text, textSecondary, primary, secondary, accent, success, warning, error)
    }

    @Test
    fun `AC-49-1 every text color is readable on every surface`() {
        for (palette in listOf(DarkPalette, LightPalette)) {
            for (surface in surfaces(palette)) {
                for (color in foregrounds(palette)) {
                    val contrast = contrast(color, surface)
                    assertTrue(contrast >= MINIMUM_CONTRAST, "$color on $surface is $contrast")
                }
            }
            for (fill in listOf(palette.primary, palette.secondary)) {
                val shining = palette.shine.copy(alpha = palette.shine.alpha / 2).compositeOver(fill)
                assertTrue(contrast(palette.onPrimary, fill) >= MINIMUM_CONTRAST)
                assertTrue(contrast(palette.onPrimary, shining) >= MINIMUM_CONTRAST, "$fill")
            }
        }
    }
}
