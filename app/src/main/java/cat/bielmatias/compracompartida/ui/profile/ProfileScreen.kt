package cat.bielmatias.compracompartida.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import cat.bielmatias.compracompartida.ui.AppUiState

@Suppress("DEPRECATION")
@Composable
fun ProfileScreen(state: AppUiState, onRepair: () -> Unit, onLogout: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(state.displayName.ifBlank { "El meu compte" }, style = MaterialTheme.typography.headlineLarge)
        Text(state.email)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("El meu codi", style = MaterialTheme.typography.titleMedium)
                SelectionContainer { Text(state.uid.orEmpty(), style = MaterialTheme.typography.bodyMedium) }
                OutlinedButton(onClick = { clipboard.setText(AnnotatedString(state.uid.orEmpty())); copied = true }) {
                    Text(if (copied) "Codi copiat" else "Copiar codi")
                }
                Text("Aquest codi identifica el teu compte. No és una contrasenya.", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (!state.profileReady) {
            Text("El perfil encara no està confirmat al servidor.")
            OutlinedButton(onClick = onRepair, enabled = !state.profileBusy) {
                Text(if (state.profileBusy) "Comprovant perfil…" else "Sincronitzar perfil")
            }
        }
        OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) { Text("Tancar sessió") }
        Text("Biel i Matias · DevChallenge2", style = MaterialTheme.typography.bodySmall)
    }
    if (confirmLogout) AlertDialog(onDismissRequest = { confirmLogout = false }, title = { Text("Tancar la sessió?") },
        text = { Text("Podràs recuperar les teves llistes tornant a entrar amb aquest compte.") },
        confirmButton = { TextButton(onClick = { confirmLogout = false; onLogout() }) { Text("Sortir") } },
        dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel·lar") } })
}

