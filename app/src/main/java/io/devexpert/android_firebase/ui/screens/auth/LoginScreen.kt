package io.devexpert.android_firebase.ui.screens.auth

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.navigation.NavController
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.crashlytics.FirebaseCrashlytics
import io.devexpert.android_firebase.R
import io.devexpert.android_firebase.ui.navigation.Routes
import io.devexpert.android_firebase.ui.theme.Purple40
import io.devexpert.android_firebase.utils.AnalyticsManager
import io.devexpert.android_firebase.utils.AuthManager
import io.devexpert.android_firebase.utils.AuthRes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(analytics: AnalyticsManager, navigation: NavController) {
    analytics.logScreenView(screenName = Routes.Login.route)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authManager = remember { AuthManager() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isEmailLoading by remember { mutableStateOf(false) }
    var isGuestLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_firebase),
                contentDescription = "Firebase",
                modifier = Modifier.size(90.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Firebase Android",
                style = TextStyle(fontSize = 28.sp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            TextField(
                label = { Text(text = "Correo electrónico") },
                value = email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                onValueChange = { email = it }
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextField(
                label = { Text(text = "Contraseña") },
                value = password,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                onValueChange = { password = it }
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(modifier = Modifier.padding(horizontal = 40.dp)) {
                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Ingresa correo y contraseña", Toast.LENGTH_SHORT).show()
                        } else {
                            isEmailLoading = true
                            scope.launch {
                                when (val result = authManager.signInWithEmail(email.trim(), password.trim())) {
                                    is AuthRes.Success -> {
                                        isEmailLoading = false
                                        analytics.logButtonClicked("Login: Correo Exitoso")
                                        navigation.navigate(Routes.Home.route) {
                                            popUpTo(Routes.Login.route) { inclusive = true }
                                        }
                                    }
                                    is AuthRes.Error -> {
                                        isEmailLoading = false
                                        Toast.makeText(context, result.errorMessage, Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isEmailLoading,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isEmailLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text(text = "INICIAR SESIÓN")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            ClickableText(
                text = AnnotatedString("¿Olvidaste tu contraseña?"),
                onClick = {
                    navigation.navigate(Routes.ForgotPassword.route)
                    analytics.logButtonClicked("Click: ¿Olvidaste tu contraseña?")
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default,
                    textDecoration = TextDecoration.Underline,
                    color = Purple40
                )
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "-------- o --------", style = TextStyle(color = Color.Gray))
            Spacer(modifier = Modifier.height(20.dp))
            SocialMediaButton(
                onClick = {
                    if (!isGuestLoading) {
                        isGuestLoading = true
                        scope.launch {
                            when (val result = authManager.signInAnonymously()) {
                                is AuthRes.Success -> {
                                    isGuestLoading = false
                                    analytics.logButtonClicked("Login: Modo Invitado Exitoso")
                                    navigation.navigate(Routes.Home.route) {
                                        popUpTo(Routes.Login.route) { inclusive = true }
                                    }
                                }
                                is AuthRes.Error -> {
                                    isGuestLoading = false
                                    Toast.makeText(context, result.errorMessage, Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                },
                text = if (isGuestLoading) "Iniciando como invitado..." else "Continuar como invitado",
                icon = R.drawable.ic_incognito,
                color = Color(0xFF363636),
                isLoading = isGuestLoading
            )
            Spacer(modifier = Modifier.height(12.dp))
            SocialMediaButton(
                onClick = {
                    if (!isGoogleLoading) {
                        isGoogleLoading = true
                        launchGoogleSignIn(
                            context = context,
                            scope = scope,
                            authManager = authManager,
                            analytics = analytics,
                            onSuccess = {
                                isGoogleLoading = false
                                navigation.navigate(Routes.Home.route) {
                                    popUpTo(Routes.Login.route) { inclusive = true }
                                }
                            },
                            onError = { errorMsg ->
                                isGoogleLoading = false
                                Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                },
                text = if (isGoogleLoading) "Iniciando con Google..." else "Continuar con Google",
                icon = R.drawable.ic_google,
                color = Color(0xFFF1F1F1),
                isLoading = isGoogleLoading
            )
            Spacer(modifier = Modifier.height(25.dp))
            ClickableText(
                text = AnnotatedString("Forzar cierre Crashlytics"),
                onClick = {
                    val crashlytics = FirebaseCrashlytics.getInstance()
                    crashlytics.setCustomKey("pruebaClave", "valor de la prueba clave")
                    crashlytics.log("Mensaje personalizado desde un log")

                    throw RuntimeException("Error forzado desde LoginScreen")
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default,
                    textDecoration = TextDecoration.Underline,
                    color = Purple40
                )
            )
            Spacer(modifier = Modifier.height(24.dp))
            ClickableText(
                text = AnnotatedString("¿No tienes una cuenta? Regístrate"),
                onClick = {
                    navigation.navigate(Routes.SignUp.route)
                    analytics.logButtonClicked("Click: No tienes una cuenta? Regístrate")
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default,
                    textDecoration = TextDecoration.Underline,
                    color = Purple40
                )
            )
        }
    }
}

private fun launchGoogleSignIn(
    context: Context,
    scope: CoroutineScope,
    authManager: AuthManager,
    analytics: AnalyticsManager,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    scope.launch {
        try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("448343110624-2ei96njadmoupnjln877j79om95lvrdp.apps.googleusercontent.com")
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken

                when (val authRes = authManager.signInWithGoogle(idToken)) {
                    is AuthRes.Success -> {
                        analytics.logButtonClicked("Login: Google Exitoso")
                        onSuccess()
                    }
                    is AuthRes.Error -> {
                        onError(authRes.errorMessage)
                    }
                }
            } else {
                onError("Credencial de Google no reconocida")
            }
        } catch (e: Exception) {
            onError(e.message ?: "Cancelado o error al iniciar sesión con Google")
        }
    }
}

@Composable
fun SocialMediaButton(
    onClick: () -> Unit,
    text: String,
    icon: Int,
    color: Color,
    isLoading: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 40.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(50),
        border = BorderStroke(width = 1.dp, color = if (icon == R.drawable.ic_incognito) color else Color.Gray),
        color = color
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = if (icon == R.drawable.ic_incognito) Color.White else Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    painter = painterResource(id = icon),
                    modifier = Modifier.size(24.dp),
                    contentDescription = text,
                    tint = Color.Unspecified
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, color = if (icon == R.drawable.ic_incognito) Color.White else Color.Black)
        }
    }
}
