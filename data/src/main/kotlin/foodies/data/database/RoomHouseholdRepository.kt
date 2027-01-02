package foodies.data.database

import foodies.domain.household.Household
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.MealMoment
import foodies.domain.household.PlannedMeal
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class RoomHouseholdRepository(private val dao: HouseholdDao) : HouseholdRepository {
    override val household: Flow<Household> =
        combine(dao.observeGroup().filterNotNull(), dao.observeMembers(), dao.observeAttendance(), ::householdOf)
            .onStart { createGroup() }

    override val plans: Flow<List<PlannedMeal>> = dao.observePlans().map { plans -> plans.map(PlannedMealEntity::toPlan) }

    override suspend fun change(transform: (Household) -> Household) {
        createGroup()
        dao.change(transform)
    }

    override suspend fun changePlan(moment: MealMoment, transform: (PlannedMeal) -> PlannedMeal) =
        dao.changePlan(moment, transform)

    private suspend fun createGroup() = dao.createGroup(FamilyGroupEntity(id = 0, device = UUID.randomUUID().toString()))
}
