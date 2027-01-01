package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.household.FamilyCode
import foodies.domain.household.FamilyLink
import foodies.domain.household.FamilyLinkRepository
import foodies.domain.household.FamilySync
import foodies.domain.household.Household
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.Member
import foodies.domain.household.SyncPeer
import foodies.domain.household.SyncStatus
import foodies.presentation.common.toState
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JoinForm(val text: String = "", val isWrong: Boolean = false)

data class PeerRow(val name: String?, val lastSync: Instant)

data class SharingState(
    val code: String? = null,
    val me: Member? = null,
    val members: List<Member> = emptyList(),
    val peers: List<PeerRow> = emptyList(),
    val status: SyncStatus = SyncStatus.STOPPED,
    val joining: JoinForm? = null,
) {
    val asksIdentity: Boolean get() = code != null && me == null
}

class SharingViewModel(
    private val family: FamilyLinkRepository,
    household: HouseholdRepository,
    sync: FamilySync,
) : ViewModel() {
    private val joining = MutableStateFlow<JoinForm?>(null)

    val state: StateFlow<SharingState> =
        combine(family.link, household.household, family.peers, sync.status, joining, ::stateOf)
            .toState(viewModelScope, SharingState())

    fun create() = use(FamilyCode.random())

    fun startJoining() {
        joining.value = JoinForm()
    }

    fun changeCode(text: String) = joining.update { JoinForm(text) }

    fun stopJoining() {
        joining.value = null
    }

    fun join() {
        val form = joining.value ?: return
        val code = FamilyCode.parse(form.text)
        if (code == null) {
            joining.value = form.copy(isWrong = true)
        } else {
            use(code)
            stopJoining()
        }
    }

    fun identify(member: Member) {
        viewModelScope.launch { family.identify(member.id) }
    }

    fun leave() {
        viewModelScope.launch { family.leave() }
    }

    private fun use(code: FamilyCode) {
        viewModelScope.launch { family.useCode(code) }
    }

    private fun stateOf(
        link: FamilyLink?,
        household: Household,
        peers: List<SyncPeer>,
        status: SyncStatus,
        joining: JoinForm?,
    ): SharingState {
        val names = household.members.associate { it.id to it.name }
        return SharingState(
            code = link?.run { code.text },
            me = household.members.find { it.id == link?.member },
            members = household.members,
            peers = peers.map { PeerRow(names[it.member], it.lastSync) },
            status = status,
            joining = joining,
        )
    }
}
