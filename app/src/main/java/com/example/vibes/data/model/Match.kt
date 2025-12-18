package com.example.vibes.data.model

data class Match(
    val id: String = "",
    val user1Id: String = "",
    val user2Id: String = "",
    val concertId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val chatId: String = ""
)

data class Like(
    val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val concertId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)