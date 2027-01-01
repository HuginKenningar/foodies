package foodies.presentation

import foodies.domain.household.DeviceId
import foodies.domain.household.Household
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.PlannedMeal
import foodies.domain.pantry.PantryItem
import foodies.domain.pantry.PantryRepository
import foodies.domain.pantry.takenBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

val ana = Member(MemberId("ana"), "Ana")
val leo = Member(MemberId("leo"), "Leo")

class FakeHouseholdRepository(vararg members: Member) : HouseholdRepository {
    override val household = MutableStateFlow(members.fold(Household(DeviceId("one"))) { home, member -> home.save(member) })
    override val plans = MutableStateFlow(emptyList<PlannedMeal>())

    override suspend fun change(transform: (Household) -> Household) = household.update(transform)

    override suspend fun save(plan: PlannedMeal) =
        plans.update { all -> all.filter { it.moment != plan.moment } + plan }
}

class FakePantryRepository(
    private val household: FakeHouseholdRepository = FakeHouseholdRepository(),
    vararg initial: PantryItem,
) : PantryRepository {
    override val items = MutableStateFlow(initial.toList())
    val cooked = mutableListOf<List<PantryItem>>()

    override suspend fun save(item: PantryItem) = items.update { all ->
        val saved = if (item.id == 0L) item.copy(id = all.size + 1L) else item
        all.filter { it.id != saved.id } + saved
    }

    override suspend fun delete(id: Long) = items.update { all -> all.filter { it.id != id } }

    override suspend fun cook(meal: MealAtHome) {
        cooked += items.value.takenBy(meal.dish?.ingredients.orEmpty())
        household.save(meal.plan.copy(isCooked = true))
    }

    override suspend fun undoCooking(moment: MealMoment) {
        cooked.removeLast()
        household.save(household.plans.value.first { it.moment == moment }.copy(isCooked = false))
    }
}
