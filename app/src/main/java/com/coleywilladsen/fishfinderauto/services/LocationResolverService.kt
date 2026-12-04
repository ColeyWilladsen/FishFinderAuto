package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.GeocodingLocation
import com.coleywilladsen.fishfinderauto.domain.Location
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationResolverService @Inject constructor(
    private val geocodingService: OpenMeteoGeocodingService,
    private val nominatimGeocodingService: NominatimGeocodingService,
) {
    private val cache = ConcurrentHashMap<String, CachedLocation>()
    private val nominatimRequestMutex = Mutex()
    private var lastNominatimRequestNanos = 0L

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

        val result = findCaliforniaMatch(queryCandidates(normalizedName))
        val location = result?.let {
            require(it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0) {
                "The geocoding service returned invalid coordinates for \"$normalizedName\"."
            }
            Location(it.latitude, it.longitude)
        } ?: findCaliforniaPointOfInterest(normalizedName)
            ?: throw NoSuchElementException("No location found for \"$normalizedName\".")

        return location.also {
            cache[cacheKey] = CachedLocation(location, System.nanoTime())
        }
    }

    private data class CachedLocation(
        val location: Location,
        val cachedAtNanos: Long,
    )

    private fun queryCandidates(name: String): List<String> {
        val candidates = mutableListOf(name)
        var candidate = name
        while (candidate.contains(',')) {
            candidate = candidate.substringBeforeLast(',').trim()
            if (candidate.isNotEmpty()) candidates += candidate
        }
        return candidates.distinct()
    }

    private suspend fun findCaliforniaMatch(queries: List<String>): GeocodingLocation? {
        for (query in queries) {
            val result = geocodingService.searchLocations(query)
                .results
                ?.firstOrNull {
                    it.countryCode.equals(UNITED_STATES_COUNTRY_CODE, ignoreCase = true) &&
                        it.admin1.equals(CALIFORNIA, ignoreCase = true)
                }
            if (result != null) return result
        }
        return null
    }

    private suspend fun findCaliforniaPointOfInterest(query: String): Location? {
        val results = nominatimRequestMutex.withLock {
            val elapsedNanos = System.nanoTime() - lastNominatimRequestNanos
            val waitNanos = MIN_NOMINATIM_INTERVAL_NANOS - elapsedNanos
            if (waitNanos > 0) {
                delay((waitNanos + NANOS_PER_MILLISECOND - 1) / NANOS_PER_MILLISECOND)
            }
            try {
                nominatimGeocodingService.searchLocations(query)
            } finally {
                lastNominatimRequestNanos = System.nanoTime()
            }
        }

        return results.firstNotNullOfOrNull { result ->
            val address = result.address
            if (!address?.countryCode.equals(UNITED_STATES_COUNTRY_CODE, ignoreCase = true) ||
                !address?.state.equals(CALIFORNIA, ignoreCase = true)
            ) {
                return@firstNotNullOfOrNull null
            }
            val latitude = result.latitude?.toDoubleOrNull() ?: return@firstNotNullOfOrNull null
            val longitude = result.longitude?.toDoubleOrNull() ?: return@firstNotNullOfOrNull null
            if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
                return@firstNotNullOfOrNull null
            }
            Location(latitude, longitude)
        }
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
        const val CALIFORNIA = "California"
        const val CACHE_TTL_NANOS = 24L * 60 * 60 * 1_000_000_000
        const val MIN_NOMINATIM_INTERVAL_NANOS = 1_000_000_000L
        const val NANOS_PER_MILLISECOND = 1_000_000L
        const val UNITED_STATES_COUNTRY_CODE = "US"
    }
}
