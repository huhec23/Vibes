package com.example.vibes.data.repository

import com.example.vibes.data.model.User
import com.example.vibes.utils.Result
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isUserLoggedIn: Boolean
        get() = currentUser != null

    // Sign Up con Email
    suspend fun signUpWithEmail(
        email: String,
        password: String,
        name: String
    ): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            // Crear usuario en Firebase Auth
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception("User creation failed")

            // Crear documento de usuario en Firestore
            val user = User(
                uid = firebaseUser.uid,
                email = email,
                name = name,
                photoUrl = "",
                createdAt = System.currentTimeMillis()
            )

            firestore.collection("users")
                .document(firebaseUser.uid)
                .set(user)
                .await()

            Result.Success(firebaseUser)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Sign In con Email
    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Sign in failed")

            // Actualizar lastSeen
            firestore.collection("users")
                .document(user.uid)
                .update("lastSeen", System.currentTimeMillis())
                .await()

            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Sign In con Google
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> =
        withContext(Dispatchers.IO) {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                val firebaseUser = result.user ?: throw Exception("Google sign in failed")

                // Verificar si el usuario ya existe en Firestore
                val userDoc = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .get()
                    .await()

                if (!userDoc.exists()) {
                    // Crear nuevo usuario
                    val user = User(
                        uid = firebaseUser.uid,
                        email = firebaseUser.email ?: "",
                        name = firebaseUser.displayName ?: "",
                        photoUrl = firebaseUser.photoUrl?.toString() ?: "",
                        createdAt = System.currentTimeMillis()
                    )

                    firestore.collection("users")
                        .document(firebaseUser.uid)
                        .set(user)
                        .await()
                } else {
                    // Actualizar lastSeen
                    firestore.collection("users")
                        .document(firebaseUser.uid)
                        .update("lastSeen", System.currentTimeMillis())
                        .await()
                }

                Result.Success(firebaseUser)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Reset Password
    suspend fun resetPassword(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Sign Out
    fun signOut() {
        auth.signOut()
    }
}