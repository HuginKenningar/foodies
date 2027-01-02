package foodies.data.catalog

import android.content.res.AssetManager
import foodies.data.database.FoodiesDatabase
import foodies.data.database.MenuRow
import foodies.data.database.toEntity
import foodies.domain.exercise.Exercise
import foodies.domain.food.CatalogFood
import foodies.domain.supply.SupplySuggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CatalogLoader(private val assets: AssetManager, private val database: FoodiesDatabase) {
    suspend fun loadIfNeeded(version: Long) = withContext(Dispatchers.IO) {
        if (database.foodDao().catalogVersion() != version) {
            database.exerciseDao().upsert(assets.readCatalogExercises().map(Exercise::toEntity))
            database.menuDao().save(assets.readCatalogMenus())
            database.foodDao().replaceCatalog(assets.readCatalogFoods().map { it.food.toEntity() }, version)
        }
    }
}

internal fun AssetManager.readCatalogFoods(): List<CatalogFood> = readAll("foods", ::parseCatalogFoods)

internal fun AssetManager.readCatalogExercises(): List<Exercise> = readAll("exercises", ::parseCatalogExercises)

internal fun AssetManager.readCatalogMenus(): List<MenuRow> = readAll("menus", ::parseCatalogMenus)

internal fun AssetManager.readSupplySuggestions(): List<SupplySuggestion> = readAll("supplies", ::parseSupplySuggestions)

private fun <T> AssetManager.readAll(folder: String, parse: (String) -> List<T>): List<T> =
    list(folder).orEmpty().flatMap { file ->
        parse(open("$folder/$file").bufferedReader().use { it.readText() })
    }
