package cat.bielmatias.compracompartida.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SyncStatus(pending: Boolean, cached: Boolean) {
    Text(
        when { pending -> "Canvis pendents de sincronitzar"; cached -> "Dades locals · esperant el servidor"; else -> "Sincronitzat" },
        style = MaterialTheme.typography.labelMedium,
        color = if (pending || cached) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 6.dp)
    )
}

