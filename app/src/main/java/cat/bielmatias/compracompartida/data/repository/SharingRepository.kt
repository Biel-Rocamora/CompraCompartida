package cat.bielmatias.compracompartida.data.repository

import cat.bielmatias.compracompartida.data.model.ShoppingList
import cat.bielmatias.compracompartida.data.model.UserProfile
import cat.bielmatias.compracompartida.domain.Validation
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await

/** La pertinença sempre es modifica sobre el document original de la llista. */
class SharingRepository(private val db: FirebaseFirestore) {
    suspend fun findUser(rawUid: String): UserProfile {
        val uid = Validation.uid(rawUid)
        val profile = db.collection("users").document(uid).get(Source.SERVER).await()
        require(profile.exists()) { "No s'ha trobat cap usuari amb aquest codi." }
        return UserProfile(uid, profile.getString("displayName").orEmpty().ifBlank { uid })
    }

    suspend fun members(list: ShoppingList): List<UserProfile> = coroutineScope {
        list.memberIds.map { uid ->
            async {
                val profile = db.collection("users").document(uid).get(Source.SERVER).await()
                UserProfile(uid, profile.getString("displayName").orEmpty().ifBlank { uid })
            }
        }.awaitAll()
    }

    /** La transacció comprova de nou els límits per evitar invitacions simultànies. */
    suspend fun addMember(listId: String, actorUid: String, rawRecipientUid: String) {
        val recipientUid = Validation.uid(rawRecipientUid)
        val listRef = db.collection("lists").document(listId)
        val profileRef = db.collection("users").document(recipientUid)
        db.runTransaction { transaction ->
            val list = transaction.get(listRef)
            require(list.exists()) { "Aquesta llista ja no existeix." }
            val ownerId = list.getString("ownerId")
            check(ownerId == actorUid) { "Només el propietari pot afegir membres." }
            val memberIds = (list.get("memberIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
            require(recipientUid != ownerId) { "No et pots convidar a tu mateix." }
            require(recipientUid !in memberIds) { "Aquest usuari ja forma part de la llista." }
            require(memberIds.size < 10) { "La llista ja té el màxim de 10 membres." }
            require(transaction.get(profileRef).exists()) { "Aquest usuari no té cap perfil." }
            transaction.update(listRef, mapOf(
                "memberIds" to FieldValue.arrayUnion(recipientUid),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
            Unit
        }.await()
    }

    /** El propietari pot retirar editors; cada editor només pot sortir ell mateix. */
    suspend fun removeMember(listId: String, actorUid: String, rawTargetUid: String) {
        val targetUid = Validation.uid(rawTargetUid)
        val listRef = db.collection("lists").document(listId)
        db.runTransaction { transaction ->
            val list = transaction.get(listRef)
            require(list.exists()) { "Aquesta llista ja no existeix." }
            val ownerId = list.getString("ownerId")
            val memberIds = (list.get("memberIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
            check(actorUid in memberIds) { "Ja no tens accés a la llista." }
            require(targetUid != ownerId) { "No es pot retirar el propietari." }
            check(actorUid == ownerId || actorUid == targetUid) {
                "No tens permís per retirar aquest membre."
            }
            require(targetUid in memberIds) { "Aquest usuari ja no forma part de la llista." }
            transaction.update(listRef, mapOf(
                "memberIds" to FieldValue.arrayRemove(targetUid),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
            Unit
        }.await()
    }
}
