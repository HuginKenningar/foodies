package foodies.data.sync

import foodies.domain.household.FamilyCode
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.SyncStatus
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class WifiFamilySyncTest {
    private val wifi = Wifi()
    private val code = FamilyCode.random()
    private val ana = Member(MemberId("ana"), "Ana")
    private val tuesday = MealMoment(LocalDate.of(2026, 3, 3), HomeMeal.LUNCH)

    private fun phone(name: String, code: FamilyCode? = this.code, sees: (String) -> Boolean = { true }) =
        Phone(name, code, wifi.finderOf(name, sees))

    private fun syncTest(block: suspend CoroutineScope.() -> Unit) =
        runBlocking { withTimeout(20.seconds) { withContext(Dispatchers.Default, block) } }

    private fun CoroutineScope.open(phone: Phone): Job = launch { phone.sync.run() }

    private suspend fun Phone.waitFor(members: Int) = home.household.first { it.members.size == members }

    private suspend fun Phone.waitFor(status: SyncStatus) = sync.status.first { it == status }

    @Test
    fun `AC-41-1 AC-41-6 shows a change in the other phone`() = syncTest {
        val cook = phone("cook")
        val anaPhone = phone("ana")
        anaPhone.family.identify(ana.id)
        val jobs = listOf(open(cook), open(anaPhone))
        anaPhone.home.change { it.save(ana) }
        cook.waitFor(members = 1)
        anaPhone.home.change { it.setHome(ana.id, tuesday, isHome = false) }
        cook.home.household.first { !it.isHome(ana, tuesday) }
        assertEquals(ana.id, cook.family.peers.first { it.isNotEmpty() }.single().member)
        cook.waitFor(SyncStatus.CONNECTED)
        jobs.forEach { it.cancelAndJoin() }
        cook.waitFor(SyncStatus.STOPPED)
    }

    @Test
    fun `AC-41-2 sends later what changed without the other phone`() = syncTest {
        val anaPhone = phone("ana")
        val cook = phone("cook")
        val anaJob = open(anaPhone)
        anaPhone.waitFor(SyncStatus.SEARCHING)
        anaPhone.home.change { it.save(ana) }
        val cookJob = open(cook)
        cook.waitFor(members = 1)
        cookJob.cancelAndJoin()
        anaPhone.waitFor(SyncStatus.SEARCHING)
        anaJob.cancelAndJoin()
    }

    @Test
    fun `AC-41-4 passes on changes between phones that do not see each other`() = syncTest {
        val anaPhone = phone("ana") { it == "cook" }
        val cook = phone("cook")
        val leoPhone = phone("leo") { it == "cook" }
        val jobs = listOf(anaPhone, cook, leoPhone).map { open(it) }
        anaPhone.home.change { it.save(ana) }
        leoPhone.waitFor(members = 1)
        jobs.forEach { it.cancelAndJoin() }
    }

    @Test
    fun `AC-52-2 AC-52-4 stops sharing with the previous code`() = syncTest {
        val anaPhone = phone("ana")
        val cook = phone("cook", code = null)
        val jobs = listOf(open(anaPhone), open(cook))
        anaPhone.home.change { it.save(ana) }
        cook.family.useCode(FamilyCode.random())
        cook.waitFor(SyncStatus.SEARCHING)
        withTimeout(1.seconds) { anaPhone.home.change { it.save(ana.copy(name = "Ana María")) } }
        delay(600)
        assertTrue(cook.home.household.value.members.isEmpty())
        cook.family.useCode(code)
        cook.waitFor(members = 1)
        jobs.forEach { it.cancelAndJoin() }
    }

    @Test
    fun `AC-41-7 tells when the wifi blocks the connection`() = syncTest {
        val anaPhone = phone("ana")
        val job = open(anaPhone)
        wifi.extra.value = setOf(local(ServerSocket(0).use { it.localPort }))
        anaPhone.waitFor(SyncStatus.UNREACHABLE)
        job.cancelAndJoin()
    }

    @Test
    fun `AC-41-7 tells when the search is not allowed`() = syncTest {
        listOf(IOException(), SecurityException()).forEach { failure ->
            val finder = object : PeerFinder {
                override fun find(ownPort: Int): Flow<Set<InetSocketAddress>> = flow { throw failure }
            }
            val blocked = Phone("blocked", code, finder)
            val job = open(blocked)
            blocked.waitFor(SyncStatus.UNREACHABLE)
            job.cancelAndJoin()
        }
    }

    @Test
    fun `AC-52-5 survives a peer that sends nonsense`() = syncTest {
        val anaPhone = phone("ana")
        val job = open(anaPhone)
        val port = wifi.portOf("ana").filterNotNull().first()
        listOf(-1, Int.MAX_VALUE).forEach { size ->
            Socket().use {
                it.connect(local(port))
                DataOutputStream(it.getOutputStream()).writeInt(size)
                assertEquals(20, it.getInputStream().readBytes().size)
            }
        }
        anaPhone.waitFor(SyncStatus.UNREACHABLE)
        job.cancelAndJoin()
    }
}
