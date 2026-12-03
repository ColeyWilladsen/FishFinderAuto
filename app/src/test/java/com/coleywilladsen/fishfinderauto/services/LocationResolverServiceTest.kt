package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.GeocodingLocation
import com.coleywilladsen.fishfinderauto.data.GeocodingResponse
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
        val resolver = LocationResolverService(api)

        assertEquals(Location(32.79588, -117.0367), resolver.resolveLocation("Lake Murray"))
        assertEquals(Location(32.79588, -117.0367), resolver.resolveLocation(" lake   murray "))
        assertEquals(1, api.requestCount)
        assertEquals("Lake Murray", api.lastRequestedName)
    }

    @Test
    fun rejectsBlankNameAndMissingMatches() {
        val noResults = LocationResolverService(FakeGeocodingService(GeocodingResponse(null)))

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { noResults.resolveLocation("  ") }
        }
        assertThrows(NoSuchElementException::class.java) {
            runBlocking { noResults.resolveLocation("Unknown place") }
        }
    }

    private class FakeGeocodingService(
        private val response: GeocodingResponse,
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
            return response
        }
    }
}
