package foodies.data.sync

import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.Household
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.SyncExchange
import foodies.domain.household.SyncPeer
import foodies.domain.household.SyncResult
import foodies.domain.household.SyncStatus
import java.io.IOException
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.time.Instant
import kotlin.time.Duration
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val ACCEPT_TIMEOUT_MILLIS = 500
private const val CONNECT_TIMEOUT_MILLIS = 3_000

internal class FamilySession(
    private val code: FamilyCode,
    private val family: FamilyLinkRepository,
    private val household: HouseholdRepository,
    private val status: MutableStateFlow<SyncStatus>,
) {
    private val delivered = mutableMapOf<InetSocketAddress, Map<DeviceId, Long>>()

    init {
        status.value = SyncStatus.SEARCHING
    }

    suspend fun callPeers(peers: Flow<Set<InetSocketAddress>>, retryEvery: Duration) {
        combine(peers, household.household, ticks(retryEvery)) { found, home, _ ->
            found.associateWith { home.known }
        }.conflate().collect { current ->
            if (current.isEmpty()) status.value = SyncStatus.SEARCHING
            current.filter { (address, known) -> delivered[address] != known }.keys.forEach { call(it) }
        }
    }

    suspend fun answerPeers(server: ServerSocket) = coroutineScope {
        server.soTimeout = ACCEPT_TIMEOUT_MILLIS
        while (isActive) {
            val socket = acceptFrom(server)
            if (socket != null) launch { answer(socket) }
        }
    }

    private fun acceptFrom(server: ServerSocket): Socket? = try {
        server.accept()
    } catch (_: SocketTimeoutException) {
        null
    }

    private suspend fun call(address: InetSocketAddress) = try {
        Socket().use { socket ->
            socket.connect(address, CONNECT_TIMEOUT_MILLIS)
            val home = household.household.first()
            val result = exchangeOf(home).call(SocketWire(socket))
            delivered[address] = if (result == null) home.known else home.merge(result.changes).known
            accept(result)
        }
    } catch (_: IOException) {
        status.value = SyncStatus.UNREACHABLE
    }

    private suspend fun answer(socket: Socket) = try {
        socket.use {
            if (it.inetAddress.isInLocalNetwork) {
                accept(exchangeOf(household.household.first()).answer(SocketWire(it)))
            }
        }
    } catch (_: IOException) {
        status.value = SyncStatus.UNREACHABLE
    }

    private suspend fun exchangeOf(home: Household) = SyncExchange(code, family.link.first()?.member, home)

    private suspend fun accept(result: SyncResult?) {
        if (result == null) return
        household.change { it.merge(result.changes) }
        family.record(SyncPeer(result.device, result.member, Instant.now()))
        status.value = SyncStatus.CONNECTED
    }
}

private fun ticks(every: Duration): Flow<Unit> = flow {
    while (true) {
        emit(Unit)
        delay(every)
    }
}
