package foodies.data.sync

import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLink
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.Household
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.MemberId
import foodies.domain.household.PlannedMeal
import foodies.domain.household.SyncPeer
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.update

class Wifi {
    private val ports = MutableStateFlow(emptyMap<String, Int>())
    val extra = MutableStateFlow(emptySet<InetSocketAddress>())

    fun finderOf(name: String, sees: (String) -> Boolean = { true }) = object : PeerFinder {
        override fun find(ownPort: Int): Flow<Set<InetSocketAddress>> {
            ports.update { it + (name to ownPort) }
            return kotlinx.coroutines.flow.combine(ports, extra) { all, others ->
                all.filterKeys { it != name && sees(it) }.values.map(::local).toSet() + others
            }.onCompletion { ports.update { it - name } }
        }
    }

    fun portOf(name: String): Flow<Int?> = ports.map { it[name] }
}

fun local(port: Int) = InetSocketAddress(InetAddress.getLoopbackAddress(), port)

class FakeFamilyLink(code: FamilyCode?) : FamilyLinkRepository {
    override val link = MutableStateFlow(code?.let { FamilyLink(it) })
    override val peers = MutableStateFlow(emptyList<SyncPeer>())

    override suspend fun useCode(code: FamilyCode) {
        link.value = FamilyLink(code)
        peers.value = emptyList()
    }

    override suspend fun leave() {
        link.value = null
    }

    override suspend fun identify(member: MemberId) = link.update { it?.copy(member = member) }

    override suspend fun record(peer: SyncPeer) =
        peers.update { all -> all.filter { it.device != peer.device } + peer }
}

class FakeHome(name: String) : HouseholdRepository {
    override val household = MutableStateFlow(Household(DeviceId(name)))
    override val plans: Flow<List<PlannedMeal>> = emptyFlow()

    override suspend fun change(transform: (Household) -> Household) = household.update(transform)

    override suspend fun save(plan: PlannedMeal) = Unit
}

class Phone(val name: String, code: FamilyCode?, finder: PeerFinder) {
    val home = FakeHome(name)
    val family = FakeFamilyLink(code)
    val sync = WifiFamilySync(family, home, finder, retryEvery = 100.milliseconds)
}
