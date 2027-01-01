package foodies.domain.household

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FamilySharingTest {
    @Test
    fun `AC-52-1 a new link does not know who uses the phone`() {
        val link = FamilyLink(FamilyCode.random())
        assertNull(link.member)
        assertEquals(MemberId("ana"), link.copy(member = MemberId("ana")).member)
    }

    @Test
    fun `AC-41-6 a phone keeps its last sync`() {
        val peer = SyncPeer(DeviceId("one"), member = null, lastSync = Instant.EPOCH)
        assertEquals(Instant.EPOCH, peer.lastSync)
        assertEquals(MemberId("ana"), peer.copy(member = MemberId("ana")).member)
        assertEquals(DeviceId("one"), peer.device)
        assertEquals(SyncStatus.STOPPED, SyncStatus.entries.first())
    }
}
