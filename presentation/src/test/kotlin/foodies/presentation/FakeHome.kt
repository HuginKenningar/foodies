package foodies.presentation

import foodies.domain.food.FoodId
import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLink
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.FamilySync
import foodies.domain.household.Household
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.PlannedMeal
import foodies.domain.household.SyncPeer
import foodies.domain.household.SyncStatus
import foodies.domain.pantry.PantryItem
import foodies.domain.pantry.PantryRepository
import foodies.domain.pantry.takenBy
import foodies.domain.product.Barcode
import foodies.domain.product.FoodLabel
import foodies.domain.product.KnownProduct
import foodies.domain.product.ProductCatalog
import foodies.domain.product.ProductLookup
import foodies.domain.product.ProductRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

val ana = Member(MemberId("ana"), "Ana")
val leo = Member(MemberId("leo"), "Leo")

class FakeHouseholdRepository(vararg members: Member) : HouseholdRepository {
    override val household = MutableStateFlow(members.fold(Household(DeviceId("one"))) { home, member -> home.save(member) })
    override val plans = MutableStateFlow(emptyList<PlannedMeal>())

    override suspend fun change(transform: (Household) -> Household) = household.update(transform)

    override suspend fun changePlan(moment: MealMoment, transform: (PlannedMeal) -> PlannedMeal) = plans.update { all ->
        val plan = all.find { it.moment == moment } ?: PlannedMeal(moment)
        all - plan + transform(plan)
    }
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
        cooked += items.value.takenBy(meal.ingredients)
        household.changePlan(meal.moment) { meal.plan.copy(isCooked = true) }
    }

    override suspend fun undoCooking(moment: MealMoment) {
        cooked.removeLast()
        household.changePlan(moment) { it.copy(isCooked = false) }
    }
}

class FakeFamilyLinkRepository : FamilyLinkRepository {
    override val link = MutableStateFlow<FamilyLink?>(null)
    override val peers = MutableStateFlow(emptyList<SyncPeer>())

    override suspend fun useCode(code: FamilyCode) {
        link.value = FamilyLink(code)
    }

    override suspend fun leave() {
        link.value = null
    }

    override suspend fun identify(member: MemberId) = link.update { it?.copy(member = member) }

    override suspend fun record(peer: SyncPeer) = peers.update { it + peer }
}

class FakeFamilySync : FamilySync {
    override val status = MutableStateFlow(SyncStatus.STOPPED)
    override val connected = MutableStateFlow(emptySet<DeviceId>())

    override suspend fun run() = Unit
}

class FakeProductRepository : ProductRepository {
    val known = mutableMapOf<Barcode, KnownProduct>()

    override suspend fun find(barcode: Barcode) = known[barcode]

    override suspend fun remember(barcode: Barcode, product: KnownProduct) {
        known[barcode] = product
    }

    override suspend fun correct(food: FoodId, label: FoodLabel) {
        known.replaceAll { _, product ->
            if (product.food.id == food && product.label?.name == label.name) product.copy(label = label) else product
        }
    }
}

class FakeProductCatalog(var answer: ProductLookup = ProductLookup.Missing) : ProductCatalog {
    val asked = mutableListOf<Barcode>()
    var gate: Deferred<Unit> = CompletableDeferred(Unit)

    override suspend fun find(barcode: Barcode): ProductLookup {
        asked += barcode
        gate.await()
        return answer
    }
}
