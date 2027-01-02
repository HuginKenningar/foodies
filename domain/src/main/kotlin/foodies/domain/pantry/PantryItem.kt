package foodies.domain.pantry

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.Nutrition
import foodies.domain.food.StoragePlace
import foodies.domain.product.FoodLabel
import java.time.LocalDate

const val EXPIRY_WARNING_DAYS = 3L
const val NEW_ITEM_ID = 0L

data class PantryItem(
    val id: Long,
    val food: Food,
    val amount: Amount,
    val place: StoragePlace = food.place,
    val expiresOn: LocalDate? = null,
    val label: FoodLabel? = null,
) {
    val name: String get() = if (label == null) food.name else label.name

    val nutrition: Nutrition get() = if (label == null) food.nutrition else label.nutrition

    val isUsedUp: Boolean get() = amount.milligrams == 0L

    fun expiresSoon(today: LocalDate): Boolean =
        !isUsedUp && expiresOn != null && expiresOn <= today.plusDays(EXPIRY_WARNING_DAYS)
}

fun List<PantryItem>.inOrder(today: LocalDate): List<PantryItem> = sortedWith(
    compareBy<PantryItem> { it.isUsedUp }
        .thenBy { !it.expiresSoon(today) }
        .then(compareBy(nullsLast()) { item -> item.expiresOn.takeIf { item.expiresSoon(today) } })
        .thenBy { it.name.lowercase() },
)
