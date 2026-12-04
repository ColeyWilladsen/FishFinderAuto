package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.GeminiCandidate
import com.coleywilladsen.fishfinderauto.data.GeminiContent
import com.coleywilladsen.fishfinderauto.data.GeminiGenerateContentRequest
import com.coleywilladsen.fishfinderauto.data.GeminiGenerateContentResponse
import com.coleywilladsen.fishfinderauto.data.GeminiPart
import com.coleywilladsen.fishfinderauto.domain.FishingForecast
import com.coleywilladsen.fishfinderauto.domain.FishingLocationType
import com.coleywilladsen.fishfinderauto.domain.FishingScore
import com.coleywilladsen.fishfinderauto.domain.MarineConditions
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiFishingAdvisorTest {
    @Test
    fun parsesStructuredAdviceAndSendsFishingInputs() = runBlocking {
        val service = FakeGeminiService(
            """{"likelyActiveSpecies":["halibut","spotted bay bass"],"bestFishingTime":"2026-12-03T17:00","spokenExplanation":"An incoming tide and calm winds favor fishing near structure."}""",
        )

        val advice = advisor(service).advise(
            location = "Shelter Island, San Diego",
            locationType = FishingLocationType.MARINE,
            weatherForecast = listOf(forecast),
            marineConditions = marineConditions,
            fishingScore = FishingScore(77, "Very favorable."),
        )

        assertEquals(listOf("halibut", "spotted bay bass"), advice.likelyActiveSpecies)
        assertEquals("2026-12-03T17:00", advice.bestFishingTime)
        assertTrue(service.request!!.contents.single().parts.single().text.contains("Shelter Island"))
        assertTrue(service.request!!.contents.single().parts.single().text.contains("waterTemperatureFahrenheit"))
        assertTrue(service.request!!.contents.single().parts.single().text.contains("\"locationType\":\"MARINE\""))
        assertEquals("application/json", service.request!!.generationConfig.responseMimeType)
        assertEquals("gemini-3.5-flash-lite", service.model)
        assertEquals("test-key", service.apiKey)
    }

    @Test
    fun rejectsAdviceOverWordLimit() {
        val tooManyWords = "fish ".repeat(76).trim()
        val service = FakeGeminiService(
            """{"likelyActiveSpecies":["halibut"],"bestFishingTime":"2026-12-03T17:00","spokenExplanation":"$tooManyWords"}""",
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                advisor(service).advise(
                    "Shelter Island",
                    FishingLocationType.MARINE,
                    listOf(forecast),
                    marineConditions,
                    FishingScore(77, "Very favorable."),
                )
            }
        }
    }

    @Test
    fun rejectsFishingTimeOutsideForecast() {
        val service = FakeGeminiService(
            """{"likelyActiveSpecies":["halibut"],"bestFishingTime":"2026-12-03T19:00","spokenExplanation":"Try fishing near structure."}""",
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                advisor(service).advise(
                    "Shelter Island",
                    FishingLocationType.MARINE,
                    listOf(forecast),
                    marineConditions,
                    FishingScore(77, "Very favorable."),
                )
            }
        }
    }

    @Test
    fun rejectsMissingApiKeyBeforeSendingRequest() {
        val service = FakeGeminiService(
            """{"likelyActiveSpecies":["halibut"],"bestFishingTime":"2026-12-03T17:00","spokenExplanation":"Try fishing near structure."}""",
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                advisor(service, "").advise(
                    "Shelter Island",
                    FishingLocationType.MARINE,
                    listOf(forecast),
                    marineConditions,
                    FishingScore(77, "Very favorable."),
                )
            }
        }
        assertEquals(0, service.callCount)
    }

    private fun advisor(service: FakeGeminiService, apiKey: String = "test-key") =
        GeminiFishingAdvisor(service, apiKey, Gson())

    private class FakeGeminiService(
        private val responseText: String,
    ) : GeminiGenerateContentService {
        var request: GeminiGenerateContentRequest? = null
        var model: String? = null
        var apiKey: String? = null
        var callCount = 0

        override suspend fun generateContent(
            model: String,
            apiKey: String,
            request: GeminiGenerateContentRequest,
        ): GeminiGenerateContentResponse {
            callCount++
            this.request = request
            this.model = model
            this.apiKey = apiKey
            return GeminiGenerateContentResponse(
                candidates = listOf(
                    GeminiCandidate(
                        content = GeminiContent(parts = listOf(GeminiPart(responseText))),
                        finishReason = "STOP",
                    ),
                ),
                promptFeedback = null,
            )
        }
    }

    private companion object {
        val forecast = FishingForecast(
            hour = "2026-12-03T17:00",
            wind = 6.0,
            temp = 68.0,
            rain = 0.0,
            clouds = 70.0,
        )
        val marineConditions = MarineConditions(
            tideState = "Rising",
            waterTemp = 65.0,
            waveHeight = 1.0,
            marineForecast = "Seas 2 to 3 ft.",
        )
    }
}
