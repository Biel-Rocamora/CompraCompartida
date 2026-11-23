package cat.bielmatias.compracompartida.ui

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestoreException

fun userMessage(error: Throwable): String = when (error) {
    is IllegalArgumentException, is IllegalStateException -> error.message ?: "Revisa els camps."
    is FirebaseNetworkException -> "No hi ha connexió. Revisa la xarxa i torna-ho a provar."
    is FirebaseAuthException -> when (error.errorCode) {
        "ERROR_WEAK_PASSWORD" -> "La contrasenya no compleix la política del projecte."
        "ERROR_EMAIL_ALREADY_IN_USE" -> "No s'ha pogut crear el compte. Prova d'iniciar sessió o recuperar la contrasenya."
        "ERROR_TOO_MANY_REQUESTS" -> "Hi ha massa intents. Espera una estona."
        "ERROR_OPERATION_NOT_ALLOWED" -> "Cal activar l'accés amb correu i contrasenya a Firebase."
        else -> "No s'ha pogut completar l'accés. Revisa les dades i la connexió."
    }
    is FirebaseFirestoreException -> when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "No tens permís per fer aquest canvi."
        FirebaseFirestoreException.Code.UNAVAILABLE -> "No s'ha pogut contactar amb el servidor."
        FirebaseFirestoreException.Code.NOT_FOUND -> "Aquest element ja no existeix. Actualitza la llista."
        else -> "No s'ha pogut completar l'operació. Torna-ho a provar."
    }
    else -> "No s'ha pogut completar l'operació. Torna-ho a provar."
}
