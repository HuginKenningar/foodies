package foodies.data.backup

import android.content.Context
import androidx.room3.executeSQL
import androidx.room3.useReaderConnection
import androidx.room3.useWriterConnection
import androidx.sqlite.SQLiteException
import foodies.data.database.BackupStateEntity
import foodies.data.database.FoodiesDatabase
import foodies.domain.backup.BackupRepository
import foodies.domain.backup.RestoreResult
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DatabaseBackup(
    private val context: Context,
    private val database: FoodiesDatabase,
    private val loadCatalog: suspend () -> Unit,
) : BackupRepository {
    override val lastBackup: Flow<LocalDate?> =
        database.backupDao().observeLast().map { day -> day?.let(LocalDate::ofEpochDay) }

    override suspend fun export(output: OutputStream, today: LocalDate) = withTemporaryFile { file ->
        database.useWriterConnection { it.executeSQL("VACUUM INTO '${file.path}'") }
        prepareForExport(file, today)
        output.use { target -> file.inputStream().use { it.copyTo(target) } }
        database.backupDao().save(BackupStateEntity(id = 0, epochDay = today.toEpochDay()))
    }

    override suspend fun restore(input: InputStream): RestoreResult = withTemporaryFile { file ->
        input.use { source -> file.outputStream().use { source.copyTo(it) } }
        val result = inspect(file)
        if (result == RestoreResult.DONE) restoreFrom(file) else result
    }

    override suspend fun deleteAll() {
        database.deleteEverything()
        loadCatalog()
    }

    private suspend fun restoreFrom(file: File): RestoreResult = try {
        migrate(file)
        database.replaceWith(file)
        loadCatalog()
        RestoreResult.DONE
    } catch (_: IllegalStateException) {
        RestoreResult.DAMAGED
    } catch (_: SQLiteException) {
        RestoreResult.DAMAGED
    }

    private suspend fun migrate(file: File) {
        val old = FoodiesDatabase.open(context, file.path)
        try {
            old.useReaderConnection { it.executeSQL("SELECT 1") }
        } finally {
            old.close()
        }
    }

    private suspend fun <T> withTemporaryFile(use: suspend (File) -> T): T = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, "backup").apply { deleteRecursively() }
        folder.mkdirs()
        try {
            use(File(folder, "foodies.db"))
        } finally {
            folder.deleteRecursively()
        }
    }
}
