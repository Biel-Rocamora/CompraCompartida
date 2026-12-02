package cat.bielmatias.compracompartida.ui.auth

import android.annotation.SuppressLint
import android.content.MutableContextWrapper
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import cat.bielmatias.compracompartida.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@SuppressLint("DiscouragedApi")
@Composable
fun GoogleAuthScreen(
    busy: Boolean,
    onGoogleToken: (String) -> Unit,
    clearMessage: () -> Unit
) {

    // Obtenim el context i els recursos de l'aplicació
    val context = LocalContext.current
    val resources = LocalResources.current

    val scope = rememberCoroutineScope()

    // Creem el gestor de credencials de Google
    val manager = remember(context) {
        CredentialManager.create(context)
    }

    // Variables per controlar l'estat de la pantalla
    var selecting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val loading = busy || selecting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 32.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Icona de l'aplicació
        Image(
            painter = painterResource(R.drawable.ic_launcher),
            contentDescription = null,
            modifier = Modifier.size(60.dp)
        )

        // Nom de l'aplicació
        Text(
            text = "CompraCompartida",
            style = MaterialTheme.typography.headlineMedium
        )

        // Títol del login
        Text(
            text = "Entra amb el teu compte de Google",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Organitza la compra i comparteix les teves llistes.",
            style = MaterialTheme.typography.bodyMedium
        )

        // Mostrem els possibles errors
        error?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Botó per iniciar sessió
        OutlinedButton(
            enabled = !loading,

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),

            onClick = {

                if (!loading) {

                    error = null
                    clearMessage()
                    selecting = true

                    scope.launch {

                        try {

                            // Busquem la configuració de Google
                            val clientIdResource = resources.getIdentifier(
                                "default_web_client_id",
                                "string",
                                context.packageName
                            )

                            if (clientIdResource == 0) {

                                error = "Falta configurar l'accés amb Google."

                            } else {

                                // CORRECCIÓ:
                                // Utilitzem resources en lloc de context.getString
                                val clientId = resources.getString(
                                    clientIdResource
                                )

                                // Permetem tornar a seleccionar el compte
                                manager.clearCredentialState(
                                    ClearCredentialStateRequest()
                                )

                                // Preparem l'inici de sessió amb Google
                                val option = GetSignInWithGoogleOption
                                    .Builder(clientId)
                                    .build()

                                val request = GetCredentialRequest.Builder()
                                    .addCredentialOption(option)
                                    .build()

                                // Obtenim les credencials de l'usuari
                                val result = manager.getCredential(
                                    context = MutableContextWrapper(context),
                                    request = request
                                )

                                val credential = result.credential

                                // Comprovem que les credencials siguin correctes
                                if (
                                    credential is CustomCredential &&
                                    credential.type ==
                                    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                ) {

                                    val googleCredential =
                                        GoogleIdTokenCredential.createFrom(
                                            credential.data
                                        )

                                    // Enviem el token a Firebase
                                    onGoogleToken(googleCredential.idToken)

                                } else {

                                    error =
                                        "Google no ha retornat un compte vàlid."
                                }
                            }

                        } catch (_: GetCredentialCancellationException) {

                            error = null

                        } catch (_: NoCredentialException) {

                            error =
                                "No s'ha pogut obtenir un compte de Google."

                        } catch (cancelled: CancellationException) {

                            throw cancelled

                        } catch (_: Exception) {

                            error =
                                "No s'ha pogut iniciar sessió amb Google. Torna-ho a provar."

                        } finally {

                            selecting = false
                        }
                    }
                }
            }
        ) {

            if (loading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )

            } else {

                Text("Continuar amb Google")
            }
        }
    }
}