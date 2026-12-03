package com.coleywilladsen.fishfinderauto.domain

data class FishingConditions(
    val latitude: Double,
    val longitude: Double,
    val observedAt: String,
    val seaSurfaceTemperatureCelsius: Double?,
    val waveHeightMeters: Double?,
    val wavePeriodSeconds: Double?,
)
