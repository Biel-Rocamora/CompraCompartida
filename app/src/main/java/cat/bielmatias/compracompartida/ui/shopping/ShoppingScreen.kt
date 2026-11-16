package cat.bielmatias.compracompartida.ui.shopping

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import cat.bielmatias.compracompartida.data.model.Product
import cat.bielmatias.compracompartida.domain.ShoppingLogic
import cat.bielmatias.compracompartida.ui.*
import cat.bielmatias.compracompartida.ui.components.SyncStatus

@Composable
fun ShoppingScreen(state: AppUiState, onEdit: (EditorState) -> Unit, onDelete: (DeleteRequest) -> Unit,
                   onComplete: (Product, Boolean) -> Unit, onRetry: () -> Unit) {
    val list = state.selected ?: return
    val groups = remember(state.categories, state.products) { ShoppingLogic.groups(state.categories, state.products) }
    val completed = state.products.filter { it.completed }.sortedBy { it.name.lowercase() }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(list.name, style = MaterialTheme.typography.headlineLarge)
            Text("${completed.size} de ${state.products.size} productes comprats", Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium)
            if (state.products.isNotEmpty()) LinearProgressIndicator(
                progress = { completed.size.toFloat() / state.products.size }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            SyncStatus(state.pendingWrites > 0 || state.categoriesPending || state.productsPending,
                state.categoriesCached || state.productsCached || !state.categoriesLoaded || !state.productsLoaded)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onEdit(EditorState(EditorKind.Category, listId = list.id)) }) { Text("+ Categoria") }
                if (list.ownerId == state.uid) TextButton(onClick = {
                    onEdit(EditorState(EditorKind.List, id = list.id, name = list.name))
                }) { Text("Canviar nom") }
            }
        }
        if (state.detailError) item { OutlinedButton(onClick = onRetry) { Text("Tornar a carregar") } }
        else if (!state.categoriesLoaded || !state.productsLoaded) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (state.productsLoaded && state.products.isEmpty()) item {
            Text("Encara no hi ha productes. Prem Producte per començar.", Modifier.padding(vertical = 12.dp))
        }
        groups.filter { it.categoryId != null || it.products.isNotEmpty() || state.categories.isEmpty() }.forEach { group ->
            item(key = "category:${group.categoryId}") {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Text(group.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    if (group.categoryId != null) OptionsMenu(
                        label = "Opcions de ${group.name}",
                        onEdit = { onEdit(EditorState(EditorKind.Category, group.categoryId, list.id, group.name)) },
                        onDelete = { onDelete(DeleteRequest(EditorKind.Category, group.categoryId, group.name, list.id)) })
                }
            }
            if (group.products.isEmpty() && group.categoryId != null) item(key = "empty:${group.categoryId}") {
                Text("Sense productes pendents", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
            items(group.products, key = { "product:${it.id}" }) { product ->
                ProductRow(product, onComplete, { onEdit(EditorState(EditorKind.Product, product.id, list.id, product.name, product.categoryId)) },
                    { onDelete(DeleteRequest(EditorKind.Product, product.id, product.name, list.id)) })
            }
        }
        if (completed.isNotEmpty()) {
            item(key = "completed") {
                HorizontalDivider(Modifier.padding(top = 16.dp, bottom = 12.dp))
                Text("Comprats · ${completed.size}", style = MaterialTheme.typography.titleMedium)
                Text("Pots desmarcar-los per tornar-los a comprar.", style = MaterialTheme.typography.bodySmall)
            }
            items(completed, key = { "product:${it.id}" }) { product ->
                ProductRow(product, onComplete,
                    { onEdit(EditorState(EditorKind.Product, product.id, list.id, product.name, product.categoryId)) },
                    { onDelete(DeleteRequest(EditorKind.Product, product.id, product.name, list.id)) })
            }
        }
    }
}

@Composable
private fun ProductRow(product: Product, onComplete: (Product, Boolean) -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = product.completed, onCheckedChange = { onComplete(product, it) }, modifier = Modifier.semantics {
                contentDescription = if (product.completed) "Tornar ${product.name} a pendent" else "Marcar ${product.name} com a comprat"
            })
            Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                Text(product.name, style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (product.completed) TextDecoration.LineThrough else TextDecoration.None)
                if (product.tags.isNotEmpty()) Text(product.tags.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
            }
            OptionsMenu("Opcions de ${product.name}", onEdit, onDelete)
        }
    }
}

@Composable
private fun OptionsMenu(label: String, onEdit: () -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }, modifier = Modifier.semantics { contentDescription = label }) { Text("Opcions") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Editar") }, onClick = { open = false; onEdit() })
            DropdownMenuItem(text = { Text("Eliminar") }, onClick = { open = false; onDelete() })
        }
    }
}
