package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.GeocodingLocation
import com.coleywilladsen.fishfinderauto.data.GeocodingResponse
import com.coleywilladsen.fishfinderauto.data.NominatimAddress
import com.coleywilladsen.fishfinderauto.data.NominatimGeocodingResult
import com.coleywilladsen.fishfinderauto.domain.Location
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LocationResolverServiceTest {
    @Test
    fun returnsTopMatchAndCachesByNormalizedName() = runBlocking {
        val api = FakeGeocodingService(
            GeocodingResponse(
                results = listOf(
                    GeocodingLocation(
                        latitude = 34.05293,
                        longitude = -81.21815,
                        admin1 = "South Carolina",
                        countryCode = "US",
                    ),
                    GeocodingLocation(
                        latitude = 32.79588,
                        longitude = -117.0367,
                        admin1 = "California",
                        countryCode = "US",
                    ),
                    GeocodingLocation(
                        latitude = 47.0,
                        longitude = -122.0,
                        admin1 = "Washington",
                        countryCode = "US",
                    ),
                ),
            ),
        )
        val resolver = LocationResolverService(api, FakeNominatimGeocodingService())

        assertEquals(Location(32.79588, -117.0367), resolver.resolveLocation("Lake Murray"))
        assertEquals(Location(32.79588, -117.0367), resolver.resolveLocation(" lake   murray "))
        assertEquals(1, api.requestCount)
        assertEquals("Lake Murray", api.lastRequestedName)
    }

    @Test
    fun rejectsBlankNameAndMissingMatches() {
        val noResults = LocationResolverService(
            FakeGeocodingService(GeocodingResponse(null)),
            FakeNominatimGeocodingService(),
        )

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { noResults.resolveLocation("  ") }
        }
        assertThrows(NoSuchElementException::class.java) {
            runBlocking { noResults.resolveLocation("Unknown place") }
        }
    }

    @Test
    fun retriesPlaceNameWithoutCommaSeparatedCitySuffix() = runBlocking {
        val californiaResult = GeocodingLocation(
            latitude = 32.79588,
            longitude = -117.0367,
            admin1 = "California",
            countryCode = "US",
        )
        val api = FakeGeocodingService(
            response = GeocodingResponse(null),
            responsesByQuery = mapOf(
                "Lake Murray, San Diego" to GeocodingResponse(emptyList()),
                "Lake Murray" to GeocodingResponse(listOf(californiaResult)),
            ),
        )
        val resolver = LocationResolverService(api, FakeNominatimGeocodingService())

        assertEquals(Location(32.79588, -117.0367), resolver.resolveLocation("Lake Murray, San Diego"))
        assertEquals(2, api.requestCount)
        assertEquals("Lake Murray", api.lastRequestedName)
    }

    @Test
    fun fallsBackToNominatimForCaliforniaLandmarks() = runBlocking {
        val nominatim = FakeNominatimGeocodingService(
            results = listOf(
                NominatimGeocodingResult(
                    latitude = "32.7961354",
                    longitude = "-117.2574962",
                    address = NominatimAddress("California", "us"),
                ),
            ),
        )
        val resolver = LocationResolverService(
            FakeGeocodingService(GeocodingResponse(emptyList())),
            nominatim,
        )

        assertEquals(Location(32.7961354, -117.2574962), resolver.resolveLocation("Crystal Pier"))
        assertEquals("Crystal Pier", nominatim.lastRequestedQuery)
    }

    @Test
    fun ignoresNominatimResultsOutsideCalifornia() {
        val resolver = LocationResolverService(
            FakeGeocodingService(GeocodingResponse(emptyList())),
            FakeNominatimGeocodingService(
                results = listOf(
                    NominatimGeocodingResult(
                        latitude = "47.0",
                        longitude = "-122.0",
                        address = NominatimAddress("Washington", "us"),
                    ),
                ),
            ),
        )

        assertThrows(NoSuchElementException::class.java) {
            runBlocking { resolver.resolveLocation("Crystal Pier") }
        }
    }

    private class FakeGeocodingService(
        private val response: GeocodingResponse,
        private val responsesByQuery: Map<String, GeocodingResponse> = emptyMap(),
    ) : OpenMeteoGeocodingService {
        var requestCount = 0
        var lastRequestedName: String? = null

        override suspend fun searchLocations(
            name: String,
            count: Int,
            language: String,
            format: String,
            countryCode: String,
        ): GeocodingResponse {
            requestCount++
            lastRequestedName = name
            return responsesByQuery[name] ?: response
        }
    }

    private class FakeNominatimGeocodingService(
        private val results: List<NominatimGeocodingResult> = emptyList(),
    ) : NominatimGeocodingService {
        var lastRequestedQuery: String? = null

        override suspend fun searchLocations(
            query: String,
            format: String,
            addressDetails: Int,
            limit: Int,
            countryCodes: String,
        ): List<NominatimGeocodingResult> {
            lastRequestedQuery = query
            return results
        }
    }
}
