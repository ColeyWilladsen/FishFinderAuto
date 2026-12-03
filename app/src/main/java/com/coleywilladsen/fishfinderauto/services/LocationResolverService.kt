package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.domain.Location
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationResolverService @Inject constructor(
    private val geocodingService: OpenMeteoGeocodingService,
) {
    private val cache = ConcurrentHashMap<String, CachedLocation>()

    suspend fun resolveLocation(name: String): Location {
        val normalizedName = name.trim().replace(WHITESPACE, " ")
        require(normalizedName.isNotEmpty()) { "Location name must not be blank." }

        val cacheKey = normalizedName.lowercase(Locale.ROOT)
        val now = System.nanoTime()
        cache[cacheKey]?.let { cached ->
            if (now - cached.cachedAtNanos < CACHE_TTL_NANOS) {
                return cached.location
            }
            cache.remove(cacheKey, cached)
        }

        val result = geocodingService.searchLocations(normalizedName)
            .results
            ?.firstOrNull {
                it.countryCode.equals(UNITED_STATES_COUNTRY_CODE, ignoreCase = true) &&
                    it.admin1.equals(CALIFORNIA, ignoreCase = true)
            }
            ?: throw NoSuchElementException("No location found for \"$normalizedName\".")

        require(result.latitude in -90.0..90.0 && result.longitude in -180.0..180.0) {
            "The geocoding service returned invalid coordinates for \"$normalizedName\"."
        }

        return Location(result.latitude, result.longitude).also { location ->
            cache[cacheKey] = CachedLocation(location, System.nanoTime())
        }
    }

    private data class CachedLocation(
        val location: Location,
        val cachedAtNanos: Long,
    )

    private companion object {
        val WHITESPACE = Regex("\\s+")
        const val CALIFORNIA = "California"
        const val CACHE_TTL_NANOS = 24L * 60 * 60 * 1_000_000_000
        const val UNITED_STATES_COUNTRY_CODE = "US"
    }
}
