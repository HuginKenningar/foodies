package foodies.data.sync

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import androidx.test.core.app.ApplicationProvider
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class NetworkTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val shadow = shadowOf(context.getSystemService(NsdManager::class.java))
    private val finder = NsdPeerFinder(context)
    private val discoveries get() = shadow.getDiscoveryListeners(SERVICE_TYPE).orEmpty()

    private fun service(name: String, address: String? = null) = NsdServiceInfo().apply {
        serviceName = name
        serviceType = SERVICE_TYPE
        port = 4_000
        @Suppress("DEPRECATION")
        host = address?.let(InetAddress::getByName)
    }

    @Test
    fun `AC-43-1 only accepts addresses of the local network`() {
        val local = listOf("192.168.1.4", "10.0.0.2", "172.16.0.3", "169.254.1.1", "127.0.0.1", "fe80::1", "fd00::1")
        val remote = listOf("8.8.8.8", "172.32.0.1", "2001:4860:4860::8888")
        assertTrue(local.all { InetAddress.getByName(it).isInLocalNetwork })
        assertTrue(remote.none { InetAddress.getByName(it).isInLocalNetwork })
    }

    @Test
    fun `AC-41-1 AC-43-1 finds the phones of the wifi and forgets the ones that leave`() =
        runTest(UnconfinedTestDispatcher()) {
            val found = mutableListOf<Set<InetSocketAddress>>()
            val job = launch { finder.find(ownPort = 5_000).collect { found += it } }
            val discovery = discoveries.single()
            fun resolve(name: String, address: String?) {
                discovery.onServiceFound(service(name))
                val listener = shadow.getResolveListeners(service(name)).orEmpty().single()
                listener.onServiceResolved(service(name, address))
            }
            resolve("one", "192.168.1.4")
            resolve("remote", "8.8.8.8")
            resolve("nowhere", null)
            discovery.onServiceFound(service("broken"))
            shadow.getResolveListeners(service("broken")).orEmpty().single().onResolveFailed(service("broken"), 0)
            discovery.onServiceLost(service("one"))
            val one = InetSocketAddress(InetAddress.getByName("192.168.1.4"), 4_000)
            assertEquals(listOf(setOf(one), setOf(one), setOf(one), setOf(one), emptySet()), found)
            job.cancel()
            assertTrue(discoveries.isEmpty())
        }

    @Test
    fun `AC-41-7 fails when the search cannot start`() = runTest(UnconfinedTestDispatcher()) {
        val failures = mutableListOf<Throwable>()
        val job = launch { finder.find(ownPort = 5_000).catch { failures += it }.collect {} }
        discoveries.single().onStartDiscoveryFailed(SERVICE_TYPE, 1)
        job.join()
        assertTrue(failures.single() is IOException)
    }

    @Test
    fun `keeps searching whatever Android says about the announcement`() = runTest(UnconfinedTestDispatcher()) {
        val job = launch { finder.find(ownPort = 5_000).collect {} }
        discoveries.single().apply {
            onDiscoveryStarted(SERVICE_TYPE)
            onStopDiscoveryFailed(SERVICE_TYPE, 1)
            onDiscoveryStopped(SERVICE_TYPE)
        }
        Registration().apply {
            onServiceRegistered(service("one"))
            onRegistrationFailed(service("one"), 1)
            onUnregistrationFailed(service("one"), 1)
            onServiceUnregistered(service("one"))
        }
        assertTrue(job.isActive)
        job.cancel()
    }
}
