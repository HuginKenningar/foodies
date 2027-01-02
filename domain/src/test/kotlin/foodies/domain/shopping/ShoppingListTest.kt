package foodies.domain.shopping

import foodies.domain.food.Amount
import foodies.domain.food.Price
import foodies.domain.food.sampleFood
import foodies.domain.menu.ingredient
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySection
import kotlin.test.Test
import kotlin.test.assertEquals

class ShoppingListTest {
    private val rice = sampleFood("rice", price = Price(200))
    private val oats = sampleFood("oats", "Ávena", price = Price(1_000))

    @Test
    fun `AC-57-3 joins what is missing and what was added by hand`() {
        val lines = foodsToBuy(listOf(ingredient(rice, 200.0)), listOf(ingredient(rice, 300.0), ingredient(oats, 100.0)))
        val expected = listOf(
            FoodToBuy(oats, Amount(0), Amount.ofGrams(100.0)),
            FoodToBuy(rice, Amount.ofGrams(200.0), Amount.ofGrams(300.0)),
        )
        assertEquals(expected, lines)
        assertEquals(Amount.ofGrams(500.0), lines.last().amount)
    }

    @Test
    fun `AC-57-8 estimates the cost of the pending foods`() {
        val lines = foodsToBuy(listOf(ingredient(rice, 200.0)), listOf(ingredient(oats, 100.0)))
        assertEquals(140, ShoppingList(lines).cost.cents)
        assertEquals(listOf(true, false), lines.map { it.isAddedByHand })
    }

    @Test
    fun `AC-57-1 buys only the supplies that are needed`() {
        fun supply(id: Long, stock: Stock) = Supply(id, "$id", SupplySection.CLEANING, stock)
        val supplies = listOf(supply(1, Stock.ENOUGH), supply(2, Stock.LOW), supply(3, Stock.OUT))
        assertEquals(listOf(3L, 2L), suppliesToBuy(supplies).map { it.id })
    }

    @Test
    fun `AC-57-6 a purchase remembers what was bought`() {
        val purchase = Purchase(1, "Arroz", rice, Amount.ofGrams(500.0))
        assertEquals(listOf(rice, null), listOf(purchase, Purchase(2, "Flores")).map { it.food })
    }

    @Test
    fun `is empty without foods supplies or notes`() {
        assertEquals(true, ShoppingList().isEmpty)
        assertEquals(false, ShoppingList(foodsToBuy(listOf(ingredient(rice, 1.0)), emptyList())).isEmpty)
        assertEquals(false, ShoppingList(supplies = listOf(Supply(1, "a", SupplySection.CLEANING))).isEmpty)
        assertEquals(false, ShoppingList(notes = listOf(ShoppingNote(1, "a"))).isEmpty)
    }
}
