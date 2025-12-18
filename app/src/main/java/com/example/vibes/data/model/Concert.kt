package com.example.vibes.data.model

data class Concert(
    val id: String = "",
    val name: String = "",
    val artistName: String = "",
    val venueName: String = "",
    val venueAddress: String = "",
    val city: String = "",
    val date: String = "",
    val time: String = "",
    val imageUrl: String = "",
    val ticketUrl: String = "",
    val priceMin: Double? = null,
    val priceMax: Double? = null,
    val currency: String = "EUR",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val genre: String = ""
)