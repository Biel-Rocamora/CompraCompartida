package cat.bielmatias.compracompartida.ui.shopping

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShoppingScreen(state: AppUiState, onEdit: (EditorState) -> Unit, onDelete: (DeleteRequest) -> Unit,
                   onComplete: (Product, Boolean) -> Unit, onRetry: () -> Unit,
                   onSharing: () -> Unit, onTags: (Product) -> Unit) {
    val list = state.selected ?: return
    var selectedTag by remember(list.id) { mutableStateOf<String?>(null) }
    val tags = remember(state.products) { ShoppingLogic.availableTags(state.products) }
    val filtered = remember(state.products, selectedTag) { ShoppingLogic.filterByTag(state.products, selectedTag) }
    val groups = remember(state.categories, filtered) { ShoppingLogic.groups(state.categories, filtered) }
    val completed = filtered.filter { it.completed }.sortedBy { it.name.lowercase() }
    val totalCompleted = state.products.count { it.completed }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(list.name, style = MaterialTheme.typography.headlineLarge)
            Text("$totalCompleted de ${state.products.size} productes comprats (tota la llista)", Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium)
            if (state.products.isNotEmpty()) LinearProgressIndicator(
                progress = { totalCompleted.toFloat() / state.products.size }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            SyncStatus(state.pendingWrites > 0 || state.categoriesPending || state.productsPending,
                state.categoriesCached || state.productsCached || !state.categoriesLoaded || !state.productsLoaded)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onEdit(EditorState(EditorKind.Category, listId = list.id)) }) { Text("+ Categoria") }
                OutlinedButton(onClick = onSharing) { Text(if (list.ownerId == state.uid) "Compartir" else "Membres") }
                if (list.ownerId == state.uid) TextButton(onClick = {
                    onEdit(EditorState(EditorKind.List, id = list.id, name = list.name))
                }) { Text("Canviar nom") }
            }
        }
        if (tags.isNotEmpty() || selectedTag != null) item(key = "tags-filter") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Filtrar per etiqueta", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = selectedTag == null, onClick = { selectedTag = null }, label = { Text("Totes") }) }
                    items(tags, key = { it.lowercase() }) { tag ->
                        FilterChip(selected = selectedTag?.equals(tag, ignoreCase = true) == true,
                            onClick = { selectedTag = tag }, label = { Text(tag) })
                    }
                }
            }
        }
        if (state.detailError) item { OutlinedButton(onClick = onRetry) { Text("Tornar a carregar") } }
        else if (!state.categoriesLoaded || !state.productsLoaded) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (state.productsLoaded && state.products.isEmpty()) item {
            Text("Encara no hi ha productes. Prem Producte per començar.", Modifier.padding(vertical = 12.dp))
        }
        if (state.productsLoaded && selectedTag != null && filtered.isEmpty()) item {
            Text("Sense resultats per a l'etiqueta seleccionada.")
        }
        groups.filter { group ->
            if (selectedTag == null) group.categoryId != null || group.products.isNotEmpty() || state.categories.isEmpty()
            else group.products.isNotEmpty()
        }.forEach { group ->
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
                    { onDelete(DeleteRequest(EditorKind.Product, product.id, product.name, list.id)) }, { onTags(product) })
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
                    { onDelete(DeleteRequest(EditorKind.Product, product.id, product.name, list.id)) }, { onTags(product) })
            }
        }
    }
}

@Composable
private fun ProductRow(product: Product, onComplete: (Product, Boolean) -> Unit, onEdit: () -> Unit,
                       onDelete: () -> Unit, onTags: () -> Unit) {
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
            OptionsMenu("Opcions de ${product.name}", onEdit, onDelete, onTags)
        }
    }
}

@Composable
private fun OptionsMenu(label: String, onEdit: () -> Unit, onDelete: () -> Unit,
                        onTags: (() -> Unit)? = null) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }, modifier = Modifier.semantics { contentDescription = label }) { Text("Opcions") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Editar") }, onClick = { open = false; onEdit() })
            if (onTags != null) DropdownMenuItem(text = { Text("Editar etiquetes") },
                onClick = { open = false; onTags() })
            DropdownMenuItem(text = { Text("Eliminar") }, onClick = { open = false; onDelete() })
        }
    }
}
