package foodies.domain.backup

import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

enum class RestoreResult { DONE, DAMAGED, NEWER }

interface BackupRepository {
    val lastBackup: Flow<LocalDate?>

    suspend fun export(output: OutputStream, today: LocalDate)

    suspend fun restore(input: InputStream): RestoreResult

    suspend fun deleteAll()
}
