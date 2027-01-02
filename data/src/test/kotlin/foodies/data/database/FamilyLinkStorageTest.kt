package foodies.data.database

import foodies.data.sync.CodeVault
import foodies.data.sync.FakeKeystore
import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLink
import foodies.domain.household.MemberId
import foodies.domain.household.SyncPeer
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FamilyLinkStorageTest {
    @get:Rule
    val storage = TestDatabase()

    @get:Rule
    val keystore = FakeKeystore()

    private val dao = storage.database.familyLinkDao()
    private val family =
        RoomFamilyLinkRepository(dao, RoomHouseholdRepository(storage.database.householdDao()), CodeVault())
    private val code = FamilyCode.random()
    private val ana = MemberId("ana")

    @Test
    fun `AC-52-1 keeps the code protected and who uses the phone`() = databaseTest {
        assertNull(family.link.first())
        family.useCode(code)
        assertEquals(FamilyLink(code), family.link.first())
        family.identify(ana)
        assertEquals(FamilyLink(code, ana), family.link.first())
        assertFalse(code.text in dao.observeGroup().first()?.sealedCode.orEmpty())
    }

    @Test
    fun `AC-41-6 AC-52-4 remembers each phone until the code changes`() = databaseTest {
        family.useCode(code)
        val old = SyncPeer(DeviceId("one"), ana, Instant.ofEpochSecond(1_000))
        val recent = SyncPeer(DeviceId("two"), null, Instant.ofEpochSecond(2_000))
        family.record(old.copy(lastSync = Instant.EPOCH))
        family.record(old)
        family.record(recent)
        assertEquals(listOf(recent, old), family.peers.first())
        val changed = FamilyCode.random()
        family.useCode(changed)
        assertEquals(changed, family.link.first()?.code)
        assertEquals(emptyList(), family.peers.first())
        family.record(old)
        family.leave()
        assertNull(family.link.first())
        assertEquals(emptyList(), family.peers.first())
    }

    @Test
    fun `forgets the family when the phone loses its key`() = databaseTest {
        family.useCode(code)
        keystore.loseKey()
        assertNull(family.link.first())
    }
}
