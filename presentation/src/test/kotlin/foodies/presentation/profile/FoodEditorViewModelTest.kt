package foodies.presentation.profile

import foodies.domain.food.FieldError
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodField
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.StoragePlace
import foodies.presentation.FakeFoodRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FoodEditorViewModelTest : ViewModelTest() {
    private val own = food("own", "Pan de casa", source = null)
    private val repository = FakeFoodRepository(own)
    private val creator = FoodEditorViewModel(repository, foodId = null, initial = FoodDraft().with(FoodField.NAME, "Quinoto")) { "new" }
    private val editor by lazy { FoodEditorViewModel(repository, own.id) }

    @Test
    fun `AC-15-3 creates a food with the searched name`() {
        mapOf(FoodField.KCAL to "120", FoodField.PROTEIN to "4", FoodField.CARBS to "20", FoodField.FAT to "2")
            .forEach { (field, text) -> creator.change(field, text) }
        creator.chooseUnit(MeasureUnit.MILLILITER)
        creator.chooseOrigin(FoodOrigin.ANIMAL)
        creator.chooseCategory(FoodCategory.DRINK)
        creator.choosePlace(StoragePlace.FRIDGE)
        creator.save()
        val saved = repository.stored.last()
        assertEquals(listOf("new", "Quinoto"), listOf(saved.id.value, saved.name))
        assertEquals(listOf(MeasureUnit.MILLILITER, FoodOrigin.ANIMAL, FoodCategory.DRINK), listOf(saved.unit, saved.origin, saved.category))
        assertEquals(StoragePlace.FRIDGE, saved.place)
        assertTrue(creator.state.value.isDone)
    }

    @Test
    fun `AC-28-1 shows the missing fields only after saving`() {
        assertTrue(creator.state.value.errors.isEmpty())
        creator.save()
        assertEquals(FieldError.REQUIRED, creator.state.value.errors[FoodField.KCAL])
        assertFalse(creator.state.value.isDone)
        assertEquals(listOf(own), repository.stored)
    }

    @Test
    fun `edits an own food`() {
        assertEquals("Pan de casa", editor.state.value.draft.text(FoodField.NAME))
        assertFalse(editor.state.value.isNew)
        editor.change(FoodField.NAME, "Pan integral")
        editor.save()
        assertEquals(listOf(own.copy(name = "Pan integral")), repository.stored)
    }

    @Test
    fun `deletes an own food and ignores a new one`() {
        creator.delete()
        assertTrue(creator.state.value.isNew)
        assertFalse(creator.state.value.isDone)
        editor.delete()
        assertTrue(repository.stored.isEmpty())
        assertTrue(editor.state.value.isDone)
    }

    @Test
    fun `keeps an own food while a menu uses it`() {
        repository.usedInMenus = repository.stored.map { it.id }.toSet()
        editor.delete()
        assertTrue(editor.state.value.isUsedInMenu)
        assertFalse(editor.state.value.isDone)
    }

    @Test
    fun `new foods get different ids`() {
        val ids = List(2) {
            FoodEditorViewModel(repository, foodId = null, initial = FoodDraft().with(FoodField.NAME, "$it")).apply {
                listOf(FoodField.KCAL, FoodField.PROTEIN, FoodField.CARBS, FoodField.FAT).forEach { change(it, "1") }
                save()
            }
            repository.stored.last().id
        }
        assertEquals(2, ids.toSet().minus(FoodId("")).size)
    }
}
