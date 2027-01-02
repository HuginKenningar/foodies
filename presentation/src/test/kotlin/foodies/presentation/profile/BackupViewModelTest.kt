package foodies.presentation.profile

import foodies.domain.backup.BackupRepository
import foodies.domain.backup.RestoreResult
import foodies.presentation.ViewModelTest
import foodies.presentation.sampleToday
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow

private class FakeBackupRepository : BackupRepository {
    override val lastBackup = MutableStateFlow<LocalDate?>(null)
    var result = RestoreResult.DONE
    var isDeleted = false
    val gate = CompletableDeferred<Unit>()

    override suspend fun export(output: OutputStream, today: LocalDate) {
        gate.await()
        output.write(1)
        lastBackup.value = today
    }

    override suspend fun restore(input: InputStream) = result

    override suspend fun deleteAll() {
        isDeleted = true
    }
}

class BackupViewModelTest : ViewModelTest() {
    private val backup = FakeBackupRepository()
    private val viewModel = BackupViewModel(backup, { sampleToday }, Dispatchers.Main)
    private val state get() = viewModel.state.value

    @Test
    fun `AC-44-5 saves a copy and keeps its date`() = observing(viewModel.state) {
        assertNull(state.lastBackup)
        assertEquals("foodies-$sampleToday.db", viewModel.fileName)
        val file = ByteArrayOutputStream()
        viewModel.export { file }
        assertTrue(state.isWorking)
        backup.gate.complete(Unit)
        assertEquals(BackupState(sampleToday, BackupMessage.SAVED), state)
        assertEquals(1, file.size())
        viewModel.export { throw IOException() }
        assertEquals(BackupMessage.NOT_SAVED, state.message)
    }

    @Test
    fun `AC-44-3 explains why a file cannot be restored`() = observing(viewModel.state) {
        val messages = RestoreResult.entries.map { result ->
            backup.result = result
            viewModel.restore { ByteArrayInputStream(ByteArray(0)) }
            state.message
        }
        assertEquals(listOf(BackupMessage.RESTORED, BackupMessage.DAMAGED, BackupMessage.NEWER), messages)
        viewModel.restore { throw IOException() }
        assertEquals(BackupMessage.DAMAGED, state.message)
    }

    @Test
    fun `AC-45-1 deletes all the data`() {
        viewModel.deleteAll()
        assertTrue(backup.isDeleted)
        assertEquals("foodies-${LocalDate.now()}.db", BackupViewModel(backup).fileName)
    }
}
