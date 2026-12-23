package br.edu.ifpi.exploreteresina

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.launch

private val AuthPurple = androidx.compose.ui.graphics.Color(0xFF6A2BD9)

@Composable
internal fun AuthScreen(auth: FirebaseAuth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var registering by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Explore Teresina", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = AuthPurple)
        Text("Entre para salvar seus lugares favoritos.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))

        if (registering) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; message = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nome") },
                leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Person, null) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
            )
            Spacer(Modifier.height(10.dp))
        }
        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim(); message = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("E-mail") },
            leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Email, null) },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; message = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Senha") },
            leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Lock, null) },
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
        )
        message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 10.dp)) }
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                message = null
                if (email.isBlank() || password.length < 6 || (registering && name.isBlank())) {
                    message = if (registering) "Preencha nome, e-mail e senha com pelo menos 6 caracteres." else "Informe e-mail e senha (mínimo de 6 caracteres)."
                } else {
                    busy = true
                    val task = if (registering) auth.createUserWithEmailAndPassword(email, password) else auth.signInWithEmailAndPassword(email, password)
                    task.addOnCompleteListener { result ->
                        if (result.isSuccessful && registering) {
                            val profile = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
                            auth.currentUser?.updateProfile(profile)?.addOnCompleteListener { update ->
                                busy = false
                                if (!update.isSuccessful) message = "A conta foi criada, mas o nome não pôde ser salvo."
                            } ?: run { busy = false }
                        } else {
                            busy = false
                            if (!result.isSuccessful) message = result.exception?.localizedMessage ?: "Não foi possível autenticar. Tente novamente."
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
        ) {
            if (busy) CircularProgressIndicator()
            else Text(if (registering) "Criar conta" else "Entrar")
        }

        if (!registering) {
            TextButton(
                enabled = !busy && email.isNotBlank(),
                onClick = {
                    auth.sendPasswordResetEmail(email).addOnCompleteListener { result ->
                        message = if (result.isSuccessful) "Se esse e-mail estiver cadastrado, você receberá instruções para redefinir a senha." else result.exception?.localizedMessage ?: "Não foi possível enviar o e-mail."
                    }
                },
            ) { Text("Esqueci minha senha") }
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                busy = true
                message = null
                scope.launch {
                    try {
                        val googleOption = GetGoogleIdOption.Builder()
                            .setServerClientId(context.getString(R.string.default_web_client_id))
                            .setFilterByAuthorizedAccounts(false)
                            .setAutoSelectEnabled(false)
                            .build()
                        val request = GetCredentialRequest.Builder()
                            .addCredentialOption(googleOption)
                            .build()
                        val credential = CredentialManager.create(context).getCredential(context, request).credential
                        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                            val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                            auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).addOnCompleteListener { result ->
                                busy = false
                                if (!result.isSuccessful) message = result.exception?.localizedMessage ?: "Não foi possível entrar com Google."
                            }
                        } else {
                            busy = false
                            message = "O Google não retornou uma credencial de ID válida."
                        }
                    } catch (error: Exception) {
                        busy = false
                        message = error.localizedMessage ?: "O login Google foi cancelado ou falhou."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
        ) { Text("Continuar com Google") }

        TextButton(enabled = !busy, onClick = { registering = !registering; message = null }) {
            Text(if (registering) "Já tenho conta · Entrar" else "Criar uma conta")
        }
    }
}
