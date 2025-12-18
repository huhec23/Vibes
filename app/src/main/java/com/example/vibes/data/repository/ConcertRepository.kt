package com.example.vibes.data.repository

import com.example.vibes.data.model.Attendance
import com.example.vibes.data.model.AttendanceStatus
import com.example.vibes.data.model.Concert
import com.example.vibes.utils.Result
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ConcertRepository {
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    // Guardar concierto en cache local (Firestore)
    suspend fun saveConcert(concert: Concert): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            firestore.collection("concerts")
                .document(concert.id)
                .set(concert)
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Obtener concierto por ID
    suspend fun getConcertById(concertId: String): Result<Concert> =
        withContext(Dispatchers.IO) {
            try {
                val doc = firestore.collection("concerts")
                    .document(concertId)
                    .get()
                    .await()

                val concert = doc.toObject(Concert::class.java)
                    ?: throw Exception("Concert not found")

                Result.Success(concert)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Marcar asistencia
    suspend fun markAttendance(
        userId: String,
        concertId: String,
        status: AttendanceStatus = AttendanceStatus.GOING
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val attendance = Attendance(
                id = "${userId}_${concertId}",
                concertId = concertId,
                userId = userId,
                status = status,
                timestamp = System.currentTimeMillis()
            )

            firestore.collection("attendance")
                .document(attendance.id)
                .set(attendance)
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Cancelar asistencia
    suspend fun cancelAttendance(userId: String, concertId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                firestore.collection("attendance")
                    .document("${userId}_${concertId}")
                    .delete()
                    .await()

                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Verificar si el usuario va a un concierto
    suspend fun isUserAttending(userId: String, concertId: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                val doc = firestore.collection("attendance")
                    .document("${userId}_${concertId}")
                    .get()
                    .await()

                Result.Success(doc.exists())
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Obtener usuarios que van a un concierto
    suspend fun getUsersAttending(concertId: String): Result<List<String>> =
        withContext(Dispatchers.IO) {
            try {
                val docs = firestore.collection("attendance")
                    .whereEqualTo("concertId", concertId)
                    .whereEqualTo("status", AttendanceStatus.GOING.name)
                    .get()
                    .await()

                val userIds = docs.map { it.toObject(Attendance::class.java).userId }
                Result.Success(userIds)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Obtener conciertos a los que va un usuario
    suspend fun getUserConcerts(userId: String): Result<List<String>> =
        withContext(Dispatchers.IO) {
            try {
                val docs = firestore.collection("attendance")
                    .whereEqualTo("userId", userId)
                    .whereEqualTo("status", AttendanceStatus.GOING.name)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val concertIds = docs.map { it.toObject(Attendance::class.java).concertId }
                Result.Success(concertIds)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    // Contar asistentes
    suspend fun getAttendanceCount(concertId: String): Result<Int> =
        withContext(Dispatchers.IO) {
            try {
                val docs = firestore.collection("attendance")
                    .whereEqualTo("concertId", concertId)
                    .whereEqualTo("status", AttendanceStatus.GOING.name)
                    .get()
                    .await()

                Result.Success(docs.size())
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
}
