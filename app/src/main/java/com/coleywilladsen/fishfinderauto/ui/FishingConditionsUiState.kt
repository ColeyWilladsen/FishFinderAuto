package com.coleywilladsen.fishfinderauto.ui

import com.coleywilladsen.fishfinderauto.domain.FishingConditions

data class FishingConditionsUiState(
    val latitude: String = "",
    val longitude: String = "",
    val isLoading: Boolean = false,
    val conditions: FishingConditions? = null,
    val errorMessage: String? = null,
)
