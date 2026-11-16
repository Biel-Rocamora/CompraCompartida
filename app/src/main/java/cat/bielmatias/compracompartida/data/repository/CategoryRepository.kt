package cat.bielmatias.compracompartida.data.repository

import cat.bielmatias.compracompartida.data.model.Category
import cat.bielmatias.compracompartida.domain.Validation
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CategoryRepository(private val db: FirebaseFirestore) {
    private fun collection(listId: String) = db.collection("lists").document(listId).collection("categories")

    fun observeCategories(listId: String) = collection(listId).observe {
        Category(it.id, it.getString("name").orEmpty())
    }

    fun create(listId: String, name: String): Task<Void> = collection(listId).document().set(mapOf(
        "name" to Validation.name(name, 40, "el nom de la categoria"),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ))

    fun rename(listId: String, categoryId: String, name: String): Task<Void> = collection(listId)
        .document(categoryId).update(mapOf(
            "name" to Validation.name(name, 40, "el nom de la categoria"),
            "updatedAt" to FieldValue.serverTimestamp()
        ))

    fun delete(listId: String, categoryId: String): Task<Void> = collection(listId).document(categoryId).delete()
}

