package foodies.data.shared

import foodies.data.database.FoodiesDatabase
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.SharedChanges
import foodies.domain.household.SharedRecords
import foodies.domain.household.SharedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val sharedTables = arrayOf(
    "food", "menu", "menu_ingredient", "pantry_item", "pantry_deduction", "planned_meal",
    "supply", "shopping_food", "shopping_note", "shopping_purchase", "shared_record",
)

class RoomSharedRepository(
    private val database: FoodiesDatabase,
    private val household: HouseholdRepository,
) : SharedRepository {
    private val dao = database.sharedDao()

    override val records: Flow<SharedRecords> =
        database.invalidationTracker.createFlow(*sharedTables).map { update(emptyMap()) }.distinctUntilChanged()

    override fun readable(changes: SharedChanges): SharedChanges = SharedTables(dao).readable(changes)

    override suspend fun merge(changes: SharedChanges) {
        update(changes)
    }

    private suspend fun update(received: SharedChanges) =
        dao.update(household.household.first().device, received)
}
