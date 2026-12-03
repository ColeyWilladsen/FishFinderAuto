package com.coleywilladsen.fishfinderauto.repository

import com.coleywilladsen.fishfinderauto.domain.FishingConditions

interface FishingConditionsRepository {
    suspend fun getConditions(latitude: Double, longitude: Double): FishingConditions
}
