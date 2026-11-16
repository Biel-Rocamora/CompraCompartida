package cat.bielmatias.compracompartida.ui.lists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.bielmatias.compracompartida.data.model.ShoppingList
import cat.bielmatias.compracompartida.ui.AppUiState
import cat.bielmatias.compracompartida.ui.components.SyncStatus

@Composable
fun ListsScreen(state: AppUiState, onOpen: (ShoppingList) -> Unit, onRetry: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Les teves llistes", style = MaterialTheme.typography.headlineLarge)
            Text("Tria una llista o crea'n una de nova.", Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!state.listsLoading && !state.listsError) SyncStatus(state.pendingWrites > 0 || state.listsPending, state.listsCached)
        }
        if (state.listsLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (state.listsError) item {
            OutlinedButton(onClick = onRetry) { Text("Tornar a carregar les llistes") }
        }
        if (state.lists.isEmpty() && !state.listsLoading && !state.listsError) item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Comença la primera compra", style = MaterialTheme.typography.titleLarge)
                    Text("Prem Nova llista. Després hi podràs afegir categories i productes.")
                }
            }
        }
        items(state.lists, key = { it.id }) { list ->
            ElevatedCard(onClick = { onOpen(list) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(list.name, style = MaterialTheme.typography.titleLarge)
                    Text(if (list.ownerId == state.uid) "Meva" else "Compartida", color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge)
                    Text("${list.memberIds.size} ${if (list.memberIds.size == 1) "membre" else "membres"} · Obrir llista",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

