package com.coleywilladsen.fishfinderauto.repository

import com.coleywilladsen.fishfinderauto.domain.FishingForecast
import com.coleywilladsen.fishfinderauto.services.OpenMeteoForecastService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenMeteoRepository @Inject constructor(
    private val forecastService: OpenMeteoForecastService,
) {
    suspend fun getNextEightHoursForecast(
        latitude: Double,
        longitude: Double,
    ): List<FishingForecast> {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90." }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180." }

        val hourly = forecastService.getHourlyForecast(latitude, longitude).hourly
            ?: error("Hourly forecast was not included in the Open-Meteo response.")
        val times = hourly.time ?: error("Forecast hours were not included in the response.")
        val temperatures = hourly.temperature ?: error("Forecast temperatures were not included.")
        val windSpeeds = hourly.windSpeed ?: error("Forecast wind speeds were not included.")
        val precipitation = hourly.precipitation ?: error("Forecast precipitation was not included.")
        val cloudCover = hourly.cloudCover ?: error("Forecast cloud cover was not included.")

        val requiredEntries = HOURS_AHEAD + 1
        check(
            listOf(
                times.size,
                temperatures.size,
                windSpeeds.size,
                precipitation.size,
                cloudCover.size,
            ).all { it >= requiredEntries },
        ) { "Open-Meteo returned fewer than $requiredEntries hourly forecast entries." }

        return (1..HOURS_AHEAD).map { index ->
            FishingForecast(
                hour = times[index],
                wind = windSpeeds[index],
                temp = temperatures[index],
                rain = precipitation[index],
                clouds = cloudCover[index],
            )
        }
    }

    private companion object {
        const val HOURS_AHEAD = 8
    }
}
