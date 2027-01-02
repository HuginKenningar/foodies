package foodies.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.backup.BackupRepository
import foodies.domain.backup.RestoreResult
import foodies.presentation.common.toState
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class BackupMessage { SAVED, NOT_SAVED, RESTORED, DAMAGED, NEWER }

data class BackupState(
    val lastBackup: LocalDate? = null,
    val message: BackupMessage? = null,
    val isWorking: Boolean = false,
)

class BackupViewModel(
    private val backup: BackupRepository,
    private val today: () -> LocalDate = LocalDate::now,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val input = MutableStateFlow(BackupState())

    val fileName: String get() = "foodies-${today()}.db"

    val state: StateFlow<BackupState> =
        combine(input, backup.lastBackup) { input, last -> input.copy(lastBackup = last) }
            .toState(viewModelScope, BackupState())

    fun export(open: () -> OutputStream) = work(BackupMessage.NOT_SAVED) {
        backup.export(open(), today())
        BackupMessage.SAVED
    }

    fun restore(open: () -> InputStream) = work(BackupMessage.DAMAGED) {
        when (backup.restore(open())) {
            RestoreResult.DONE -> BackupMessage.RESTORED
            RestoreResult.NEWER -> BackupMessage.NEWER
            else -> BackupMessage.DAMAGED
        }
    }

    fun deleteAll() {
        viewModelScope.launch { backup.deleteAll() }
    }

    private fun work(failure: BackupMessage, action: suspend () -> BackupMessage) {
        input.value = BackupState(isWorking = true)
        viewModelScope.launch {
            val message = try {
                withContext(dispatcher) { action() }
            } catch (_: IOException) {
                failure
            }
            input.value = BackupState(message = message)
        }
    }
}
