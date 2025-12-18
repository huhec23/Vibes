package com.example.vibes.data.repository

import com.example.vibes.BuildConfig
import com.example.vibes.data.model.Concert
import com.example.vibes.data.model.toConcert
import com.example.vibes.data.remote.RetrofitInstance
import com.example.vibes.utils.Constants
import com.example.vibes.utils.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConcertApiRepository {

    private val api = RetrofitInstance.ticketmasterApi

    // Buscar conciertos por ciudad
    suspend fun searchConcerts(
        city: String = Constants.DEFAULT_CITY,
        radius: Int = Constants.DEFAULT_RADIUS
    ): Result<List<Concert>> = withContext(Dispatchers.IO) {
        try {
            val response = api.searchEvents(
                apiKey = BuildConfig.TICKETMASTER_API_KEY,
                city = city,
                radius = radius,
                size = 20
            )

            val events = response.embedded?.events ?: emptyList()
            val concerts = events.map { event -> event.toConcert() }

            Result.Success(concerts)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Buscar conciertos por coordenadas
    suspend fun searchConcertsByLocation(
        latitude: Double,
        longitude: Double,
        radius: Int = Constants.DEFAULT_RADIUS
    ): Result<List<Concert>> = withContext(Dispatchers.IO) {
        try {
            val latLong = "$latitude,$longitude"

            val response = api.searchEvents(
                apiKey = BuildConfig.TICKETMASTER_API_KEY,
                latLong = latLong,
                radius = radius,
                size = 20
            )

            val events = response.embedded?.events ?: emptyList()
            val concerts = events.map { event -> event.toConcert() }

            Result.Success(concerts)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}