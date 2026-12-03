package com.coleywilladsen.fishfinderauto.repository

import com.coleywilladsen.fishfinderauto.data.HourlyForecast
import com.coleywilladsen.fishfinderauto.data.OpenMeteoForecastResponse
import com.coleywilladsen.fishfinderauto.domain.FishingForecast
import com.coleywilladsen.fishfinderauto.services.OpenMeteoForecastService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenMeteoRepositoryTest {
    @Test
    fun returnsEightFutureEntriesAndSkipsCurrentHour() = runBlocking {
        val service = FakeForecastService()
        val repository = OpenMeteoRepository(service)

        val forecast = repository.getNextEightHoursForecast(32.7, -117.1)

        assertEquals(9, service.requestedForecastHours)
        assertEquals(8, forecast.size)
        assertEquals(
            FishingForecast(
                hour = "2026-12-03T12:00",
                wind = 1.0,
                temp = 11.0,
                rain = 1.0,
                clouds = 21.0,
            ),
            forecast.first(),
        )
        assertEquals("2026-12-03T19:00", forecast.last().hour)
    }

    private class FakeForecastService : OpenMeteoForecastService {
        var requestedForecastHours: Int? = null

        override suspend fun getHourlyForecast(
            latitude: Double,
            longitude: Double,
            hourly: String,
            forecastHours: Int,
            timezone: String,
            windSpeedUnit: String,
        ): OpenMeteoForecastResponse {
            requestedForecastHours = forecastHours
            return OpenMeteoForecastResponse(
                hourly = HourlyForecast(
                    time = (11..19).map { "2026-12-03T${it}:00" },
                    temperature = (10..18).map(Int::toDouble),
                    windSpeed = (0..8).map { it.toDouble() },
                    precipitation = (0..8).map { it.toDouble() },
                    cloudCover = (20..28).map(Int::toDouble),
                ),
            )
        }
    }
}
