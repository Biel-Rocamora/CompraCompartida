package cat.bielmatias.compracompartida.data.repository

import cat.bielmatias.compracompartida.data.model.ShoppingList
import cat.bielmatias.compracompartida.domain.Validation
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ListRepository(private val db: FirebaseFirestore) {
    fun observeLists(uid: String) = db.collection("lists")
        .whereArrayContains("memberIds", uid).observe(::mapList)

    fun observeList(listId: String) = db.collection("lists").document(listId).observe(::mapList)

    fun create(uid: String, name: String): Task<Void> = db.collection("lists").document().set(mapOf(
        "name" to Validation.name(name, 60, "el nom de la llista"),
        "ownerId" to uid,
        "memberIds" to listOf(uid),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ))

    fun rename(listId: String, name: String): Task<Void> = db.collection("lists").document(listId).update(mapOf(
        "name" to Validation.name(name, 60, "el nom de la llista"),
        "updatedAt" to FieldValue.serverTimestamp()
    ))

    private fun mapList(document: DocumentSnapshot) = ShoppingList(
        id = document.id,
        name = document.getString("name").orEmpty(),
        ownerId = document.getString("ownerId").orEmpty(),
        memberIds = (document.get("memberIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
    )
}

