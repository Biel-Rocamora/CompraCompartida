package cat.bielmatias.compracompartida.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.bielmatias.compracompartida.data.model.Category
import cat.bielmatias.compracompartida.ui.EditorKind
import cat.bielmatias.compracompartida.ui.EditorState

@Composable
fun EditorDialog(editor: EditorState, categories: List<Category>, onName: (String) -> Unit,
                 onCategory: (String?) -> Unit, onSave: () -> Unit, onDismiss: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val noun = when (editor.kind) { EditorKind.List -> "llista"; EditorKind.Category -> "categoria"; EditorKind.Product -> "producte" }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editor.id == null) "Afegir $noun" else "Editar $noun") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(editor.name, onName, label = { Text("Nom") }, singleLine = true,
                    isError = editor.error != null, modifier = Modifier.fillMaxWidth(),
                    supportingText = { editor.error?.let { Text(it) } })
                if (editor.kind == EditorKind.Product) {
                    Text("Categoria", style = MaterialTheme.typography.labelLarge)
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(categories.find { it.id == editor.categoryId }?.name
                                ?: if (editor.categoryId == null) "Sense categoria" else "Categoria no disponible")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text("Sense categoria") }, onClick = { onCategory(null); expanded = false })
                            categories.forEach { category ->
                                DropdownMenuItem(text = { Text(category.name) }, onClick = { onCategory(category.id); expanded = false })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Desar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel·lar") } }
    )
}

