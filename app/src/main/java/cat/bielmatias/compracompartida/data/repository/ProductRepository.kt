package cat.bielmatias.compracompartida.data.repository

import cat.bielmatias.compracompartida.data.model.Product
import cat.bielmatias.compracompartida.domain.Validation
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ProductRepository(private val db: FirebaseFirestore) {
    private fun collection(listId: String) = db.collection("lists").document(listId).collection("products")

    fun observeProducts(listId: String) = collection(listId).observe { document ->
        Product(document.id, document.getString("name").orEmpty(), document.getString("categoryId"),
            document.getBoolean("completed") ?: false,
            (document.get("tags") as? List<*>)?.filterIsInstance<String>().orEmpty(),
            document.getString("createdBy").orEmpty())
    }

    fun create(listId: String, uid: String, name: String, categoryId: String?): Task<Void> =
        collection(listId).document().set(mapOf(
            "name" to Validation.name(name, 100, "el nom del producte"),
            "categoryId" to categoryId,
            "completed" to false,
            "tags" to emptyList<String>(),
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ))

    fun edit(listId: String, productId: String, name: String, categoryId: String?): Task<Void> =
        collection(listId).document(productId).update(mapOf(
            "name" to Validation.name(name, 100, "el nom del producte"),
            "categoryId" to categoryId,
            "updatedAt" to FieldValue.serverTimestamp()
        ))

    fun setCompleted(listId: String, productId: String, completed: Boolean): Task<Void> =
        collection(listId).document(productId).update(mapOf(
            "completed" to completed,
            "updatedAt" to FieldValue.serverTimestamp()
        ))

    fun updateTags(listId: String, productId: String, tags: List<String>): Task<Void> =
        collection(listId).document(productId).update(mapOf(
            "tags" to Validation.tags(tags),
            "updatedAt" to FieldValue.serverTimestamp()
        ))

    fun delete(listId: String, productId: String): Task<Void> = collection(listId).document(productId).delete()
}

