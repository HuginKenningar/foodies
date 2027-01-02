package foodies.data.sync

import java.net.Inet6Address
import java.net.InetAddress

private const val UNIQUE_LOCAL_MASK = 0xFE
private const val UNIQUE_LOCAL_PREFIX = 0xFC

internal val InetAddress.isInLocalNetwork: Boolean
    get() = isSiteLocalAddress || isLinkLocalAddress || isLoopbackAddress || isUniqueLocal

private val InetAddress.isUniqueLocal: Boolean
    get() = this is Inet6Address && address.first().toInt() and UNIQUE_LOCAL_MASK == UNIQUE_LOCAL_PREFIX
