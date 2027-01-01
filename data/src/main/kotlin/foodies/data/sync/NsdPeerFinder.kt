package foodies.data.sync

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import java.io.IOException
import java.net.InetSocketAddress
import java.util.UUID
import kotlin.coroutines.resume
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

internal const val SERVICE_TYPE = "_foodies._tcp"

class NsdPeerFinder(context: Context) : PeerFinder {
    private val manager = context.getSystemService(NsdManager::class.java)

    override fun find(ownPort: Int): Flow<Set<InetSocketAddress>> = callbackFlow {
        val ownName = UUID.randomUUID().toString()
        val events = Channel<ServiceEvent>(Channel.UNLIMITED)
        val registration = Registration()
        val discovery = Discovery(events) { close(IOException("Discovery failed: $it")) }
        manager.registerService(ownService(ownName, ownPort), NsdManager.PROTOCOL_DNS_SD, registration)
        manager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discovery)
        launch {
            val found = mutableMapOf<String, InetSocketAddress>()
            for (event in events) {
                val name = event.service.serviceName
                if (name == ownName) continue
                if (event.isLost) found.remove(name) else resolve(event.service)?.let { found[name] = it }
                send(found.values.toSet())
            }
        }
        awaitClose {
            manager.stopServiceDiscovery(discovery)
            manager.unregisterService(registration)
        }
    }

    private fun ownService(name: String, ownPort: Int) = NsdServiceInfo().apply {
        serviceName = name
        serviceType = SERVICE_TYPE
        port = ownPort
    }

    @Suppress("DEPRECATION")
    private suspend fun resolve(service: NsdServiceInfo): InetSocketAddress? = suspendCancellableCoroutine { waiting ->
        val listener = object : NsdManager.ResolveListener {
            override fun onServiceResolved(resolved: NsdServiceInfo) {
                val address = resolved.host?.takeIf { it.isInLocalNetwork }
                waiting.resume(address?.let { InetSocketAddress(it, resolved.port) })
            }

            override fun onResolveFailed(failed: NsdServiceInfo, errorCode: Int) = waiting.resume(null)
        }
        manager.resolveService(service, listener)
    }
}

private class ServiceEvent(val service: NsdServiceInfo, val isLost: Boolean)

internal class Registration : NsdManager.RegistrationListener {
    override fun onServiceRegistered(service: NsdServiceInfo) = Unit

    override fun onRegistrationFailed(service: NsdServiceInfo, errorCode: Int) = Unit

    override fun onServiceUnregistered(service: NsdServiceInfo) = Unit

    override fun onUnregistrationFailed(service: NsdServiceInfo, errorCode: Int) = Unit
}

private class Discovery(
    private val events: Channel<ServiceEvent>,
    private val onFailure: (Int) -> Unit,
) : NsdManager.DiscoveryListener {
    override fun onDiscoveryStarted(type: String) = Unit

    override fun onDiscoveryStopped(type: String) = Unit

    override fun onServiceFound(service: NsdServiceInfo) {
        events.trySend(ServiceEvent(service, isLost = false))
    }

    override fun onServiceLost(service: NsdServiceInfo) {
        events.trySend(ServiceEvent(service, isLost = true))
    }

    override fun onStartDiscoveryFailed(type: String, errorCode: Int) = onFailure(errorCode)

    override fun onStopDiscoveryFailed(type: String, errorCode: Int) = Unit
}
