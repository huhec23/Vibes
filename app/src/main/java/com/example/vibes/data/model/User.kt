package com.example.vibes.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val photoUrl: String = "",
    val age: Int = 0,
    val city: String = "",
    val bio: String = "",
    val topArtists: List<String> = emptyList(), // IDs de Spotify
    val favoriteGenres: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastSeen: Long = System.currentTimeMillis()
)