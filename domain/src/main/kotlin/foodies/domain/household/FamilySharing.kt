package foodies.domain.household

import java.time.Instant
import kotlinx.coroutines.flow.Flow

data class FamilyLink(val code: FamilyCode, val member: MemberId? = null)

data class SyncPeer(val device: DeviceId, val member: MemberId?, val lastSync: Instant)

enum class SyncStatus { STOPPED, SEARCHING, CONNECTED, UNREACHABLE }

interface FamilyLinkRepository {
    val link: Flow<FamilyLink?>

    val peers: Flow<List<SyncPeer>>

    suspend fun useCode(code: FamilyCode)

    suspend fun leave()

    suspend fun identify(member: MemberId)

    suspend fun record(peer: SyncPeer)
}

interface FamilySync {
    val status: Flow<SyncStatus>

    val connected: Flow<Set<DeviceId>>

    suspend fun run()
}
