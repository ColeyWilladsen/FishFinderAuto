package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.NominatimGeocodingResult
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface NominatimGeocodingService {
    @GET("search")
    @Headers("User-Agent: FishFinderAuto/1.0 (https://github.com/ColeyWilladsen/FishFinderAuto)")
    suspend fun searchLocations(
        @Query("q") query: String,
        @Query("format") format: String = "jsonv2",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("limit") limit: Int = 5,
        @Query("countrycodes") countryCodes: String = "us",
    ): List<NominatimGeocodingResult>
}
