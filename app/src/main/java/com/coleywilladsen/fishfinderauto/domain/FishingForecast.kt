package com.coleywilladsen.fishfinderauto.domain

data class FishingForecast(
    val hour: String,
    val wind: Double,
    val temp: Double,
    val rain: Double,
    val clouds: Double,
)
