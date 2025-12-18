package com.example.vibes.utils

object Constants {
    // Firebase Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_CONCERTS = "concerts"
    const val COLLECTION_ATTENDANCE = "attendance"
    const val COLLECTION_LIKES = "likes"
    const val COLLECTION_MATCHES = "matches"
    const val COLLECTION_CHATS = "chats"

    // Ticketmaster API
    const val TICKETMASTER_BASE_URL = "https://app.ticketmaster.com/"

    // Default search params
    const val DEFAULT_CITY = "Valencia"
    const val DEFAULT_RADIUS = 50  // ← AÑADE ESTO (km)

    // Limits
    const val MAX_BIO_LENGTH = 150
    const val MAX_NAME_LENGTH = 30
    const val MIN_AGE = 18
    const val MAX_AGE = 99
}