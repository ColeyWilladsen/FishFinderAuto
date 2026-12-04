package com.coleywilladsen.fishfinderauto.repository

import com.coleywilladsen.fishfinderauto.domain.FishingConditions
import com.coleywilladsen.fishfinderauto.services.MarineConditionsService
import javax.inject.Inject

class FishingConditionsRepositoryImpl @Inject constructor(
    private val service: MarineConditionsService,
) : FishingConditionsRepository {
    override suspend fun getConditions(latitude: Double, longitude: Double): FishingConditions {
        val current = service.getCurrentConditions(latitude, longitude).current
            ?: error("Marine conditions were not included in the response.")

        return FishingConditions(
            latitude = latitude,
            longitude = longitude,
            observedAt = current.time.orEmpty(),
            seaSurfaceTemperatureFahrenheit = current.seaSurfaceTemperatureFahrenheit,
            waveHeightMeters = current.waveHeightMeters,
            wavePeriodSeconds = current.wavePeriodSeconds,
        )
    }
}
