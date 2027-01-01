package foodies.data.backup

import android.content.Context
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import foodies.data.DataContainer
import foodies.data.database.FamilyGroupEntity
import foodies.data.database.FoodiesDatabase
import foodies.data.database.databaseTest
import foodies.domain.backup.RestoreResult
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.food.Price
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.profile.AppMode
import foodies.domain.profile.Profile
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DatabaseBackupTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val container = DataContainer(context)
    private val today = LocalDate.of(2026, 3, 2)
    private val profile = Profile(AppMode.MEALS)
    private val rice = FoodId("arroz-largo")

    private suspend fun food(id: FoodId): Food? = container.foods.foods.first().find { it.id == id }

    private suspend fun fill() {
        container.loadCatalog()
        container.profile.save(profile)
        container.weights.save(WeightEntry(today, Weight(70_000)))
        container.household.change { it.save(Member(MemberId("ana"), "Ana")) }
        container.foods.saveCustom(checkNotNull(food(rice)).copy(id = FoodId("own"), name = "Mine"))
        container.foods.changePrice(rice, Price(999))
    }

    private suspend fun export() = ByteArrayOutputStream().also { container.backup.export(it, today) }.toByteArray()

    private suspend fun restore(file: ByteArray) = container.backup.restore(file.inputStream())

    private suspend fun snapshot() = listOf(
        container.profile.profile.first(),
        container.weights.history.first(),
        container.household.household.first().members,
        container.foods.foods.first().toSet(),
        container.menus.menus.first().toSet(),
        container.exercises.exercises.first().toSet(),
        container.backup.lastBackup.first(),
    )

    private fun edited(file: ByteArray, sql: String): ByteArray {
        val copy = File(context.cacheDir, "edited.db").apply { writeBytes(file) }
        BundledSQLiteDriver().open(copy.path).use { it.execSQL(sql) }
        return copy.readBytes()
    }

    @Test
    fun `AC-44-1 AC-44-5 AC-45-1 restores everything after deleting it`() = databaseTest {
        fill()
        assertNull(container.backup.lastBackup.first())
        val file = export()
        val before = snapshot()
        val device = container.household.household.first().device
        assertEquals(today, container.backup.lastBackup.first())
        container.backup.deleteAll()
        assertNull(container.profile.profile.first())
        assertNull(container.backup.lastBackup.first())
        assertNull(food(FoodId("own")))
        assertNotEquals(Price(999), checkNotNull(food(rice)).price)
        assertEquals(RestoreResult.DONE, restore(file))
        assertEquals(before, snapshot())
        assertNotEquals(device, container.household.household.first().device)
        assertFalse(File(context.cacheDir, "backup").exists())
    }

    @Test
    fun `AC-44-3 rejects damaged and newer files without touching the data`() = databaseTest {
        fill()
        val file = export()
        val before = snapshot()
        assertEquals(RestoreResult.DAMAGED, restore("not a copy".toByteArray()))
        assertEquals(RestoreResult.DAMAGED, restore(ByteArray(0)))
        assertEquals(RestoreResult.DAMAGED, restore(file.copyOf(file.size / 2)))
        assertEquals(RestoreResult.DAMAGED, restore(edited(file, "DROP TABLE diary_entry")))
        assertEquals(RestoreResult.DAMAGED, restore(edited(file, "UPDATE room_master_table SET identity_hash = 'x'")))
        assertEquals(RestoreResult.NEWER, restore(edited(file, "PRAGMA user_version = 99")))
        assertEquals(before, snapshot())
    }

    @Test
    fun `AC-44-1 leaves the family code out of the file`() = databaseTest {
        fill()
        val name = "family.db"
        val database = FoodiesDatabase.open(context, name)
        database.householdDao().createGroup(FamilyGroupEntity(0, "one", "secret-sealed-code"))
        val output = ByteArrayOutputStream()
        DatabaseBackup(context, database) {}.export(output, today)
        database.close()
        assertTrue(output.size() > 0)
        assertFalse("secret-sealed-code" in output.toByteArray().decodeToString())
    }
}
