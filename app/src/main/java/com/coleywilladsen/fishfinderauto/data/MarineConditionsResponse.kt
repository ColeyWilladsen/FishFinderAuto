package com.coleywilladsen.fishfinderauto.data

import com.google.gson.annotations.SerializedName

data class MarineConditionsResponse(
    @SerializedName("current") val current: CurrentMarineConditions?,
) {
    data class CurrentMarineConditions(
        @SerializedName("time") val time: String?,
        @SerializedName("sea_surface_temperature") val seaSurfaceTemperatureFahrenheit: Double?,
        @SerializedName("wave_height") val waveHeightMeters: Double?,
        @SerializedName("wave_period") val wavePeriodSeconds: Double?,
    )
}
