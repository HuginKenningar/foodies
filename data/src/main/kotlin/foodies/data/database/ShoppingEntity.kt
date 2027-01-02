package foodies.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.shopping.Purchase

@Entity(tableName = "shopping_food")
data class ShoppingFoodEntity(@PrimaryKey val foodId: String, val amountMg: Long)

@Entity(tableName = "shopping_note")
data class ShoppingNoteEntity(@PrimaryKey(autoGenerate = true) val id: Long, val name: String)

@Entity(tableName = "shopping_purchase")
data class ShoppingPurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val foodId: String? = null,
    val amountMg: Long? = null,
    val extraMg: Long? = null,
    val pantryItemId: Long? = null,
    val supplyId: Long? = null,
    val previousStock: String? = null,
)

internal fun ShoppingPurchaseEntity.toPurchase(foods: Map<String, Food>) =
    Purchase(id, name, foods[foodId], amountMg?.let(::Amount))
