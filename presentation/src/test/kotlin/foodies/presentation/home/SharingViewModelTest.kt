package foodies.presentation.home

import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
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
    private val viewModel = SharingViewModel(family, FakeHouseholdRepository(ana, leo), sync)
    private val state get() = viewModel.state.value

    @Test
    fun `AC-52-1 AC-52-4 creates a family and asks who uses the phone`() = observing(viewModel.state) {
        assertFalse(state.asksIdentity)
        viewModel.create()
        val first = assertNotNull(state.code)
        assertTrue(state.asksIdentity)
        assertEquals(listOf(ana, leo), state.members)
        viewModel.identify(ana)
        assertEquals(ana, state.me)
        assertFalse(state.asksIdentity)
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
        assertEquals(listOf(PeerRow("Leo", Instant.EPOCH), PeerRow(null, Instant.EPOCH)), state.peers)
        assertEquals(SyncStatus.CONNECTED, state.status)
    }
}
