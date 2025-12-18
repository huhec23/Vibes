package com.example.vibes.data.model

import com.google.gson.annotations.SerializedName

// Response principal
data class TicketmasterResponse(
    @SerializedName("_embedded")
    val embedded: TicketmasterEmbedded?
)

data class TicketmasterEmbedded(
    val events: List<TicketmasterEvent>?
)

// Evento de Ticketmaster
data class TicketmasterEvent(
    val id: String,
    val name: String,
    val url: String?,
    val images: List<TicketmasterImage>?,
    val dates: TicketmasterDates?,

    @SerializedName("_embedded")
    val embedded: TicketmasterEventEmbedded?,

    val priceRanges: List<TicketmasterPriceRange>?
)

data class TicketmasterImage(
    val url: String,
    val width: Int?,
    val height: Int?
)

data class TicketmasterDates(
    val start: TicketmasterStart?
)

data class TicketmasterStart(
    val localDate: String?,
    val localTime: String?
)

data class TicketmasterEventEmbedded(
    val venues: List<TicketmasterVenue>?
)

data class TicketmasterVenue(
    val name: String,
    val city: TicketmasterCity?,
    val location: TicketmasterLocation?,
    val address: TicketmasterAddress?
)

data class TicketmasterCity(
    val name: String
)

data class TicketmasterLocation(
    val latitude: String?,
    val longitude: String?
)

data class TicketmasterAddress(
    val line1: String?
)

data class TicketmasterPriceRange(
    val min: Double?,
    val max: Double?,
    val currency: String?
)

// Extension para convertir a Concert
fun TicketmasterEvent.toConcert(): Concert {
    val venue = embedded?.venues?.firstOrNull()
    val image = images?.firstOrNull { it.width != null && it.width > 1000 }?.url
        ?: images?.firstOrNull()?.url
        ?: ""

    val priceRange = priceRanges?.firstOrNull()

    return Concert(
        id = id,
        name = name,
        artistName = name, // Ticketmaster no separa artista del nombre
        venueName = venue?.name ?: "Venue TBA",
        venueAddress = venue?.address?.line1 ?: "",
        city = venue?.city?.name ?: "City TBA",
        date = dates?.start?.localDate ?: "",
        time = dates?.start?.localTime ?: "",
        imageUrl = image,
        ticketUrl = url ?: "",
        priceMin = priceRange?.min,
        priceMax = priceRange?.max,
        currency = priceRange?.currency ?: "EUR",
        latitude = venue?.location?.latitude?.toDoubleOrNull() ?: 0.0,
        longitude = venue?.location?.longitude?.toDoubleOrNull() ?: 0.0,
        genre = "Music"
    )
}
