package foodies.data.backup

import androidx.room3.PooledConnection
import androidx.room3.executeSQL
import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import foodies.data.database.FoodiesDatabase
import java.io.File
import java.util.UUID

private const val SOURCE = "restored"
private const val TABLES =
    "SELECT name FROM main.sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'room_%'"

internal suspend fun FoodiesDatabase.replaceWith(file: File) {
    useWriterConnection { connection ->
        connection.executeSQL("ATTACH DATABASE '${file.path}' AS $SOURCE")
        try {
            connection.immediateTransaction {
                clear()
                tables().forEach { table ->
                    val columns = textsOf("SELECT name FROM pragma_table_info('$table')").joinToString { "`$it`" }
                    executeSQL("INSERT INTO main.`$table` ($columns) SELECT $columns FROM $SOURCE.`$table`")
                }
                executeSQL("DELETE FROM main.catalog_state")
                executeSQL("UPDATE main.family_group SET device = '${UUID.randomUUID()}'")
            }
        } finally {
            connection.executeSQL("DETACH DATABASE $SOURCE")
        }
    }
    invalidationTracker.refreshAsync()
}

internal suspend fun FoodiesDatabase.deleteEverything() {
    useWriterConnection { connection -> connection.immediateTransaction { clear() } }
    invalidationTracker.refreshAsync()
}

private suspend fun PooledConnection.clear() {
    executeSQL("PRAGMA defer_foreign_keys = ON")
    tables().forEach { executeSQL("DELETE FROM main.`$it`") }
}

private suspend fun PooledConnection.tables(): List<String> = textsOf(TABLES) - "android_metadata"

private suspend fun PooledConnection.textsOf(query: String): List<String> = usePrepared(query) { statement ->
    buildList { while (statement.step()) add(statement.getText(0)) }
}
