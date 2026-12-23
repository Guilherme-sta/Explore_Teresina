package br.edu.ifpi.exploreteresina

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

    Column(Modifier.fillMaxSize().background(Color(0xFFF7F5FE)).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(250.dp)) {
            Image(painterResource(R.drawable.encontro_dos_rios), "Encontro dos Rios", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x330E0920), Color(0xC91E1239)))))
            Row(Modifier.align(Alignment.TopStart).padding(start = 22.dp, top = 36.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.app_logo), "", Modifier.size(44.dp).clip(CircleShape))
                Text("Explore Teresina", Modifier.padding(start = 10.dp), color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            }
            Column(Modifier.align(Alignment.BottomStart).padding(start = 24.dp, end = 24.dp, bottom = 42.dp)) {
                Text(if (registering) "Faça parte dessa descoberta" else "Entre para explorar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("Salve lugares e planeje suas visitas.", color = Color.White)
            }
        }
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).offset(y = (-22).dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
          Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (registering) "Criar sua conta" else "Bem-vindo de volta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E1B2E))
        Spacer(Modifier.height(5.dp))
        Text(if (registering) "Preencha os dados para começar." else "Acesse sua conta para continuar.", color = Color(0xFF6B6880))
        Spacer(Modifier.height(20.dp))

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
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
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
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = !busy,
        ) { Text("Continuar com Google") }

        TextButton(enabled = !busy, onClick = { registering = !registering; message = null }) {
            Text(if (registering) "Já tenho conta · Entrar" else "Criar uma conta")
        }
          }
        }
    }
}
