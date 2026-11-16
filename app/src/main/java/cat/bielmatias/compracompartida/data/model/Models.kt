package cat.bielmatias.compracompartida.data.model

data class UserProfile(val uid: String, val displayName: String)

data class ShoppingList(
    val id: String,
    val name: String,
    val ownerId: String,
    val memberIds: List<String>
)

data class Category(val id: String, val name: String)

data class Product(
    val id: String,
    val name: String,
    val categoryId: String?,
    val completed: Boolean,
    val tags: List<String>,
    val createdBy: String
)

data class SnapshotData<T>(
    val value: T,
    val fromCache: Boolean = false,
    val pendingWrites: Boolean = false
)

