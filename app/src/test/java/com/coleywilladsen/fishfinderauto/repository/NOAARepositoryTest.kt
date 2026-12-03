package com.coleywilladsen.fishfinderauto.repository

import com.coleywilladsen.fishfinderauto.data.NoaaStation
import com.coleywilladsen.fishfinderauto.data.NoaaStationsResponse
import com.coleywilladsen.fishfinderauto.data.NoaaTidePrediction
import com.coleywilladsen.fishfinderauto.data.NoaaTidePredictionsResponse
import com.coleywilladsen.fishfinderauto.data.NoaaWaterTemperature
import com.coleywilladsen.fishfinderauto.data.NoaaWaterTemperatureResponse
import com.coleywilladsen.fishfinderauto.data.NwsMarineProductResponse
import com.coleywilladsen.fishfinderauto.data.NwsPointProperties
import com.coleywilladsen.fishfinderauto.data.NwsPointResponse
import com.coleywilladsen.fishfinderauto.data.NwsProductMetadata
import com.coleywilladsen.fishfinderauto.data.NwsProductsResponse
import com.coleywilladsen.fishfinderauto.domain.MarineConditions
import com.coleywilladsen.fishfinderauto.domain.MarineDataSource
import com.coleywilladsen.fishfinderauto.services.NoaaCoopsDataService
import com.coleywilladsen.fishfinderauto.services.NoaaCoopsMetadataService
import com.coleywilladsen.fishfinderauto.services.NwsMarineForecastService
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NOAARepositoryTest {
    @Test
    fun combinesTidesWaterTemperatureMarineForecastAndWaveHeight() = runBlocking {
        val repository = NOAARepository(
            metadataService = FakeMetadataService(
                NoaaStationsResponse(
                    stations = listOf(
                        NoaaStation(id = "9410170", latitude = 32.7, longitude = -117.1),
                    ),
                ),
            ),
            coopsService = FakeCoopsDataService(),
            nwsService = FakeNwsService(MARINE_PRODUCT),
        )

        val result = repository.getMarineConditions(32.7, -117.1)

        assertEquals("Falling", result.tideState)
        assertEquals(18.5, result.waterTemp!!, 0.0)
        assertEquals(4.0 * 0.3048, result.waveHeight!!, 0.0)
        assertTrue(result.marineForecast!!.contains("Seas 2 to 4 ft"))
        assertFalse(result.marineForecast.contains("Seas 9 to 11 ft"))
        assertTrue(result.unavailableSources.isEmpty())
    }

    @Test
    fun returnsPartialConditionsAndMarksUnavailableNoaaSources() = runBlocking {
        val repository = NOAARepository(
            metadataService = FakeMetadataService(failure = IOException("NOAA offline")),
            coopsService = FakeCoopsDataService(),
            nwsService = FakeNwsService(productText = null),
        )

        val result = repository.getMarineConditions(32.7, -117.1)

        assertNull(result.tideState)
        assertNull(result.waterTemp)
        assertNull(result.waveHeight)
        assertNull(result.marineForecast)
        assertEquals(
            setOf(
                MarineDataSource.TIDES,
                MarineDataSource.WATER_TEMPERATURE,
                MarineDataSource.WAVE_HEIGHT,
                MarineDataSource.MARINE_FORECAST,
            ),
            result.unavailableSources,
        )
    }

    private class FakeMetadataService(
        private val response: NoaaStationsResponse? = null,
        private val failure: IOException? = null,
    ) : NoaaCoopsMetadataService {
        override suspend fun getWaterLevelStations(type: String): NoaaStationsResponse {
            failure?.let { throw it }
            return requireNotNull(response)
        }
    }

    private class FakeCoopsDataService : NoaaCoopsDataService {
        override suspend fun getTidePredictions(
            product: String,
            station: String,
            beginDate: String,
            rangeHours: Int,
            datum: String,
            timeZone: String,
            units: String,
            interval: String,
            format: String,
        ) = NoaaTidePredictionsResponse(
            predictions = listOf(
                NoaaTidePrediction(
                    time = LocalDateTime.now(ZoneOffset.UTC)
                        .minusHours(1)
                        .format(TIDE_TIME_FORMAT),
                    type = "H",
                ),
            ),
        )

        override suspend fun getLatestWaterTemperature(
            product: String,
            station: String,
            date: String,
            timeZone: String,
            units: String,
            format: String,
        ) = NoaaWaterTemperatureResponse(
            data = listOf(NoaaWaterTemperature(value = "18.5")),
        )
    }

    private class FakeNwsService(
        private val productText: String?,
    ) : NwsMarineForecastService {
        override suspend fun getPoint(latitude: Double, longitude: Double) = NwsPointResponse(
            properties = NwsPointProperties(
                office = "SGX",
                forecastZone = "https://api.weather.gov/zones/forecast/PZZ740",
            ),
        )

        override suspend fun getCoastalWaterForecasts(office: String) = NwsProductsResponse(
            products = listOf(NwsProductMetadata(id = "latest")),
        )

        override suspend fun getMarineProduct(id: String) = NwsMarineProductResponse(productText)
    }

    private companion object {
        val TIDE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        val MARINE_PRODUCT = """
            PZZ740-032300-
            Coastal Waters inshore-
            .TODAY...Wind SW 10 kt. Seas 2 to 4 ft.

            ${'$'}${'$'}

            PZZ745-032300-
            Coastal Waters offshore-
            .TODAY...Wind SW 20 kt. Seas 9 to 11 ft.

            ${'$'}${'$'}
        """.trimIndent()
    }
}
