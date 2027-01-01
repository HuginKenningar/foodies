package foodies.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.FieldError
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodField
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.FoodRepository
import foodies.domain.food.MeasureUnit
import foodies.domain.food.StoragePlace
import foodies.domain.food.toDraft
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FoodEditorState(
    val draft: FoodDraft,
    val isNew: Boolean,
    val showsErrors: Boolean = false,
    val isDone: Boolean = false,
    val saved: Food? = null,
    val isUsedInMenu: Boolean = false,
    val isLoading: Boolean = false,
) {
    val errors: Map<FoodField, FieldError> get() = if (showsErrors) draft.errors() else emptyMap()
}

class FoodEditorViewModel(
    private val repository: FoodRepository,
    private val foodId: FoodId?,
    initial: FoodDraft = FoodDraft(),
    private val skipsNutrition: Boolean = false,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {
    private val mutableState =
        MutableStateFlow(
            FoodEditorState(
                draft = initial.copy(skipsNutrition = skipsNutrition),
                isNew = foodId == null,
                isLoading = foodId != null,
            ),
        )

    val state: StateFlow<FoodEditorState> = mutableState.asStateFlow()

    init {
        if (foodId != null) viewModelScope.launch { load(foodId) }
    }

    fun change(field: FoodField, text: String) = updateDraft { it.with(field, text) }

    fun chooseUnit(unit: MeasureUnit) = updateDraft { it.copy(unit = unit) }

    fun chooseOrigin(origin: FoodOrigin) = updateDraft { it.copy(origin = origin) }

    fun chooseCategory(category: FoodCategory) = updateDraft { it.copy(category = category) }

    fun choosePlace(place: StoragePlace) = updateDraft { it.copy(place = place) }

    fun save() {
        val food = mutableState.value.draft.toFood(foodId ?: FoodId(newId()))
        if (food == null) {
            mutableState.update { it.copy(showsErrors = true) }
            return
        }
        viewModelScope.launch {
            repository.saveCustom(food)
            mutableState.update { it.copy(isDone = true, saved = food) }
        }
    }

    fun delete() {
        if (foodId == null) return
        viewModelScope.launch {
            val isDeleted = repository.deleteCustom(foodId)
            mutableState.update { it.copy(isDone = isDeleted, isUsedInMenu = !isDeleted) }
        }
    }

    private suspend fun load(id: FoodId) {
        val food = repository.foods.first().first { it.id == id }
        mutableState.update { it.copy(draft = food.toDraft().copy(skipsNutrition = skipsNutrition), isLoading = false) }
    }

    private fun updateDraft(change: (FoodDraft) -> FoodDraft) =
        mutableState.update { it.copy(draft = change(it.draft)) }
}
