package com.coleywilladsen.fishfinderauto.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FishingConditionAnalyzerTest {
    private val analyzer = FishingConditionAnalyzer()

    @Test
    fun scoresStableOvercastLightWindAndIncomingTideAsVeryFavorable() {
        val forecast = (0 until 8).map { hour ->
            FishingForecast(
                hour = "2026-12-03T${hour + 9}:00",
                wind = 6.0,
                temp = 68.0 + hour % 3,
                rain = 0.0,
                clouds = 70.0,
            )
        }

        val result = analyzer.analyze(
            weatherForecast = forecast,
            marineConditions = MarineConditions(
                tideState = "Rising",
                waterTemp = 65.0,
                waveHeight = 1.0,
                marineForecast = null,
            ),
        )

        assertEquals(82, result.score)
        assertTrue(result.explanation.contains("Incoming tide."))
        assertTrue(result.explanation.contains("Cloud cover averages 70%."))
        assertTrue(result.explanation.contains("Wind averages 6 mph."))
        assertTrue(result.explanation.contains("Very favorable."))
    }

    @Test
    fun heavyRainStrongWindAndLargeSurfLowerTheScore() {
        val result = analyzer.analyze(
            weatherForecast = listOf(
                FishingForecast(
                    hour = "2026-12-03T09:00",
                    wind = 25.0,
                    temp = 70.0,
                    rain = 6.0,
                    clouds = 70.0,
                ),
            ),
            marineConditions = MarineConditions(
                tideState = null,
                waterTemp = null,
                waveHeight = 3.5,
                marineForecast = null,
            ),
        )

        assertTrue(result.score < 40)
        assertTrue(result.explanation.contains("Heavy rain"))
        assertTrue(result.explanation.contains("Strong winds"))
        assertTrue(result.explanation.contains("Very large surf"))
    }

    @Test
    fun freshwaterLocationsIgnoreNearbyMarineTideAndSurfData() {
        val result = analyzer.analyze(
            weatherForecast = emptyList(),
            marineConditions = MarineConditions(
                tideState = "Rising",
                waterTemp = 65.0,
                waveHeight = 4.0,
                marineForecast = "Large surf.",
            ),
            locationType = FishingLocationType.FRESHWATER,
        )

        assertEquals(40, result.score)
        assertTrue(result.explanation.contains("Freshwater location"))
        assertFalse(result.explanation.contains("Incoming tide"))
        assertFalse(result.explanation.contains("Very large surf"))
    }
}
