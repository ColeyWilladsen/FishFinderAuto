package com.coleywilladsen.fishfinderauto.auto

import com.coleywilladsen.fishfinderauto.domain.FishingAdviceResult
import com.coleywilladsen.fishfinderauto.domain.FishingScore
import com.coleywilladsen.fishfinderauto.domain.GeminiFishingAdvice
import com.coleywilladsen.fishfinderauto.domain.FishingLocationType
import org.junit.Assert.assertEquals
import org.junit.Test

class FishingVoiceResponderTest {
    private val result = FishingAdviceResult(
        score = FishingScore(82, "Stable weather and light winds are favorable."),
        advice = GeminiFishingAdvice(
            likelyActiveSpecies = listOf("halibut", "spotted bay bass"),
            bestFishingTime = "2026-12-03T15:00",
            spokenExplanation = "Winds remain light and the tide is rising.",
        ),
        locationType = FishingLocationType.MARINE,
    )

    @Test
    fun fishQueryReadsTheFullAdviceSection() {
        assertEquals(
            "Gemini fishing advice. Fishing score: 82 out of 100. " +
                "Stable weather and light winds are favorable. " +
                "Likely active: halibut, spotted bay bass. Best time: 3 PM. " +
                "Winds remain light and the tide is rising.",
            FishingVoiceResponder.responseText(FishSpeciesQuery("Mission Bay"), result),
        )
    }

    @Test
    fun timeQueryReadsTwoHourWindowAndConditions() {
        assertEquals(
            "The best fishing window is between 3 PM and 5 PM. " +
                "The fishing score is 82 out of 100. " +
                "Winds remain light and the tide is rising.",
            FishingVoiceResponder.responseText(FishingTimeQuery("Mission Bay"), result),
        )
    }

    @Test
    fun timeQueryPreservesMinutesAcrossMidnight() {
        val lateResult = result.copy(
            advice = result.advice.copy(bestFishingTime = "2026-12-03T23:38"),
        )

        assertEquals(
            "The best fishing window is between 11:38 PM and 1:38 AM. " +
                "The fishing score is 82 out of 100. " +
                "Winds remain light and the tide is rising.",
            FishingVoiceResponder.responseText(FishingTimeQuery("Mission Bay"), lateResult),
        )
    }
}
