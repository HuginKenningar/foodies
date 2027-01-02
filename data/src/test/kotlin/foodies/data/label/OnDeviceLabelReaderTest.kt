package foodies.data.label

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.core.app.ApplicationProvider
import foodies.domain.food.FoodField
import foodies.domain.label.Photo
import foodies.domain.label.readNutritionTable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

private val table = listOf(
    listOf("", "100 g", "30 g"),
    listOf("Valor energético", "352 kcal", "106 kcal"),
    listOf("Grasas", "31 g", "9,3 g"),
    listOf("de las cuales saturadas", "4,6 g", "1,4 g"),
    listOf("Hidratos de carbono", "0,8 g", "<0,5 g"),
    listOf("Proteínas", "18 g", "5,4 g"),
)
private val columns = listOf(80f, 620f, 860f)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OnDeviceLabelReaderTest {
    private val reader = OnDeviceLabelReader(ApplicationProvider.getApplicationContext<Context>().assets)

    private fun photo(tilt: Float = 0f, hasTable: Boolean = true): Photo {
        val bitmap = Bitmap.createBitmap(1100, 640, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap).apply {
            drawColor(Color.WHITE)
            rotate(tilt, 550f, 320f)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 40f }
        if (hasTable) {
            table.forEachIndexed { row, cells ->
                cells.forEachIndexed { index, cell -> canvas.drawText(cell, columns[index], 120f + 80 * row, paint) }
            }
        }
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return Photo(bitmap.width, bitmap.height, pixels)
    }

    private val expected =
        mapOf(FoodField.FAT to 31.0, FoodField.CARBS to 0.8, FoodField.PROTEIN to 18.0, FoodField.KCAL to 352.0)

    @Test
    fun `AC-62-1 reads the table of a photo`() = runTest {
        assertEquals(expected, readNutritionTable(reader.read(photo())))
    }

    @Test
    fun `AC-62-1 reads the table of a tilted photo`() = runTest {
        assertEquals(expected, readNutritionTable(reader.read(photo(tilt = 6f))))
    }

    @Test
    fun `AC-62-4 finds nothing in an empty photo`() = runTest {
        assertEquals(emptyList(), reader.read(photo(hasTable = false)))
    }
}
