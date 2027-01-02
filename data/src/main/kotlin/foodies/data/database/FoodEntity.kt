package foodies.data.database

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "food")
@Serializable
data class FoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val unit: String,
    val place: String,
    val origin: String,
    @Embedded val nutrition: NutritionColumns,
    val priceCents: Int?,
    val pieceMg: Long?,
    val pieceName: String?,
    val source: String?,
    val fodmapLimits: String?,
)

@Serializable
data class NutritionColumns(
    val milliKcal: Long,
    val proteinMg: Long,
    val carbsMg: Long,
    val fatMg: Long,
    val fiberMg: Long,
)

@Entity(
    tableName = "food_price",
    foreignKeys = [
        ForeignKey(
            entity = FoodEntity::class,
            parentColumns = ["id"],
            childColumns = ["foodId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FoodPriceEntity(@PrimaryKey val foodId: String, val priceCents: Int)

@Entity(tableName = "catalog_state")
data class CatalogStateEntity(@PrimaryKey val id: Int, val version: Long)
