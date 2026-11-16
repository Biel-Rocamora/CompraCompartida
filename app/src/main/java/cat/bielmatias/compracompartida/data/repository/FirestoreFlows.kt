package cat.bielmatias.compracompartida.data.repository

import cat.bielmatias.compracompartida.data.model.SnapshotData
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

internal fun <T> Query.observe(mapper: (DocumentSnapshot) -> T): Flow<SnapshotData<List<T>>> = callbackFlow {
    val registration = addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
        if (error != null) close(error)
        else if (snapshot != null) {
            trySend(SnapshotData(snapshot.documents.map(mapper), snapshot.metadata.isFromCache,
                snapshot.metadata.hasPendingWrites()))
        }
    }
    awaitClose { registration.remove() }
}

internal fun <T> DocumentReference.observe(mapper: (DocumentSnapshot) -> T): Flow<SnapshotData<T?>> = callbackFlow {
    val registration = addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
        if (error != null) close(error)
        else if (snapshot != null) {
            trySend(SnapshotData(if (snapshot.exists()) mapper(snapshot) else null,
                snapshot.metadata.isFromCache, snapshot.metadata.hasPendingWrites()))
        }
    }
    awaitClose { registration.remove() }
}

