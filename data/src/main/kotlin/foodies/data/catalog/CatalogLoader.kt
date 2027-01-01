package foodies.data.catalog

import android.content.res.AssetManager
import foodies.data.database.FoodDao
import foodies.data.database.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CatalogLoader(private val assets: AssetManager, private val foodDao: FoodDao) {
    suspend fun loadIfNeeded(version: Long) = withContext(Dispatchers.IO) {
        if (foodDao.catalogVersion() != version) {
            foodDao.replaceCatalog(assets.readCatalogFoods().map { it.food.toEntity() }, version)
        }
    }
}

internal fun AssetManager.readCatalogFoods() = list(FOODS_FOLDER).orEmpty().flatMap { file ->
    parseCatalogFoods(open("$FOODS_FOLDER/$file").bufferedReader().use { it.readText() })
}

private const val FOODS_FOLDER = "foods"
