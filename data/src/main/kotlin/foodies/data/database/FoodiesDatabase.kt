package foodies.data.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [FoodEntity::class, FoodPriceEntity::class, CatalogStateEntity::class, DiaryEntryEntity::class],
    version = 1,
)
abstract class FoodiesDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao

    abstract fun diaryDao(): DiaryDao

    companion object {
        fun open(context: Context, name: String): FoodiesDatabase =
            Room.databaseBuilder<FoodiesDatabase>(context, name)
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
    }
}
