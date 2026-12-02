package cat.bielmatias.compracompartida.ui.sharing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.bielmatias.compracompartida.data.model.UserProfile
import cat.bielmatias.compracompartida.ui.AppUiState

@Composable
fun SharingScreen(
    state: AppUiState,
    onClose: () -> Unit,
    onUidChange: (String) -> Unit,
    onFind: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (UserProfile) -> Unit,
    onLeave: () -> Unit
) {
    val list = state.selected ?: return
    val uid = state.uid ?: return
    val owner = list.ownerId == uid
    val busy = state.sharingBusy || state.sharingLookupBusy
    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        title = { Text(if (owner) "Compartir i membres" else "Membres de la llista") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${list.memberIds.size}/10 membres", style = MaterialTheme.typography.bodySmall)
                if (state.membersLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                state.membersError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                list.memberIds.forEach { memberUid ->
                    val member = state.memberProfiles.find { it.uid == memberUid } ?: UserProfile(memberUid, memberUid)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(member.displayName, style = MaterialTheme.typography.bodyLarge)
                            Text(if (memberUid == list.ownerId) "Propietari" else "Editor",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        if (owner && memberUid != uid) {
                            TextButton(onClick = { onRemove(member) }, enabled = !busy) { Text("Retirar") }
                        }
                    }
                }
                if (owner && list.memberIds.size < 10) {
                    HorizontalDivider()
                    Text("Afegir un usuari pel seu codi", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = state.sharingUid,
                        onValueChange = onUidChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Codi UID del destinatari") },
                        singleLine = true,
                        enabled = !busy
                    )
                    OutlinedButton(onClick = onFind, enabled = !busy && state.sharingUid.isNotBlank()) {
                        Text(if (state.sharingLookupBusy) "Cercant…" else "Comprovar usuari")
                    }
                    state.sharingRecipient?.let { recipient ->
                        Text("Usuari: ${recipient.displayName}")
                        Button(onClick = onAdd, enabled = !busy) {
                            Text(if (state.sharingBusy) "Compartint…" else "Confirmar i compartir")
                        }
                    }
                }
                state.sharingError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                state.sharingNotice?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                if (state.sharingBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (!owner) {
                    HorizontalDivider()
                    OutlinedButton(onClick = onLeave, enabled = !busy) { Text("Sortir de la llista") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose, enabled = !busy) { Text("Tancar") } }
    )
}
