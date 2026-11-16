package cat.bielmatias.compracompartida.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cat.bielmatias.compracompartida.R

@Composable
fun AuthScreen(
    busy: Boolean,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onReset: (String) -> Unit,
    clearMessage: () -> Unit
) {
    var mode by rememberSaveable { mutableStateOf("login") }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    // Mantinc les contrasenyes només en memòria.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    fun changeMode(value: String) { mode = value; password = ""; confirmation = ""; clearMessage() }
    BackHandler(enabled = mode != "login" && !busy) { changeMode("login") }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(painterResource(R.drawable.ic_launcher), contentDescription = null, modifier = Modifier.size(60.dp))
        Text("CompraCompartida", style = MaterialTheme.typography.headlineMedium)
        Text(when (mode) { "register" -> "Crea el teu compte"; "reset" -> "Recupera la contrasenya"; else -> "Entra i organitza la teva compra" },
            style = MaterialTheme.typography.titleMedium)
        Text("Les teves llistes, categories i productes en un mateix lloc.", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (mode == "register") OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom") },
            singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correu electrònic") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true,
            enabled = !busy, modifier = Modifier.fillMaxWidth())
        if (mode != "reset") {
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contrasenya") },
                singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { TextButton(onClick = { visible = !visible }) { Text(if (visible) "Amaga" else "Mostra") } })
        }
        if (mode == "register") {
            OutlinedTextField(value = confirmation, onValueChange = { confirmation = it }, label = { Text("Repeteix la contrasenya") },
                singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), visualTransformation = PasswordVisualTransformation())
            Text("Almenys 6 caràcters. El servidor pot aplicar requisits addicionals.", style = MaterialTheme.typography.bodySmall)
        }
        Button(onClick = {
            when (mode) { "register" -> onRegister(name, email, password, confirmation); "reset" -> onReset(email); else -> onLogin(email, password) }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(when (mode) { "register" -> "Crear compte"; "reset" -> "Enviar instruccions"; else -> "Entrar" })
        }
        if (mode == "login") {
            TextButton(onClick = { changeMode("reset") }, enabled = !busy, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("He oblidat la contrasenya")
            }
            OutlinedButton(onClick = { changeMode("register") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Crear un compte")
            }
        } else TextButton(onClick = { changeMode("login") }, enabled = !busy) { Text("Tornar a l'inici de sessió") }
    }
}

