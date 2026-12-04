package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.MarineConditionsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MarineConditionsService {
    @GET("v1/marine")
    suspend fun getCurrentConditions(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "sea_surface_temperature,wave_height,wave_period",
        @Query("timezone") timezone: String = "auto",
        @Query("temperature_unit") temperatureUnit: String = "fahrenheit",
    ): MarineConditionsResponse
}
