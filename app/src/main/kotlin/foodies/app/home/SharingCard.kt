package foodies.app.home

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ErrorNote
import foodies.app.common.Note
import foodies.app.common.Permission
import foodies.app.common.momentText
import foodies.app.common.rememberPermission
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.domain.household.SyncStatus
import foodies.presentation.home.SharingState
import foodies.presentation.home.SharingViewModel

internal enum class SharingStep { NONE, SHOW_CODE, CHANGE_CODE, LEAVE }

private val statusLabels = mapOf(
    SyncStatus.STOPPED to R.string.sync_stopped,
    SyncStatus.SEARCHING to R.string.sync_searching,
    SyncStatus.CONNECTED to R.string.sync_connected,
    SyncStatus.UNREACHABLE to R.string.sync_unreachable,
)

@Composable
private fun rememberLocalNetwork(): Permission =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
        rememberPermission(Manifest.permission.ACCESS_LOCAL_NETWORK)
    } else {
        Permission(isGranted = true, isDenied = false) {}
    }

@Composable
fun SharingCard(state: SharingState, viewModel: SharingViewModel) {
    val network = rememberLocalNetwork()
    var step by rememberSaveable { mutableStateOf(SharingStep.NONE) }
    FoodiesCard {
        Text(stringResource(R.string.share_family), style = MaterialTheme.typography.titleMedium)
        if (state.code == null) {
            NotSharing(
                onCreate = {
                    network.request()
                    viewModel.create()
                },
                onJoin = {
                    network.request()
                    viewModel.startJoining()
                },
            )
        } else {
            if (state.asksIdentity) Identity(state, viewModel)
            Connection(state, network)
            SharingActions { step = it }
        }
    }
    state.code?.let { SharingSheet(step, it, viewModel) { step = SharingStep.NONE } }
    state.joining?.let { JoinSheet(it, viewModel) }
}

@Composable
private fun NotSharing(onCreate: () -> Unit, onJoin: () -> Unit) {
    Note(stringResource(R.string.share_family_detail))
    FoodiesButton(stringResource(R.string.create_family), onCreate, Modifier.fillMaxWidth())
    SecondaryButton(R.string.join_family, onJoin)
}

@Composable
private fun Identity(state: SharingState, viewModel: SharingViewModel) {
    Text(stringResource(R.string.who_are_you), style = MaterialTheme.typography.titleMedium)
    state.members.forEach { member -> FoodiesListItem(member.name, { viewModel.identify(member) }) }
    Note(stringResource(R.string.who_are_you_detail))
}

@Composable
private fun Connection(state: SharingState, network: Permission) {
    state.me?.let { Note(stringResource(R.string.this_phone, it.name)) }
    if (network.isGranted) {
        Note(stringResource(statusLabels.getValue(state.status)))
    } else {
        ErrorNote(stringResource(R.string.network_denied))
        SecondaryButton(R.string.allow_network, network.request)
    }
    state.peers.forEach { peer ->
        val name = peer.name ?: stringResource(R.string.unknown_phone)
        Note(stringResource(R.string.last_sync, name, momentText(peer.lastSync)))
    }
}

@Composable
private fun SharingActions(onStep: (SharingStep) -> Unit) {
    FoodiesButton(stringResource(R.string.show_code), { onStep(SharingStep.SHOW_CODE) }, Modifier.fillMaxWidth())
    SecondaryButton(R.string.change_family_code) { onStep(SharingStep.CHANGE_CODE) }
    SecondaryButton(R.string.leave_family) { onStep(SharingStep.LEAVE) }
}

@Composable
internal fun SecondaryButton(text: Int, onClick: () -> Unit) =
    FoodiesButton(stringResource(text), onClick, Modifier.fillMaxWidth(), ButtonStyle.SECONDARY)
