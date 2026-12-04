package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.OpenMeteoForecastResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoForecastService {
    @GET("v1/forecast")
    suspend fun getHourlyForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("hourly") hourly: String =
            "temperature_2m,wind_speed_10m,precipitation,cloud_cover",
        @Query("forecast_hours") forecastHours: Int = 9,
        @Query("timezone") timezone: String = "auto",
        @Query("wind_speed_unit") windSpeedUnit: String = "mph",
        @Query("temperature_unit") temperatureUnit: String = "fahrenheit",
    ): OpenMeteoForecastResponse
}
