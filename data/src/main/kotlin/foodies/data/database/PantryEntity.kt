package foodies.data.database

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.StoragePlace
import foodies.domain.household.MealMoment
import foodies.domain.pantry.PantryItem
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Entity(tableName = "pantry_item", indices = [Index("foodId")])
@Serializable
data class PantryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val foodId: String,
    val amountMg: Long,
    val place: String,
    val expiryDay: Long?,
    @Embedded val label: LabelColumns? = null,
)

@Entity(tableName = "pantry_deduction", primaryKeys = ["epochDay", "meal", "itemId"])
@Serializable
data class PantryDeductionEntity(
    @Embedded val moment: MomentColumns,
    val itemId: Long,
    val foodId: String,
    val amountMg: Long,
    val place: String,
    val expiryDay: Long?,
    @Embedded val label: LabelColumns? = null,
) {
    fun toItem() = PantryItemEntity(itemId, foodId, amountMg, place, expiryDay, label)
}

internal fun PantryItem.toEntity() =
    PantryItemEntity(id, food.id.value, amount.milligrams, place.name, expiresOn?.toEpochDay(), label?.toColumns())

internal fun PantryItemEntity.toItem(food: Food) =
    PantryItem(
        id = id,
        food = food,
        amount = Amount(amountMg),
        place = StoragePlace.valueOf(place),
        expiresOn = expiryDay?.let(LocalDate::ofEpochDay),
        label = label?.toLabel(),
    )

internal fun PantryItem.toDeduction(moment: MealMoment) = PantryDeductionEntity(
    moment = moment.toColumns(),
    itemId = id,
    foodId = food.id.value,
    amountMg = amount.milligrams,
    place = place.name,
    expiryDay = expiresOn?.toEpochDay(),
    label = label?.toColumns(),
)
