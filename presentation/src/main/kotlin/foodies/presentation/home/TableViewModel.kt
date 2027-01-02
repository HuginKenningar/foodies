package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.FoodField
import foodies.domain.label.LabelReader
import foodies.domain.label.Photo
import foodies.domain.label.readNutritionTable
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TableStep {
    data class Aiming(val hasFailed: Boolean = false) : TableStep

    data object Reading : TableStep

    data class Done(val nutrients: Map<FoodField, Double>) : TableStep
}

class TableViewModel(private val reader: LabelReader) : ViewModel() {
    private val mutableStep = MutableStateFlow<TableStep?>(null)
    private var reading: Job = Job()

    val step: StateFlow<TableStep?> = mutableStep.asStateFlow()

    fun start() {
        mutableStep.value = TableStep.Aiming()
    }

    fun read(photo: Photo?) {
        mutableStep.value = TableStep.Reading
        reading = viewModelScope.launch {
            val nutrients = if (photo == null) null else readNutritionTable(reader.read(photo))
            mutableStep.value = if (nutrients == null) TableStep.Aiming(hasFailed = true) else TableStep.Done(nutrients)
        }
    }

    fun close() {
        reading.cancel()
        mutableStep.value = null
    }
}
