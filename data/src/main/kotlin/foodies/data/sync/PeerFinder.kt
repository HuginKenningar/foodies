package foodies.data.sync

import java.net.InetSocketAddress
import kotlinx.coroutines.flow.Flow

interface PeerFinder {
    fun find(ownPort: Int): Flow<Set<InetSocketAddress>>
}
