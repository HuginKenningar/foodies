package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert

@Entity(tableName = "scanned_product")
data class ScannedProductEntity(
    @PrimaryKey val barcode: String,
    val foodId: String,
    val packMg: Long,
    @Embedded val label: LabelColumns?,
)

@Dao
interface ProductDao {
    @Query("SELECT * FROM scanned_product WHERE barcode = :barcode")
    suspend fun find(barcode: String): ScannedProductEntity?

    @Query(
        "UPDATE scanned_product SET label_milliKcal = :milliKcal, label_proteinMg = :proteinMg, label_carbsMg = :carbsMg, " +
            "label_fatMg = :fatMg, label_fiberMg = :fiberMg WHERE foodId = :foodId AND labelName = :name",
    )
    suspend fun correct(foodId: String, name: String, milliKcal: Long, proteinMg: Long, carbsMg: Long, fatMg: Long, fiberMg: Long)

    @Upsert
    suspend fun save(product: ScannedProductEntity)
}
