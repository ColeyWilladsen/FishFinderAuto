package com.coleywilladsen.fishfinderauto.domain

data class FishingConditions(
    val latitude: Double,
    val longitude: Double,
    val observedAt: String,
    val seaSurfaceTemperatureFahrenheit: Double?,
    val waveHeightMeters: Double?,
    val wavePeriodSeconds: Double?,
)
