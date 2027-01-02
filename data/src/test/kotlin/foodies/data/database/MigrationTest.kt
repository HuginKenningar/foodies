package foodies.data.database

import android.content.Context
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.household.PlannedDish
import foodies.domain.household.PlannedMeal
import foodies.domain.menu.MenuId
import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val FIRST_VERSION_WITH_PLANS = 5
private const val LAST_VERSION_WITH_LOCAL_IDS = 8
private val homeRows = listOf(
    "INSERT INTO pantry_item (id, foodId, amountMg, place) VALUES (1, 'rice', 1, 'PANTRY')",
    "INSERT INTO pantry_deduction (epochDay, meal, itemId, foodId, amountMg, place) VALUES (1, 'LUNCH', 1, 'rice', 1, 'PANTRY')",
    "INSERT INTO supply (id, name, section, stock) VALUES (1, 'Lejía', 'CLEANING', 'LOW'), (2, 'lejia', 'CLEANING', 'OUT')",
    "INSERT INTO shopping_note (id, name) VALUES (1, 'Leche'), (2, 'Pan')",
    "INSERT INTO shopping_purchase (id, name, foodId, pantryItemId) VALUES (1, 'Arroz', 'rice', 1)",
    "INSERT INTO shopping_purchase (id, name, supplyId, previousStock) VALUES (2, 'Lejía', 2, 'LOW')",
)

@RunWith(RobolectricTestRunner::class)
class MigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val schemas = File("schemas").walk().filter { it.extension == "json" }.sortedBy { it.version }.toList()

    private val File.version get() = nameWithoutExtension.toInt()

    @Test
    fun `AC-46-1 every previous version keeps its diary and its week`() = databaseTest {
        assertTrue(schemas.size > 1)
        schemas.forEach { schema ->
            val name = "version-${schema.version}.db"
            createOldDatabase(context.getDatabasePath(name), schema)
            val database = FoodiesDatabase.open(context, name)
            val entries = RoomDiaryRepository(database.diaryDao()).entriesOn(LocalDate.ofEpochDay(1)).first()
            assertEquals(listOf("Arroz"), entries.map { it.name }, schema.name)
            if (schema.version >= FIRST_VERSION_WITH_PLANS) {
                val plan = PlannedMeal(MealMoment(LocalDate.ofEpochDay(1), HomeMeal.LUNCH), listOf(PlannedDish(MenuId("rice"))), guests = 3)
                assertEquals(listOf(plan), RoomHouseholdRepository(database.householdDao()).plans.first(), schema.name)
            }
            if (schema.version == LAST_VERSION_WITH_LOCAL_IDS) checkSharedIds(database)
            database.close()
        }
    }

    private suspend fun checkSharedIds(database: FoodiesDatabase) {
        val dao = database.sharedDao()
        val item = dao.pantry().single()
        assertEquals(listOf(item.id), dao.deductions().map { it.itemId })
        assertEquals(listOf("Leche", "Pan"), dao.notes().sortedBy { it.id }.map { it.name })
        val soap = dao.supplies().single()
        assertEquals(supplyIdOf("lejia"), soap.id)
        val (food, supply) = dao.purchases().sortedBy { it.id }
        assertEquals(item.id, food.pantryItemId)
        assertEquals(soap.id, supply.supplyId)
        assertTrue(listOf(item.id, food.id).all { it > 1L shl 40 })
    }

    private fun createOldDatabase(file: File, schema: File) {
        file.parentFile?.mkdirs()
        val content = Json.parseToJsonElement(schema.readText()).jsonObject.getValue("database").jsonObject
        BundledSQLiteDriver().open(file.path).use { connection ->
            content.getValue("entities").jsonArray.forEach { connection.createTable(it.jsonObject) }
            content.getValue("setupQueries").jsonArray.forEach { connection.execSQL(it.jsonPrimitive.content) }
            connection.execSQL("PRAGMA user_version = ${schema.version}")
            connection.execSQL(
                "INSERT INTO diary_entry (epochDay, slot, foodId, name, amountMg, unit, milliKcal, proteinMg, " +
                    "carbsMg, fatMg, fiberMg) VALUES (1, 'LUNCH', 'rice', 'Arroz', 1, 'GRAM', 1, 1, 1, 1, 1)",
            )
            if (schema.version >= FIRST_VERSION_WITH_PLANS) {
                connection.execSQL("INSERT INTO planned_meal (epochDay, meal, menuId, guests, isCooked) VALUES (1, 'LUNCH', 'rice', 3, 0)")
            }
            if (schema.version == LAST_VERSION_WITH_LOCAL_IDS) homeRows.forEach { connection.execSQL(it) }
        }
    }

    private fun SQLiteConnection.createTable(entity: JsonObject) {
        val table = entity.getValue("tableName").jsonPrimitive.content
        val indices = entity["indices"]?.jsonArray.orEmpty().map { it.jsonObject }
        (listOf(entity) + indices).forEach {
            execSQL(it.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
        }
    }
}
