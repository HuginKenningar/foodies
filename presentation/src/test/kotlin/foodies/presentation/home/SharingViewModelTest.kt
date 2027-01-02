package foodies.presentation.home

import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.SyncPeer
import foodies.domain.household.SyncStatus
import foodies.presentation.FakeFamilyLinkRepository
import foodies.presentation.FakeFamilySync
import foodies.presentation.FakeHouseholdRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.ana
import foodies.presentation.leo
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SharingViewModelTest : ViewModelTest() {
    private val family = FakeFamilyLinkRepository()
    private val sync = FakeFamilySync()
    private val household = FakeHouseholdRepository(ana, leo)
    private val viewModel = SharingViewModel(family, household, sync) { "new" }
    private val state get() = viewModel.state.value

    @Test
    fun `AC-52-1 AC-52-4 creates a family and asks who uses the phone`() = observing(viewModel.state) {
        assertFalse(state.asksName)
        viewModel.create()
        val first = assertNotNull(state.code)
        assertTrue(state.asksName)
        assertEquals(listOf(ana, leo), state.members)
        viewModel.identify(ana)
        assertEquals(ana, state.me)
        assertFalse(state.asksName)
        viewModel.create()
        assertNotEquals(first, state.code)
        viewModel.leave()
        assertNull(state.code)
    }

    @Test
    fun `AC-52-6 joins with a written code`() = observing(viewModel.state) {
        val code = FamilyCode.random()
        viewModel.join()
        viewModel.startJoining()
        viewModel.join()
        assertEquals(JoinForm(isWrong = true), state.joining)
        viewModel.changeCode(code.text.lowercase())
        assertEquals(false, state.joining?.isWrong)
        viewModel.join()
        assertNull(state.joining)
        assertEquals(code.text, state.code)
    }

    @Test
    fun `AC-41-6 shows the last sync with each person`() = observing(viewModel.state) {
        family.record(SyncPeer(DeviceId("one"), leo.id, Instant.EPOCH))
        family.record(SyncPeer(DeviceId("two"), null, Instant.EPOCH))
        sync.status.value = SyncStatus.CONNECTED
        sync.connected.value = setOf(DeviceId("one"))
        assertEquals(listOf(PeerRow("Leo", Instant.EPOCH, isConnected = true), PeerRow(null, Instant.EPOCH, isConnected = false)), state.peers)
        assertEquals(SyncStatus.CONNECTED, state.status)
    }

    @Test
    fun `AC-52-1 AC-52-8 writes a new name or finds the same person`() = observing(viewModel.state) {
        viewModel.create()
        viewModel.changeName(" ")
        viewModel.saveName()
        assertNull(state.me)
        viewModel.changeName(" LEO ")
        viewModel.saveName()
        assertEquals(leo, state.me)
        viewModel.changeName("Eva ")
        viewModel.saveName()
        assertEquals(Member(MemberId("new"), "Eva"), state.me)
        assertEquals(listOf("Ana", "Eva", "Leo"), state.members.map { it.name })
    }

    @Test
    fun `AC-52-7 insists on the name while it is missing`() = observing(viewModel.state) {
        family.useCode(FamilyCode.random())
        assertTrue(state.asksName)
        viewModel.postponeName()
        assertFalse(state.asksName)
        assertTrue(state.lacksName)
        viewModel.askName()
        assertTrue(state.asksName)
    }
}
