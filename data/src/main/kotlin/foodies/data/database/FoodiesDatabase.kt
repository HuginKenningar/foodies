package foodies.data.database

import android.content.Context
import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

internal const val DATABASE_VERSION = 9

@Database(
    entities = [
        FoodEntity::class, FoodPriceEntity::class, CatalogStateEntity::class, DiaryEntryEntity::class,
        ProfileEntity::class, GoalEntity::class, WeightEntity::class,
        ExerciseEntity::class, ExerciseEntryEntity::class,
        MenuEntity::class, MenuIngredientEntity::class, CompleteDayEntity::class,
        MemberEntity::class, AttendanceEntity::class, PlannedMealEntity::class, FamilyGroupEntity::class,
        SyncPeerEntity::class, PantryItemEntity::class, PantryDeductionEntity::class, ScannedProductEntity::class,
        BackupStateEntity::class, SupplyEntity::class,
        ShoppingFoodEntity::class, ShoppingNoteEntity::class, ShoppingPurchaseEntity::class,
        SharedRecordEntity::class,
    ],
    version = DATABASE_VERSION,
    autoMigrations = [
        AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5), AutoMigration(from = 5, to = 6), AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8), AutoMigration(from = 8, to = 9, spec = SharedIds::class),
    ],
)
abstract class FoodiesDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao

    abstract fun diaryDao(): DiaryDao

    abstract fun profileDao(): ProfileDao

    abstract fun weightDao(): WeightDao

    abstract fun exerciseDao(): ExerciseDao

    abstract fun menuDao(): MenuDao

    abstract fun householdDao(): HouseholdDao

    abstract fun familyLinkDao(): FamilyLinkDao

    abstract fun pantryDao(): PantryDao

    abstract fun productDao(): ProductDao

    abstract fun supplyDao(): SupplyDao

    abstract fun shoppingDao(): ShoppingDao

    abstract fun sharedDao(): SharedDao

    abstract fun backupDao(): BackupDao

    companion object {
        fun open(context: Context, name: String): FoodiesDatabase =
            Room.databaseBuilder<FoodiesDatabase>(context, name)
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
    }
}
