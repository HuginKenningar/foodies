package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.food.normalizeForSearch
import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLink
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.FamilySync
import foodies.domain.household.Household
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.SyncPeer
import foodies.domain.household.SyncStatus
import foodies.presentation.common.toState
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JoinForm(val text: String = "", val isWrong: Boolean = false)

data class PeerRow(val name: String?, val lastSync: Instant, val isConnected: Boolean)

data class SharingState(
    val code: String? = null,
    val me: Member? = null,
    val members: List<Member> = emptyList(),
    val peers: List<PeerRow> = emptyList(),
    val status: SyncStatus = SyncStatus.STOPPED,
    val joining: JoinForm? = null,
    val name: String = "",
    val isPostponed: Boolean = false,
) {
    val lacksName: Boolean get() = code != null && me == null

    val asksName: Boolean get() = lacksName && !isPostponed
}

private data class SharingInput(
    val joining: JoinForm? = null,
    val name: String = "",
    val isPostponed: Boolean = false,
)

private data class Connection(val status: SyncStatus, val devices: Set<DeviceId>)

class SharingViewModel(
    private val family: FamilyLinkRepository,
    private val household: HouseholdRepository,
    sync: FamilySync,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {
    private val input = MutableStateFlow(SharingInput())
    private val connection = combine(sync.status, sync.connected, ::Connection)

    val state: StateFlow<SharingState> =
        combine(family.link, household.household, family.peers, connection, input, ::stateOf)
            .toState(viewModelScope, SharingState())

    fun create() = use(FamilyCode.random())

    fun startJoining() = show(JoinForm())

    fun changeCode(text: String) = show(JoinForm(text))

    fun stopJoining() = show(null)

    fun join() {
        val form = input.value.joining ?: return
        val code = FamilyCode.parse(form.text)
        if (code == null) {
            show(form.copy(isWrong = true))
        } else {
            use(code)
            stopJoining()
        }
    }

    fun changeName(name: String) = input.update { it.copy(name = name) }

    fun askName() = input.update { it.copy(isPostponed = false) }

    fun postponeName() = input.update { it.copy(isPostponed = true) }

    fun saveName() {
        val name = input.value.name.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            val known = household.household.first().members.find { normalizeForSearch(it.name) == normalizeForSearch(name) }
            val member = known ?: Member(MemberId(newId()), name)
            if (known == null) household.change { it.save(member) }
            family.identify(member.id)
        }
    }

    fun identify(member: Member) {
        viewModelScope.launch { family.identify(member.id) }
    }

    fun leave() {
        viewModelScope.launch { family.leave() }
    }

    private fun show(form: JoinForm?) = input.update { it.copy(joining = form) }

    private fun use(code: FamilyCode) {
        askName()
        viewModelScope.launch { family.useCode(code) }
    }

    private fun stateOf(
        link: FamilyLink?,
        household: Household,
        peers: List<SyncPeer>,
        connection: Connection,
        input: SharingInput,
    ): SharingState {
        val names = household.members.associate { it.id to it.name }
        return SharingState(
            code = link?.run { code.text },
            me = household.members.find { it.id == link?.member },
            members = household.members,
            peers = peers.map { PeerRow(names[it.member], it.lastSync, it.device in connection.devices) },
            status = connection.status,
            joining = input.joining,
            name = input.name,
            isPostponed = input.isPostponed,
        )
    }
}
