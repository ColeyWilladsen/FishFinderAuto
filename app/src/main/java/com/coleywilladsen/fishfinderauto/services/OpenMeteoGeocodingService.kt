package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.GeocodingResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoGeocodingService {
    @GET("v1/search")
    suspend fun searchLocations(
        @Query("name") name: String,
        @Query("count") count: Int = 100,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json",
        @Query("countryCode") countryCode: String = "US",
    ): GeocodingResponse
}
