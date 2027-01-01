package foodies.data.backup

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import foodies.data.database.DATABASE_VERSION
import foodies.domain.backup.RestoreResult
import java.io.File
import java.time.LocalDate

internal fun prepareForExport(file: File, today: LocalDate) = open(file) { connection ->
    connection.execSQL("UPDATE family_group SET sealedCode = NULL")
    connection.execSQL("DELETE FROM sync_peer")
    connection.execSQL("INSERT OR REPLACE INTO backup_state (id, epochDay) VALUES (0, ${today.toEpochDay()})")
    connection.execSQL("VACUUM")
}

internal fun inspect(file: File): RestoreResult = try {
    open(file) { connection ->
        when {
            connection.firstText("PRAGMA user_version").toInt() > DATABASE_VERSION -> RestoreResult.NEWER
            connection.firstText("PRAGMA quick_check") != "ok" -> RestoreResult.DAMAGED
            connection.firstText("SELECT COUNT(*) FROM sqlite_master WHERE name = 'diary_entry'") == "0" ->
                RestoreResult.DAMAGED
            else -> RestoreResult.DONE
        }
    }
} catch (_: SQLiteException) {
    RestoreResult.DAMAGED
}

private fun <T> open(file: File, use: (SQLiteConnection) -> T): T = BundledSQLiteDriver().open(file.path).use(use)

private fun SQLiteConnection.firstText(query: String): String = prepare(query).use { statement ->
    statement.step()
    statement.getText(0)
}
