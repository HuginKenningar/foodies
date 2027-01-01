package foodies.presentation.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.canRecordOn
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightHistory
import foodies.domain.weight.WeightRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeightState(
    val date: LocalDate? = null,
    val text: String = "",
    val history: WeightHistory = WeightHistory(),
    val asksConfirmation: Boolean = false,
) {
    val isSaved: Boolean get() = date?.let(history::on) != null
    val weight: Weight? get() = Weight.parse(text)
}

class WeightViewModel(
    private val weights: WeightRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    private val mutableState = MutableStateFlow(WeightState())

    val state: StateFlow<WeightState> = mutableState.asStateFlow()

    fun open(date: LocalDate) {
        viewModelScope.launch {
            val history = weights.history.first()
            mutableState.value = WeightState(date, history.on(date)?.weight?.toText().orEmpty(), history)
        }
    }

    fun close() {
        mutableState.value = WeightState()
    }

    fun change(text: String) = mutableState.update { it.copy(text = text, asksConfirmation = false) }

    fun save() {
        val state = mutableState.value
        val date = state.date ?: return
        val entry = WeightEntry(date, state.weight ?: return)
        when {
            !canRecordOn(date, today()) -> Unit
            !state.asksConfirmation && state.history.isSuspicious(entry) ->
                mutableState.update { it.copy(asksConfirmation = true) }
            else -> finishAfter { weights.save(entry) }
        }
    }

    fun delete() {
        val date = mutableState.value.date ?: return
        finishAfter { weights.delete(date) }
    }

    private fun finishAfter(action: suspend () -> Unit) {
        viewModelScope.launch { action() }
        close()
    }
}
