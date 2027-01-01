package foodies.data

import android.content.Context
import foodies.data.catalog.CatalogLoader
import foodies.data.database.FoodiesDatabase
import foodies.data.database.RoomDiaryRepository
import foodies.data.database.RoomExerciseRepository
import foodies.data.database.RoomFoodRepository
import foodies.data.database.RoomGoalRepository
import foodies.data.database.RoomMenuRepository
import foodies.data.database.RoomProfileRepository
import foodies.data.database.RoomWeightRepository
import foodies.domain.diary.DiaryRepository
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.food.FoodRepository
import foodies.domain.goal.GoalRepository
import foodies.domain.menu.MenuRepository
import foodies.domain.profile.ProfileRepository
import foodies.domain.weight.WeightRepository

class DataContainer(private val context: Context) {
    private val database = FoodiesDatabase.open(context, "foodies.db")

    val foods: FoodRepository = RoomFoodRepository(database.foodDao())
    val menus: MenuRepository = RoomMenuRepository(database.menuDao(), foods)
    val diary: DiaryRepository = RoomDiaryRepository(database.diaryDao())
    val profile: ProfileRepository = RoomProfileRepository(database.profileDao())
    val goals: GoalRepository = RoomGoalRepository(database.profileDao())
    val weights: WeightRepository = RoomWeightRepository(database.weightDao())
    val exercises: ExerciseRepository = RoomExerciseRepository(database.exerciseDao())

    suspend fun loadCatalog() {
        val version = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        CatalogLoader(context.assets, database).loadIfNeeded(version)
    }
}
