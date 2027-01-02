package foodies.domain.supply

import foodies.domain.food.normalizeForSearch

const val NEW_SUPPLY_ID = 0L

enum class SupplySection { CLEANING, TOILETRY }

enum class Stock { ENOUGH, LOW, OUT }

data class Supply(val id: Long, val name: String, val section: SupplySection, val stock: Stock = Stock.ENOUGH) {
    val isNeeded: Boolean get() = stock != Stock.ENOUGH
}

data class SupplySuggestion(val name: String, val section: SupplySection) {
    fun toSupply(stock: Stock) = Supply(NEW_SUPPLY_ID, name, section, stock)
}

fun List<Supply>.inOrder(): List<Supply> =
    sortedWith(compareByDescending<Supply> { it.stock }.thenBy { normalizeForSearch(it.name) })

fun List<SupplySuggestion>.missingFrom(supplies: List<Supply>): List<SupplySuggestion> {
    val names = supplies.map { normalizeForSearch(it.name) }.toSet()
    return filterNot { normalizeForSearch(it.name) in names }
}
