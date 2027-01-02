package foodies.data.database

import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import foodies.domain.food.normalizeForSearch
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

private const val RANDOM_BITS = 20
private val lastId = AtomicLong()

internal fun newId(): Long {
    val candidate = (System.currentTimeMillis() shl RANDOM_BITS) + Random.nextLong(1L shl RANDOM_BITS)
    return lastId.updateAndGet { maxOf(it + 1, candidate) }
}

internal fun supplyIdOf(name: String): Long {
    val digest = MessageDigest.getInstance("SHA-256").digest(normalizeForSearch(name).encodeToByteArray())
    return ByteBuffer.wrap(digest).long and Long.MAX_VALUE
}

class SharedIds : AutoMigrationSpec {
    override suspend fun onPostMigrate(connection: SQLiteConnection) {
        val offset = newId()
        connection.execSQL("UPDATE pantry_item SET id = id + $offset")
        connection.execSQL("UPDATE pantry_deduction SET itemId = itemId + $offset")
        connection.execSQL("UPDATE shopping_note SET id = id + $offset")
        connection.execSQL("UPDATE shopping_purchase SET id = id + $offset, pantryItemId = pantryItemId + $offset")
        connection.supplyNames().forEach { (id, name) ->
            val newId = supplyIdOf(name)
            connection.execSQL("UPDATE OR REPLACE supply SET id = $newId WHERE id = $id")
            connection.execSQL("UPDATE shopping_purchase SET supplyId = $newId WHERE supplyId = $id")
        }
    }

    private fun SQLiteConnection.supplyNames(): List<Pair<Long, String>> =
        prepare("SELECT id, name FROM supply").use { statement ->
            buildList { while (statement.step()) add(statement.getLong(0) to statement.getText(1)) }
        }
}
