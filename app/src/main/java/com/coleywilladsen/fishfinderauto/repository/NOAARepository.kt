package com.coleywilladsen.fishfinderauto.repository

import com.coleywilladsen.fishfinderauto.data.NoaaStation
import com.coleywilladsen.fishfinderauto.data.NoaaTidePrediction
import com.coleywilladsen.fishfinderauto.domain.MarineConditions
import com.coleywilladsen.fishfinderauto.domain.MarineDataSource
import com.coleywilladsen.fishfinderauto.services.NoaaCoopsDataService
import com.coleywilladsen.fishfinderauto.services.NoaaCoopsMetadataService
import com.coleywilladsen.fishfinderauto.services.NwsMarineForecastService
import com.google.gson.JsonParseException
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

@Singleton
class NOAARepository @Inject constructor(
    private val metadataService: NoaaCoopsMetadataService,
    private val coopsService: NoaaCoopsDataService,
    private val nwsService: NwsMarineForecastService,
) {
    suspend fun getMarineConditions(latitude: Double, longitude: Double): MarineConditions {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90." }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180." }

        val unavailable = mutableSetOf<MarineDataSource>()
        val stationsResponse = requestOrNull(
            unavailable,
            MarineDataSource.TIDES,
            MarineDataSource.WATER_TEMPERATURE,
        ) {
            metadataService.getWaterLevelStations()
        }
        val station = stationsResponse?.stations
            ?.mapNotNull { it.withDistanceFrom(latitude, longitude) }
            ?.filter { it.distanceKm <= MAX_STATION_DISTANCE_KM }
            ?.minByOrNull { it.distanceKm }
            ?.station

        val tideState = if (station == null) {
            unavailable += MarineDataSource.TIDES
            null
        } else {
            val response = requestOrNull(unavailable, MarineDataSource.TIDES) {
                coopsService.getTidePredictions(
                    product = "predictions",
                    station = station.id.orEmpty(),
                    beginDate = LocalDate.now(ZoneOffset.UTC)
                        .minusDays(1)
                        .format(DateTimeFormatter.BASIC_ISO_DATE),
                    rangeHours = 48,
                    datum = "MLLW",
                    timeZone = "gmt",
                    units = "metric",
                    interval = "hilo",
                    format = "json",
                )
            }
            response?.predictions?.let(::currentTideState).also {
                if (it == null) unavailable += MarineDataSource.TIDES
            }
        }

        val waterTemp = if (station == null) {
            unavailable += MarineDataSource.WATER_TEMPERATURE
            null
        } else {
            val response = requestOrNull(unavailable, MarineDataSource.WATER_TEMPERATURE) {
                coopsService.getLatestWaterTemperature(
                    product = "water_temperature",
                    station = station.id.orEmpty(),
                    date = "latest",
                    timeZone = "lst_ldt",
                    units = "english",
                    format = "json",
                )
            }
            response?.data
                ?.firstOrNull()
                ?.value
                ?.toDoubleOrNull()
                .also {
                    if (it == null) unavailable += MarineDataSource.WATER_TEMPERATURE
                }
        }

        val marineForecast = requestOrNull(unavailable, MarineDataSource.MARINE_FORECAST) {
            getMarineForecast(latitude, longitude)
        }
        if (marineForecast == null) {
            unavailable += MarineDataSource.MARINE_FORECAST
            unavailable += MarineDataSource.WAVE_HEIGHT
        }

        val waveHeight = marineForecast?.let(::waveHeightMeters)
        if (marineForecast != null && waveHeight == null) {
            unavailable += MarineDataSource.WAVE_HEIGHT
        }

        return MarineConditions(
            tideState = tideState,
            waterTemp = waterTemp,
            waveHeight = waveHeight,
            marineForecast = marineForecast,
            unavailableSources = unavailable,
        )
    }

    private suspend fun getMarineForecast(latitude: Double, longitude: Double): String? {
        val point = nwsService.getPoint(latitude, longitude).properties ?: return null
        val office = point.office?.takeIf(String::isNotBlank) ?: return null
        val zone = point.forecastZone
            ?.substringAfterLast('/')
            ?.takeIf(String::isNotBlank)
            ?: return null
        val productId = nwsService.getCoastalWaterForecasts(office)
            .products
            ?.firstOrNull()
            ?.id
            ?.takeIf(String::isNotBlank)
            ?: return null
        val text = nwsService.getMarineProduct(productId).productText ?: return null
        return forecastForZone(text, zone)
    }

    private suspend fun <T : Any> requestOrNull(
        unavailable: MutableSet<MarineDataSource>,
        vararg sources: MarineDataSource,
        request: suspend () -> T?,
    ): T? = try {
        request()
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: IOException) {
        unavailable.addAll(sources)
        null
    } catch (exception: HttpException) {
        unavailable.addAll(sources)
        null
    } catch (exception: JsonParseException) {
        unavailable.addAll(sources)
        null
    }

    private fun currentTideState(predictions: List<NoaaTidePrediction>): String? {
        val now = Instant.now()
        val latestPastPrediction = predictions.mapNotNull { prediction ->
            val time = prediction.time
                ?.let { runCatching { LocalDateTime.parse(it, TIDE_TIME_FORMAT).toInstant(ZoneOffset.UTC) }.getOrNull() }
                ?: return@mapNotNull null
            if (time <= now) time to prediction.type else null
        }.maxByOrNull { it.first }

        return when (latestPastPrediction?.second) {
            "H" -> "Falling"
            "L" -> "Rising"
            else -> null
        }
    }

    private fun forecastForZone(productText: String, zone: String): String? {
        val pattern = Regex(
            "(?ms)^${Regex.escape(zone)}-[^\\r\\n]*\\r?\\n(.*?)(?=\\r?\\n\\$\\$)",
        )
        return pattern.find(productText)?.groupValues?.get(1)?.trim()?.takeIf(String::isNotEmpty)
    }

    private fun waveHeightMeters(forecast: String): Double? {
        val range = SEAS_HEIGHT_PATTERN.find(forecast) ?: return null
        val first = range.groupValues[1].toDoubleOrNull() ?: return null
        val second = range.groupValues[2].toDoubleOrNull() ?: first
        return maxOf(first, second) * FEET_TO_METERS
    }

    private fun NoaaStation.withDistanceFrom(
        latitude: Double,
        longitude: Double,
    ): StationDistance? {
        val stationId = id?.takeIf(String::isNotBlank) ?: return null
        val stationLatitude = this.latitude ?: return null
        val stationLongitude = this.longitude ?: return null
        if (stationLatitude !in -90.0..90.0 || stationLongitude !in -180.0..180.0) {
            return null
        }
        val latitudeDelta = Math.toRadians(stationLatitude - latitude)
        val longitudeDelta = Math.toRadians(stationLongitude - longitude)
        val haversine = kotlin.math.sin(latitudeDelta / 2).let { it * it } +
            kotlin.math.cos(Math.toRadians(latitude)) *
            kotlin.math.cos(Math.toRadians(stationLatitude)) *
            kotlin.math.sin(longitudeDelta / 2).let { it * it }
        val distanceKm = 2 * EARTH_RADIUS_KM *
            kotlin.math.atan2(kotlin.math.sqrt(haversine), kotlin.math.sqrt(1 - haversine))
        return StationDistance(this.copy(id = stationId), distanceKm)
    }

    private data class StationDistance(
        val station: NoaaStation,
        val distanceKm: Double,
    )

    private companion object {
        val TIDE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        val SEAS_HEIGHT_PATTERN = Regex("""(?i)\bSeas\s+(\d+(?:\.\d+)?)(?:\s+to\s+(\d+(?:\.\d+)?))?\s*ft\b""")
        const val EARTH_RADIUS_KM = 6371.0
        const val FEET_TO_METERS = 0.3048
        const val MAX_STATION_DISTANCE_KM = 50.0
    }
}
