package com.example.vibes.data.repository

import android.net.Uri
import com.example.vibes.data.model.User
import com.example.vibes.utils.Result
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class UserRepository {
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()

    // Obtener usuario por ID
    suspend fun getUserById(userId: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val doc = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            val user = doc.toObject(User::class.java)
                ?: throw Exception("User not found")

            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Obtener múltiples usuarios
    suspend fun getUsersByIds(userIds: List<String>): Result<List<User>> =
        withContext(Dispatchers.IO) {
            try {
                if (userIds.isEmpty()) {
                    return@withContext Result.Success(emptyList())
                }

                // Firestore tiene límite de 10 en 'in' queries
                val users = mutableListOf<User>()
                userIds.chunked(10).forEach { chunk ->
                    val docs = firestore.collection("users")
                        .whereIn("uid", chunk)
                        .get()
                        .await()

                    users.addAll(docs.toObjects(User::class.java))
                }

                Result.Success(users)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Actualizar perfil de usuario
    suspend fun updateUser(userId: String, updates: Map<String, Any>): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                firestore.collection("users")
                    .document(userId)
                    .update(updates)
                    .await()

                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Subir foto de perfil
    suspend fun uploadProfilePhoto(userId: String, imageUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val ref = storage.reference
                    .child("profile_photos")
                    .child("$userId.jpg")

                // Subir imagen
                ref.putFile(imageUri).await()

                // Obtener URL de descarga
                val downloadUrl = ref.downloadUrl.await().toString()

                // Actualizar en Firestore
                firestore.collection("users")
                    .document(userId)
                    .update("photoUrl", downloadUrl)
                    .await()

                Result.Success(downloadUrl)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Buscar usuarios por nombre (para futuro)
    suspend fun searchUsers(query: String): Result<List<User>> =
        withContext(Dispatchers.IO) {
            try {
                val docs = firestore.collection("users")
                    .orderBy("name")
                    .startAt(query)
                    .endAt(query + "\uf8ff")
                    .limit(20)
                    .get()
                    .await()

                val users = docs.toObjects(User::class.java)
                Result.Success(users)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Eliminar usuario
    suspend fun deleteUser(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Eliminar foto de perfil
            try {
                storage.reference
                    .child("profile_photos")
                    .child("$userId.jpg")
                    .delete()
                    .await()
            } catch (e: Exception) {
                // Ignorar si no existe
            }

            // Eliminar documento de Firestore
            firestore.collection("users")
                .document(userId)
                .delete()
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}