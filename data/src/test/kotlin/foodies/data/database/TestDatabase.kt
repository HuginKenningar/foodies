package foodies.data.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource

class TestDatabase : ExternalResource() {
    val context: Context = ApplicationProvider.getApplicationContext()
    val database = Room.inMemoryDatabaseBuilder<FoodiesDatabase>(context)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    override fun after() = database.close()
}

fun databaseTest(block: suspend () -> Unit) = runBlocking { block() }
