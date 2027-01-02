package foodies.data.sync

import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.FamilySync
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.SharedRepository
import foodies.domain.household.SyncStatus
import java.io.IOException
import java.net.ServerSocket
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WifiFamilySync(
    private val family: FamilyLinkRepository,
    private val household: HouseholdRepository,
    private val shared: SharedRepository,
    private val finder: PeerFinder,
    private val retryEvery: Duration = 3.seconds,
) : FamilySync {
    private val currentStatus = MutableStateFlow(SyncStatus.STOPPED)

    private val currentDevices = MutableStateFlow(emptySet<DeviceId>())

    override val status: StateFlow<SyncStatus> = currentStatus.asStateFlow()

    override val connected: StateFlow<Set<DeviceId>> = currentDevices.asStateFlow()

    override suspend fun run() = try {
        family.link.map { it?.code }.distinctUntilChanged().collectLatest { code ->
            currentStatus.value = SyncStatus.STOPPED
            currentDevices.value = emptySet()
            if (code != null) withContext(Dispatchers.IO) { keepSyncing(code) }
        }
    } finally {
        currentStatus.value = SyncStatus.STOPPED
        currentDevices.value = emptySet()
    }

    private suspend fun keepSyncing(code: FamilyCode) {
        while (true) {
            syncWith(code)
            delay(retryEvery)
        }
    }

    private suspend fun syncWith(code: FamilyCode) {
        val session = FamilySession(code, family, FamilyStore(household, shared), currentStatus, currentDevices)
        try {
            ServerSocket(0).use { meetPeers(session, it) }
        } catch (_: IOException) {
            currentStatus.value = SyncStatus.UNREACHABLE
        } catch (_: SecurityException) {
            currentStatus.value = SyncStatus.UNREACHABLE
        }
    }

    private suspend fun meetPeers(session: FamilySession, server: ServerSocket) = coroutineScope {
        launch { session.callPeers(finder.find(server.localPort), retryEvery) }
        session.answerPeers(server)
    }
}
