package com.coleywilladsen.fishfinderauto.domain

import com.coleywilladsen.fishfinderauto.repository.FishingConditionsRepository
import javax.inject.Inject

class GetFishingConditionsUseCase @Inject constructor(
    private val repository: FishingConditionsRepository,
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): FishingConditions =
        repository.getConditions(latitude, longitude)
}
