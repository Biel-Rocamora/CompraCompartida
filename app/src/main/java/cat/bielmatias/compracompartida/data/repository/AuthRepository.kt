package cat.bielmatias.compracompartida.data.repository

import cat.bielmatias.compracompartida.data.model.UserProfile
import cat.bielmatias.compracompartida.domain.Validation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth, private val db: FirebaseFirestore) {
    fun session(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun login(email: String, password: String) {
        require(password.isNotEmpty()) { "Escriu la contrasenya." }
        auth.signInWithEmailAndPassword(Validation.email(email), password).await()
    }

    suspend fun register(name: String, email: String, password: String, confirmation: String) {
        val displayName = Validation.name(name, 40, "el teu nom")
        Validation.registrationPassword(password, confirmation)
        val user = auth.createUserWithEmailAndPassword(Validation.email(email), password).await().user
            ?: error("No s'ha pogut crear el compte.")
        user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(displayName).build()).await()
        ensureProfile(user, displayName)
        db.collection("users").document(user.uid).update("displayName", displayName).await()
    }

    suspend fun ensureProfile(user: FirebaseUser, preferredName: String? = null): UserProfile {
        val reference = db.collection("users").document(user.uid)
        val name = preferredName ?: user.displayName?.takeIf { it.isNotBlank() } ?: "Usuari"
        // Recupero també els registres que han quedat a mitges.
        return db.runTransaction { transaction ->
            val snapshot = transaction.get(reference)
            if (!snapshot.exists()) {
                transaction.set(reference, mapOf("displayName" to name, "createdAt" to FieldValue.serverTimestamp()))
            }
            UserProfile(user.uid, snapshot.getString("displayName") ?: name)
        }.await()
    }

    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(Validation.email(email)).await()
    }

    fun logout() = auth.signOut()
}

