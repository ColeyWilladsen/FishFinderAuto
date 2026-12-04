package com.coleywilladsen.fishfinderauto.domain

import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

data class FishingScore(
    val score: Int,
    val explanation: String,
)

class FishingConditionAnalyzer @Inject constructor() {
    fun analyze(
        weatherForecast: List<FishingForecast>,
        marineConditions: MarineConditions,
        locationType: FishingLocationType = FishingLocationType.UNKNOWN,
    ): FishingScore {
        var score = BASE_SCORE
        val explanation = mutableListOf<String>()

        if (locationType == FishingLocationType.FRESHWATER) {
            explanation += "Freshwater location; marine tides and surf do not apply."
        } else {
            when (marineConditions.tideState?.lowercase(Locale.ROOT)) {
                "rising" -> {
                    score += TIDE_BONUS
                    explanation += "Incoming tide."
                }

                "falling" -> {
                    score += TIDE_BONUS
                    explanation += "Outgoing tide."
                }

                else -> explanation += "Tide trend unavailable."
            }
        }

        if (weatherForecast.isEmpty()) {
            explanation += "Weather forecast unavailable."
        } else {
            val averageCloudCover = weatherForecast.map { it.clouds }.average()
            when {
                averageCloudCover in OVERCAST_CLOUD_RANGE -> {
                    score += OVERCAST_BONUS
                    explanation += "Cloud cover averages ${averageCloudCover.roundToInt()}%."
                }

                averageCloudCover in PARTLY_CLOUDY_RANGE -> {
                    score += PARTLY_CLOUDY_BONUS
                    explanation += "Cloud cover averages ${averageCloudCover.roundToInt()}%."
                }

                else -> explanation += "Cloud cover averages ${averageCloudCover.roundToInt()}%."
            }

            val winds = weatherForecast.map { it.wind }
            val averageWind = winds.average()
            val maxWind = winds.max()
            when {
                maxWind >= VERY_STRONG_WIND_MPH -> {
                    score -= VERY_STRONG_WIND_PENALTY
                    explanation += "Strong winds reach ${maxWind.roundToInt()} mph."
                }

                maxWind >= STRONG_WIND_MPH -> {
                    score -= STRONG_WIND_PENALTY
                    explanation += "Strong winds reach ${maxWind.roundToInt()} mph."
                }

                averageWind <= LIGHT_WIND_MPH -> {
                    score += LIGHT_WIND_BONUS
                    explanation += "Wind averages ${averageWind.roundToInt()} mph."
                }

                averageWind <= MODERATE_WIND_MPH -> {
                    score += MODERATE_WIND_BONUS
                    explanation += "Wind averages ${averageWind.roundToInt()} mph."
                }

                else -> {
                    score -= BREEZY_WIND_PENALTY
                    explanation += "Breezy conditions average ${averageWind.roundToInt()} mph."
                }
            }

            val temperatures = weatherForecast.map { it.temp }
            val temperatureRange = temperatures.max() - temperatures.min()
            when {
                temperatureRange <= STABLE_TEMPERATURE_RANGE_F -> {
                    score += STABLE_TEMPERATURE_BONUS
                    explanation += "Temperatures are stable (${temperatureRange.roundToInt()}°F variation)."
                }

                temperatureRange > VARIABLE_TEMPERATURE_RANGE_F -> {
                    score -= VARIABLE_TEMPERATURE_PENALTY
                    explanation += "Temperatures vary by ${temperatureRange.roundToInt()}°F."
                }
            }

            val maxHourlyRain = weatherForecast.maxOf { it.rain }
            when {
                maxHourlyRain >= HEAVY_RAIN_MM_PER_HOUR -> {
                    score -= HEAVY_RAIN_PENALTY
                    explanation += "Heavy rain is possible (${format(maxHourlyRain, 1)} mm/hr)."
                }

                maxHourlyRain > LIGHT_RAIN_MM_PER_HOUR -> {
                    score -= MODERATE_RAIN_PENALTY
                    explanation += "Rain is possible (${format(maxHourlyRain, 1)} mm/hr)."
                }
            }
        }

        if (locationType != FishingLocationType.FRESHWATER) {
            marineConditions.waveHeight?.let { waveHeightMeters ->
                when {
                    waveHeightMeters >= VERY_LARGE_SURF_METERS -> {
                        score -= VERY_LARGE_SURF_PENALTY
                        explanation += "Very large surf, up to ${format(waveHeightMeters * METERS_TO_FEET, 1)} ft."
                    }

                    waveHeightMeters >= LARGE_SURF_METERS -> {
                        score -= LARGE_SURF_PENALTY
                        explanation += "Large surf, up to ${format(waveHeightMeters * METERS_TO_FEET, 1)} ft."
                    }
                }
            }
        }

        explanation += when {
            score >= VERY_FAVORABLE_SCORE -> "Very favorable."
            score >= FAVORABLE_SCORE -> "Favorable."
            score >= MIXED_SCORE -> "Mixed conditions."
            else -> "Unfavorable conditions."
        }

        return FishingScore(
            score = score.coerceIn(MIN_SCORE, MAX_SCORE),
            explanation = explanation.joinToString("\n"),
        )
    }

    private fun format(value: Double, digits: Int): String =
        String.format(Locale.US, "%.${digits}f", value)

    private companion object {
        val OVERCAST_CLOUD_RANGE = 60.0..100.0
        val PARTLY_CLOUDY_RANGE = 40.0..59.0
        const val BASE_SCORE = 40
        const val TIDE_BONUS = 15
        const val OVERCAST_BONUS = 10
        const val PARTLY_CLOUDY_BONUS = 5
        const val LIGHT_WIND_MPH = 8.0
        const val LIGHT_WIND_BONUS = 10
        const val MODERATE_WIND_MPH = 15.0
        const val MODERATE_WIND_BONUS = 5
        const val STRONG_WIND_MPH = 20.0
        const val STRONG_WIND_PENALTY = 20
        const val VERY_STRONG_WIND_MPH = 30.0
        const val VERY_STRONG_WIND_PENALTY = 30
        const val BREEZY_WIND_PENALTY = 10
        const val STABLE_TEMPERATURE_RANGE_F = 4.0
        const val STABLE_TEMPERATURE_BONUS = 7
        const val VARIABLE_TEMPERATURE_RANGE_F = 12.0
        const val VARIABLE_TEMPERATURE_PENALTY = 8
        const val LIGHT_RAIN_MM_PER_HOUR = 1.0
        const val HEAVY_RAIN_MM_PER_HOUR = 5.0
        const val MODERATE_RAIN_PENALTY = 10
        const val HEAVY_RAIN_PENALTY = 20
        const val LARGE_SURF_METERS = 2.0
        const val VERY_LARGE_SURF_METERS = 3.0
        const val LARGE_SURF_PENALTY = 20
        const val VERY_LARGE_SURF_PENALTY = 30
        const val METERS_TO_FEET = 3.28084
        const val MIN_SCORE = 0
        const val MAX_SCORE = 100
        const val VERY_FAVORABLE_SCORE = 75
        const val FAVORABLE_SCORE = 55
        const val MIXED_SCORE = 35
    }
}
