package foodies.domain.household

import kotlinx.coroutines.flow.Flow

interface HouseholdRepository {
    val household: Flow<Household>

    val plans: Flow<List<PlannedMeal>>

    suspend fun change(transform: (Household) -> Household)

    suspend fun changePlan(moment: MealMoment, transform: (PlannedMeal) -> PlannedMeal)
}
