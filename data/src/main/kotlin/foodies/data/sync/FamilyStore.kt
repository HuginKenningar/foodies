package foodies.data.sync

import foodies.domain.household.FamilyChanges
import foodies.domain.household.FamilyData
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.SharedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

internal class FamilyStore(private val household: HouseholdRepository, private val shared: SharedRepository) {
    val data: Flow<FamilyData> = combine(household.household, shared.records, ::FamilyData)

    fun readable(changes: FamilyChanges) = changes.copy(shared = shared.readable(changes.shared))

    suspend fun merge(changes: FamilyChanges) {
        household.change { it.merge(changes.home) }
        shared.merge(changes.shared)
    }
}
