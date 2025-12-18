package com.example.vibes.data.remote

import com.example.vibes.data.model.TicketmasterResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TicketmasterApi {

    @GET("discovery/v2/events.json")
    suspend fun searchEvents(
        @Query("apikey") apiKey: String,
        @Query("city") city: String? = null,
        @Query("latlong") latLong: String? = null,
        @Query("radius") radius: Int? = 50,
        @Query("unit") unit: String = "km",
        @Query("size") size: Int = 20,
        @Query("sort") sort: String = "date,asc",
        @Query("classificationName") classification: String = "music"
    ): TicketmasterResponse
}
