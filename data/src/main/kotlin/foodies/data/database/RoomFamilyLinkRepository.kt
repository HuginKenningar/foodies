package foodies.data.database

import foodies.data.sync.CodeVault
import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLink
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.MemberId
import foodies.domain.household.SyncPeer
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class RoomFamilyLinkRepository(
    private val dao: FamilyLinkDao,
    private val household: HouseholdRepository,
    private val vault: CodeVault,
) : FamilyLinkRepository {
    override val link: Flow<FamilyLink?> =
        dao.observeGroup().distinctUntilChanged().map(::openLink).flowOn(Dispatchers.IO)

    override val peers: Flow<List<SyncPeer>> = dao.observePeers().map { peers -> peers.map(::toPeer) }

    override suspend fun useCode(code: FamilyCode) {
        household.household.first()
        dao.changeCode(vault.seal(code.text))
    }

    override suspend fun leave() = dao.leave()

    override suspend fun identify(member: MemberId) = dao.saveMember(member.value)

    override suspend fun record(peer: SyncPeer) =
        dao.savePeer(SyncPeerEntity(peer.device.value, peer.member?.value, peer.lastSync.epochSecond))

    private fun openLink(group: FamilyGroupEntity?): FamilyLink? {
        val code = group?.sealedCode?.let(vault::open)?.let(FamilyCode::parse) ?: return null
        return FamilyLink(code, group.memberId?.let(::MemberId))
    }

    private fun toPeer(peer: SyncPeerEntity) = SyncPeer(
        device = DeviceId(peer.device),
        member = peer.memberId?.let(::MemberId),
        lastSync = Instant.ofEpochSecond(peer.lastSyncSecond),
    )
}
