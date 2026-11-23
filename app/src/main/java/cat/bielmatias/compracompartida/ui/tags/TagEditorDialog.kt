package cat.bielmatias.compracompartida.ui.tags

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.bielmatias.compracompartida.ui.TagEditorState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagEditorDialog(
    editor: TagEditorState,
    onInput: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!editor.busy) onDismiss() },
        title = { Text("Etiquetes de ${editor.productName}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Fins a 5 etiquetes de 30 caràcters. Evita noms repetits.", style = MaterialTheme.typography.bodySmall)
                if (editor.tags.isEmpty()) Text("Aquest producte encara no té etiquetes.")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    editor.tags.forEach { tag ->
                        InputChip(
                            selected = true,
                            onClick = { onRemove(tag) },
                            label = { Text("$tag  ×") },
                            enabled = !editor.busy
                        )
                    }
                }
                OutlinedTextField(
                    value = editor.input,
                    onValueChange = onInput,
                    label = { Text("Nova etiqueta") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !editor.busy
                )
                OutlinedButton(onClick = onAdd, enabled = !editor.busy && editor.input.isNotBlank()) {
                    Text("Afegir etiqueta")
                }
                editor.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (editor.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !editor.busy) {
                Text(if (editor.busy) "Desant…" else "Desar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !editor.busy) { Text("Cancel·lar") } }
    )
}
