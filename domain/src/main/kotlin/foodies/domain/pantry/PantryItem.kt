package foodies.domain.pantry

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.StoragePlace
import java.time.LocalDate

const val EXPIRY_WARNING_DAYS = 3L
const val NEW_ITEM_ID = 0L

data class PantryItem(
    val id: Long,
    val food: Food,
    val amount: Amount,
    val place: StoragePlace = food.place,
    val expiresOn: LocalDate? = null,
) {
    val isUsedUp: Boolean get() = amount.milligrams == 0L

    fun expiresSoon(today: LocalDate): Boolean =
        !isUsedUp && expiresOn != null && expiresOn <= today.plusDays(EXPIRY_WARNING_DAYS)
}

fun List<PantryItem>.inOrder(today: LocalDate): List<PantryItem> = sortedWith(
    compareBy<PantryItem> { it.isUsedUp }
        .thenBy { !it.expiresSoon(today) }
        .then(compareBy(nullsLast()) { item -> item.expiresOn.takeIf { item.expiresSoon(today) } })
        .thenBy { it.food.name.lowercase() },
)
