package foodies.data

import android.content.Context
import foodies.data.catalog.CatalogLoader
import foodies.data.database.FoodiesDatabase
import foodies.data.database.RoomDiaryRepository
import foodies.data.database.RoomFoodRepository
import foodies.domain.diary.DiaryRepository
import foodies.domain.food.FoodRepository

class DataContainer(private val context: Context) {
    private val database = FoodiesDatabase.open(context, "foodies.db")

    val foods: FoodRepository = RoomFoodRepository(database.foodDao())
    val diary: DiaryRepository = RoomDiaryRepository(database.diaryDao())

    suspend fun loadCatalog() {
        val version = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        CatalogLoader(context.assets, database.foodDao()).loadIfNeeded(version)
    }
}
