package foodies.data.database

import android.content.Context
import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [
        FoodEntity::class, FoodPriceEntity::class, CatalogStateEntity::class, DiaryEntryEntity::class,
        ProfileEntity::class, GoalEntity::class, WeightEntity::class,
        ExerciseEntity::class, ExerciseEntryEntity::class,
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class FoodiesDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao

    abstract fun diaryDao(): DiaryDao

    abstract fun profileDao(): ProfileDao

    abstract fun weightDao(): WeightDao

    abstract fun exerciseDao(): ExerciseDao

    companion object {
        fun open(context: Context, name: String): FoodiesDatabase =
            Room.databaseBuilder<FoodiesDatabase>(context, name)
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
    }
}
