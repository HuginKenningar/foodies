package foodies.data.shared

import foodies.data.database.FoodEntity
import foodies.data.database.MenuRow
import foodies.data.database.PantryDeductionEntity
import foodies.data.database.PantryItemEntity
import foodies.data.database.PlannedMealEntity
import foodies.data.database.SharedDao
import foodies.data.database.SharedRecordEntity
import foodies.data.database.ShoppingFoodEntity
import foodies.data.database.ShoppingNoteEntity
import foodies.data.database.ShoppingPurchaseEntity
import foodies.data.database.SupplyEntity
import foodies.data.database.toFood
import foodies.data.database.toMenu
import foodies.data.database.toPlan
import foodies.data.database.toSupply
import foodies.data.shared.SharedTable.Storage
import foodies.domain.food.StoragePlace
import foodies.domain.household.DeviceId
import foodies.domain.household.PlannedMeal
import foodies.domain.household.SharedChanges
import foodies.domain.household.SharedKey
import foodies.domain.household.SharedRecords
import foodies.domain.household.Version
import foodies.domain.household.Versioned
import foodies.domain.supply.Stock
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
internal data class SharedMeal(val plan: PlannedMealEntity, val taken: List<PantryDeductionEntity>)

internal class SharedTables(private val dao: SharedDao) {
    private val tables = listOf(
        SharedTable("food", FoodEntity.serializer(), { it.id }, { it.toFood() }, Storage(dao::usedFoods, dao::save)),
        SharedTable("menu", MenuRow.serializer(), { it.menu.id }, ::check, Storage(dao::usedMenus, ::save)),
        SharedTable(
            "pantry", PantryItemEntity.serializer(), { it.id.toString() }, ::check,
            Storage(dao::pantry, dao::save, dao::deletePantryItem),
        ),
        SharedTable(
            "supply", SupplyEntity.serializer(), { it.id.toString() }, { it.toSupply() },
            Storage(dao::supplies, dao::save, dao::deleteSupply),
        ),
        SharedTable(
            "extra", ShoppingFoodEntity.serializer(), { it.foodId }, {},
            Storage(dao::extras, dao::save, dao::deleteExtra),
        ),
        SharedTable(
            "note", ShoppingNoteEntity.serializer(), { it.id.toString() }, {},
            Storage(dao::notes, dao::save, dao::deleteNote),
        ),
        SharedTable(
            "purchase", ShoppingPurchaseEntity.serializer(), { it.id.toString() }, ::check,
            Storage(dao::purchases, dao::save, dao::deletePurchase),
        ),
        SharedTable(
            "meal", SharedMeal.serializer(), { it.id }, ::check,
            Storage(::meals, ::save, ::deleteMeal),
        ),
    )
    private val tablesByKind = tables.associateBy { it.kind }

    private val SharedMeal.id get() = plan.moment.run { "$epochDay$meal" }

    fun readable(changes: SharedChanges): SharedChanges =
        changes.filter { (key, change) -> tablesByKind[key.kind]?.canRead(key.id, change.value) == true }

    suspend fun update(device: DeviceId, received: SharedChanges): SharedRecords {
        val saved = SharedRecords(device, dao.records().associate { it.toChange() })
        val own = saved.updatedTo(kept(saved) + tables.flatMap { it.contents().entries }.associate { it.key to it.value })
        val merged = own.merge(readable(received))
        val news = merged.changes - own.changes
        tables.forEach { table ->
            news.filterKeys { it.kind == table.kind }.forEach { (key, change) -> table.apply(key.id, change.value) }
        }
        dao.saveRecords((merged.changes - saved.changes).map { (key, change) -> toEntity(key, change) })
        return merged
    }

    private operator fun SharedChanges.minus(other: SharedChanges) = filter { (key, change) -> other[key] != change }

    private fun kept(saved: SharedRecords) =
        saved.contents.filterKeys { tablesByKind.getValue(it.kind).keepsDeleted }

    private suspend fun meals(): List<SharedMeal> {
        val taken = dao.deductions().groupBy { it.moment }
        return dao.plans().filterNot { it.isBlank }.map { SharedMeal(it, taken[it.moment].orEmpty()) }
    }

    private val PlannedMealEntity.isBlank get() = toPlan().let { it == PlannedMeal(it.moment) }

    private suspend fun save(row: MenuRow) {
        dao.save(row.menu)
        dao.deleteIngredients(row.menu.id)
        dao.saveIngredients(row.ingredients)
    }

    private suspend fun save(meal: SharedMeal) {
        dao.save(meal.plan)
        dao.deleteDeductions(meal.id)
        dao.saveDeductions(meal.taken)
    }

    private suspend fun deleteMeal(id: String) {
        dao.deletePlan(id)
        dao.deleteDeductions(id)
    }
}

private fun check(row: MenuRow) {
    require(row.menu.isCustom && row.ingredients.all { it.menuId == row.menu.id })
    row.copy(ingredients = emptyList()).toMenu(emptyMap())
}

private fun check(item: PantryItemEntity) {
    StoragePlace.valueOf(item.place)
    item.expiryDay?.let(LocalDate::ofEpochDay)
}

private fun check(purchase: ShoppingPurchaseEntity) {
    if (purchase.foodId != null) requireNotNull(purchase.pantryItemId)
    if (purchase.supplyId != null) Stock.valueOf(requireNotNull(purchase.previousStock))
}

private fun check(meal: SharedMeal) {
    meal.plan.toPlan()
    meal.taken.forEach {
        require(it.moment == meal.plan.moment)
        check(it.toItem())
    }
}

private fun SharedRecordEntity.toChange() =
    SharedKey(kind, id) to Versioned(content, Version(counter, DeviceId(device)))

private fun toEntity(key: SharedKey, change: Versioned<String?>) =
    SharedRecordEntity(key.kind, key.id, change.value, change.version.counter, change.version.device.value)
