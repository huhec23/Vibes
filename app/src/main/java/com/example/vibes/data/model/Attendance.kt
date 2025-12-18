package com.example.vibes.data.model

data class Attendance(
    val id: String = "",
    val concertId: String = "",
    val userId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: AttendanceStatus = AttendanceStatus.GOING
)

enum class AttendanceStatus {
    GOING,
    INTERESTED,
    CANCELLED
}