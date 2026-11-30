package io.devexpert.android_firebase.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

sealed class AuthRes<out T> {
    data class Success<out T>(val data: T) : AuthRes<T>()
    data class Error(val errorMessage: String) : AuthRes<Nothing>()
}

class AuthManager {
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    suspend fun signInAnonymously(): AuthRes<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInAnonymously().await()
            val user = result.user ?: throw Exception("Error al iniciar sesión: Usuario nulo")
            AuthRes.Success(user)
        } catch (e: Exception) {
            AuthRes.Error(e.message ?: "Error al iniciar sesión anónima")
        }
    }

    suspend fun signInWithEmail(email: String, password: String): AuthRes<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Error al iniciar sesión: Usuario nulo")
            AuthRes.Success(user)
        } catch (e: Exception) {
            AuthRes.Error(e.message ?: "Error al iniciar sesión con correo")
        }
    }

    suspend fun signUpWithEmail(email: String, password: String): AuthRes<FirebaseUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Error al crear cuenta: Usuario nulo")
            AuthRes.Success(user)
        } catch (e: Exception) {
            AuthRes.Error(e.message ?: "Error al crear cuenta con correo")
        }
    }

    suspend fun sendPasswordReset(email: String): AuthRes<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            AuthRes.Success(Unit)
        } catch (e: Exception) {
            AuthRes.Error(e.message ?: "Error al enviar correo de recuperación")
        }
    }

    suspend fun signInWithGoogle(idToken: String): AuthRes<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user ?: throw Exception("Error con Google: Usuario nulo")
            AuthRes.Success(user)
        } catch (e: Exception) {
            AuthRes.Error(e.message ?: "Error al iniciar sesión con Google")
        }
    }
}
