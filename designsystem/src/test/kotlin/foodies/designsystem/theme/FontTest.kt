package foodies.designsystem.theme

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import foodies.designsystem.R
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FontTest {
    private val resources = ApplicationProvider.getApplicationContext<Context>().resources
    private val fonts = mapOf(
        R.font.plus_jakarta_sans_regular to 400,
        R.font.plus_jakarta_sans_semibold to 600,
        R.font.plus_jakarta_sans_bold to 700,
    )

    @Test
    fun `AC-49-1 each weight has its own font file`() {
        fonts.forEach { (font, weight) ->
            assertEquals(weight, resources.getFont(font).weight)
            val bytes = resources.openRawResource(font).use { it.readBytes() }
            assertFalse("fvar" in String(bytes, 0, 1_000, Charsets.ISO_8859_1))
        }
    }
}
