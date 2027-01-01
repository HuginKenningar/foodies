package foodies.data

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.test.Test
import kotlin.test.assertEquals

class DataModuleTest {
    @Test
    fun `bundled SQLite runs on the development machine`() {
        val connection = BundledSQLiteDriver().open(":memory:")
        val statement = connection.prepare("SELECT 2 + 3")
        statement.step()
        assertEquals(5, statement.getLong(0))
        statement.close()
        connection.close()
    }
}
