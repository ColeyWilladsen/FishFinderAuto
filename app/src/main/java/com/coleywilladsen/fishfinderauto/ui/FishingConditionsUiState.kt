package com.coleywilladsen.fishfinderauto.ui

import com.coleywilladsen.fishfinderauto.domain.FishingConditions
import com.coleywilladsen.fishfinderauto.domain.FishingLocationType
import com.coleywilladsen.fishfinderauto.domain.FishingScore
import com.coleywilladsen.fishfinderauto.domain.GeminiFishingAdvice

data class FishingConditionsUiState(
    val locationName: String = "",
    val isLoading: Boolean = false,
    val conditions: FishingConditions? = null,
    val locationType: FishingLocationType? = null,
    val fishingScore: FishingScore? = null,
    val fishingAdvice: GeminiFishingAdvice? = null,
    val errorMessage: String? = null,
)
