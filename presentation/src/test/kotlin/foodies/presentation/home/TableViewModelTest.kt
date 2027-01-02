package foodies.presentation.home

import foodies.domain.food.FoodField
import foodies.domain.label.LabelReader
import foodies.domain.label.Photo
import foodies.domain.label.TextLine
import foodies.presentation.ViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.CompletableDeferred

class TableViewModelTest : ViewModelTest() {
    private val photo = Photo(1, 1, IntArray(1))
    private val table = listOf("Grasas 1 g", "Hidratos 2 g", "Proteínas 3 g")
        .mapIndexed { row, text -> TextLine(text, 0f, 100f, row * 30f, 20f) }
    private var answer = CompletableDeferred<List<TextLine>>()
    private val viewModel = TableViewModel(
        object : LabelReader {
            override suspend fun read(photo: Photo) = answer.await()
        },
    )
    private val step get() = viewModel.step.value

    @Test
    fun `AC-62-1 reads the values of the photo`() {
        assertNull(step)
        viewModel.start()
        assertEquals(TableStep.Aiming(), step)
        viewModel.read(photo)
        assertEquals(TableStep.Reading, step)
        answer.complete(table)
        val values = mapOf(FoodField.FAT to 1.0, FoodField.CARBS to 2.0, FoodField.PROTEIN to 3.0)
        assertEquals(TableStep.Done(values), step)
    }

    @Test
    fun `AC-62-4 lets the person repeat the photo`() {
        answer.complete(emptyList())
        viewModel.read(photo)
        assertEquals(TableStep.Aiming(hasFailed = true), step)
        viewModel.start()
        viewModel.read(null)
        assertEquals(TableStep.Aiming(hasFailed = true), step)
    }

    @Test
    fun `stops reading when the sheet is closed`() {
        viewModel.read(photo)
        viewModel.close()
        answer.complete(table)
        assertNull(step)
    }
}
