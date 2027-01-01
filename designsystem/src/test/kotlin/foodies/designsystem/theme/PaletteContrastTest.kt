package foodies.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val MINIMUM_CONTRAST = 4.5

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
            accentHalo.compositeOver(halo.compositeOver(background)),
        )
        bases + bases.map(card::compositeOver) + sheet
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
            assertTrue(contrast(palette.onPrimary, palette.primary) >= MINIMUM_CONTRAST)
        }
    }
}
