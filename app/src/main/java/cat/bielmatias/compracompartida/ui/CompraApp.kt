package cat.bielmatias.compracompartida.ui

import cat.bielmatias.compracompartida.ui.auth.GoogleAuthScreen
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cat.bielmatias.compracompartida.BuildConfig
import cat.bielmatias.compracompartida.ui.auth.AuthScreen
import cat.bielmatias.compracompartida.ui.components.EditorDialog
import cat.bielmatias.compracompartida.ui.lists.ListsScreen
import cat.bielmatias.compracompartida.ui.profile.ProfileScreen
import cat.bielmatias.compracompartida.ui.shopping.ShoppingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompraApp(viewModel: AppViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.uid != null && (state.showProfile || state.selected != null)) {
        if (state.showProfile) viewModel.showProfile(false) else viewModel.closeList()
    }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (state.uid != null && !state.authBusy) {
                TopAppBar(
                    title = { Text(if (state.showProfile) "El meu perfil" else if (state.selected != null) "La llista" else "CompraCompartida") },
                    navigationIcon = {
                        if (state.showProfile || state.selected != null) {
                            TextButton(onClick = {
                                if (state.showProfile) viewModel.showProfile(false) else viewModel.closeList()
                            }) { Text("Enrere") }
                        }
                    },
                    actions = {
                        if (!state.showProfile) TextButton(onClick = { viewModel.showProfile(true) }) { Text("Perfil") }
                    }
                )
            }
        },
        floatingActionButton = {
            if (state.uid != null && !state.showProfile && !state.authBusy) {
                val listId = state.selected?.id
                ExtendedFloatingActionButton(onClick = {
                    viewModel.edit(EditorState(if (listId == null) EditorKind.List else EditorKind.Product, listId = listId))
                }) { Text(if (listId == null) "+ Nova llista" else "+ Producte") }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            if (BuildConfig.USE_EMULATORS) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Text("Entorn de proves local", Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium)
                }
            }
            state.message?.let { message ->
                Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(message, Modifier.weight(1f).padding(vertical = 10.dp), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = viewModel::dismissMessage) { Text("Tanca") }
                    }
                }
            }
            when {
                state.sessionLoading || state.authBusy && state.uid != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.uid == null -> {
                    if (BuildConfig.USE_EMULATORS) {
                        AuthScreen(
                            busy = state.authBusy,
                            onLogin = viewModel::login,
                            onRegister = viewModel::register,
                            onReset = viewModel::resetPassword,
                            clearMessage = viewModel::dismissMessage
                        )
                    } else {
                        GoogleAuthScreen(
                            busy = state.authBusy,
                            onGoogleToken = viewModel::loginWithGoogle,
                            clearMessage = viewModel::dismissMessage
                        )
                    }
                }
                state.showProfile -> ProfileScreen(state, viewModel::repairProfile, viewModel::logout)
                state.selected == null -> ListsScreen(state, viewModel::openList, viewModel::retryLists)
                else -> ShoppingScreen(state, viewModel::edit, viewModel::requestDelete,
                    viewModel::setCompleted, viewModel::retryDetail)
            }
        }
    }
    state.editor?.let { editor ->
        EditorDialog(editor, state.categories, viewModel::editorName, viewModel::editorCategory,
            viewModel::saveEditor, { viewModel.edit(null) })
    }
    state.deletion?.let { deletion ->
        AlertDialog(
            onDismissRequest = { viewModel.requestDelete(null) },
            title = { Text("Eliminar ${deletion.name}?") },
            text = { Text(if (deletion.kind == EditorKind.Category)
                "Els productes es conservaran a Sense categoria." else "Aquest producte s'eliminarà de la llista.") },
            confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { viewModel.requestDelete(null) }) { Text("Cancel·lar") } }
        )
    }
}

