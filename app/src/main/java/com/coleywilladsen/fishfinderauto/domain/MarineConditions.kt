package com.coleywilladsen.fishfinderauto.domain

data class MarineConditions(
    val tideState: String?,
    val waterTemp: Double?,
    val waveHeight: Double?,
    val marineForecast: String?,
    val unavailableSources: Set<MarineDataSource> = emptySet(),
)

enum class MarineDataSource {
    TIDES,
    WATER_TEMPERATURE,
    WAVE_HEIGHT,
    MARINE_FORECAST,
}
