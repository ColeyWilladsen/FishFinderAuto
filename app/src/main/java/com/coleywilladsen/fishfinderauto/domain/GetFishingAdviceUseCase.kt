package com.coleywilladsen.fishfinderauto.domain

import com.coleywilladsen.fishfinderauto.repository.NOAARepository
import com.coleywilladsen.fishfinderauto.repository.OpenMeteoRepository
import com.coleywilladsen.fishfinderauto.services.GeminiFishingAdvisor
import javax.inject.Inject

data class FishingAdviceResult(
    val score: FishingScore,
    val advice: GeminiFishingAdvice,
    val locationType: FishingLocationType,
)

class GetFishingAdviceUseCase @Inject constructor(
    private val openMeteoRepository: OpenMeteoRepository,
    private val noaaRepository: NOAARepository,
    private val analyzer: FishingConditionAnalyzer,
    private val locationClassifier: FishingLocationClassifier,
    private val geminiFishingAdvisor: GeminiFishingAdvisor,
) {
    suspend operator fun invoke(
        location: String,
        latitude: Double,
        longitude: Double,
    ): FishingAdviceResult {
        val forecast = openMeteoRepository.getNextEightHoursForecast(latitude, longitude)
        val locationType = locationClassifier.classify(location)
        val marineConditions = if (locationType == FishingLocationType.FRESHWATER) {
            MarineConditions(
                tideState = null,
                waterTemp = null,
                waveHeight = null,
                marineForecast = null,
            )
        } else {
            noaaRepository.getMarineConditions(latitude, longitude)
        }
        val score = analyzer.analyze(forecast, marineConditions, locationType)
        val advice = geminiFishingAdvisor.advise(
            location = location,
            locationType = locationType,
            weatherForecast = forecast,
            marineConditions = marineConditions,
            fishingScore = score,
        )
        return FishingAdviceResult(score, advice, locationType)
    }
}
