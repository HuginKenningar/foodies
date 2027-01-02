package foodies.data

import android.content.Context
import foodies.data.backup.DatabaseBackup
import foodies.data.catalog.CatalogLoader
import foodies.data.catalog.readSupplySuggestions
import foodies.data.database.FoodiesDatabase
import foodies.data.database.RoomDiaryRepository
import foodies.data.database.RoomExerciseRepository
import foodies.data.database.RoomFamilyLinkRepository
import foodies.data.database.RoomFoodRepository
import foodies.data.database.RoomGoalRepository
import foodies.data.database.RoomHouseholdRepository
import foodies.data.database.RoomMenuRepository
import foodies.data.database.RoomPantryRepository
import foodies.data.database.RoomProductRepository
import foodies.data.database.RoomProfileRepository
import foodies.data.database.RoomShoppingRepository
import foodies.data.database.RoomSupplyRepository
import foodies.data.database.RoomWeightRepository
import foodies.data.label.OnDeviceLabelReader
import foodies.data.products.OpenFoodFacts
import foodies.data.shared.RoomSharedRepository
import foodies.data.sync.CodeVault
import foodies.data.sync.NsdPeerFinder
import foodies.data.sync.WifiFamilySync
import foodies.domain.backup.BackupRepository
import foodies.domain.diary.DiaryRepository
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.food.FoodRepository
import foodies.domain.goal.GoalRepository
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.FamilySync
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.SharedRepository
import foodies.domain.label.LabelReader
import foodies.domain.menu.MenuRepository
import foodies.domain.pantry.PantryRepository
import foodies.domain.product.ProductCatalog
import foodies.domain.product.ProductRepository
import foodies.domain.profile.ProfileRepository
import foodies.domain.shopping.ShoppingRepository
import foodies.domain.supply.SupplyRepository
import foodies.domain.weight.WeightRepository

class DataContainer(context: Context) {
    private val assets = context.assets
    private val installedAt = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
    private val database = FoodiesDatabase.open(context, "foodies.db")

    val foods: FoodRepository = RoomFoodRepository(database.foodDao())
    val menus: MenuRepository = RoomMenuRepository(database.menuDao(), foods)
    val diary: DiaryRepository = RoomDiaryRepository(database.diaryDao())
    val profile: ProfileRepository = RoomProfileRepository(database.profileDao())
    val goals: GoalRepository = RoomGoalRepository(database.profileDao())
    val weights: WeightRepository = RoomWeightRepository(database.weightDao())
    val exercises: ExerciseRepository = RoomExerciseRepository(database.exerciseDao())
    val household: HouseholdRepository = RoomHouseholdRepository(database.householdDao())
    val pantry: PantryRepository = RoomPantryRepository(database.pantryDao(), foods)
    val supplies: SupplyRepository = RoomSupplyRepository(database.supplyDao(), assets::readSupplySuggestions)
    val shopping: ShoppingRepository = RoomShoppingRepository(database.shoppingDao(), foods)
    val products: ProductRepository = RoomProductRepository(database.productDao(), foods)
    val productCatalog: ProductCatalog = OpenFoodFacts()
    val labelReader: LabelReader = OnDeviceLabelReader(assets)
    private val shared: SharedRepository = RoomSharedRepository(database, household)
    val family: FamilyLinkRepository = RoomFamilyLinkRepository(database.familyLinkDao(), household, CodeVault())
    val sync: FamilySync = WifiFamilySync(family, household, shared, NsdPeerFinder(context))

    val backup: BackupRepository = DatabaseBackup(context, database, ::loadCatalog)

    suspend fun loadCatalog() {
        CatalogLoader(assets, database).loadIfNeeded(installedAt)
    }
}
