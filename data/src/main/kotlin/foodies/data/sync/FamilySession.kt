package foodies.data.sync

import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyData
import foodies.domain.household.FamilyKnowledge
import foodies.domain.household.FamilyLinkRepository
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
    private val store: FamilyStore,
    private val status: MutableStateFlow<SyncStatus>,
    private val connected: MutableStateFlow<Set<DeviceId>>,
) {
    private val delivered = mutableMapOf<InetSocketAddress, FamilyKnowledge>()

    private val devices = mutableMapOf<InetSocketAddress, DeviceId>()

    init {
        connected.value = emptySet()
        status.value = SyncStatus.SEARCHING
    }

    suspend fun callPeers(peers: Flow<Set<InetSocketAddress>>, retryEvery: Duration) {
        combine(peers, store.data, ticks(retryEvery)) { found, data, _ ->
            found.associateWith { data.known }
        }.conflate().collect { current ->
            if (current.isEmpty()) status.value = SyncStatus.SEARCHING
            current.filter { (address, known) -> delivered[address] != known }.keys.forEach { call(it) }
            connected.value = current.keys.mapNotNull(devices::get).toSet()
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
            val data = store.data.first()
            val result = exchangeOf(data).call(SocketWire(socket))
            delivered[address] = if (result == null) data.known else data.merge(store.readable(result.changes)).known
            accept(result)
            if (result != null) devices[address] = result.device
        }
    } catch (_: IOException) {
        devices.remove(address)
        status.value = SyncStatus.UNREACHABLE
    }

    private suspend fun answer(socket: Socket) = try {
        socket.use {
            if (it.inetAddress.isInLocalNetwork) {
                accept(exchangeOf(store.data.first()).answer(SocketWire(it)))
            }
        }
    } catch (_: IOException) {
        status.value = SyncStatus.UNREACHABLE
    }

    private suspend fun exchangeOf(data: FamilyData) = SyncExchange(code, family.link.first()?.member, data)

    private suspend fun accept(result: SyncResult?) {
        if (result == null) return
        store.merge(result.changes)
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
