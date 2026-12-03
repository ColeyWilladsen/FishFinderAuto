package com.coleywilladsen.fishfinderauto.data

import com.google.gson.annotations.SerializedName

data class OpenMeteoForecastResponse(
    @SerializedName("hourly") val hourly: HourlyForecast?,
)

data class HourlyForecast(
    @SerializedName("time") val time: List<String>?,
    @SerializedName("temperature_2m") val temperature: List<Double>?,
    @SerializedName("wind_speed_10m") val windSpeed: List<Double>?,
    @SerializedName("precipitation") val precipitation: List<Double>?,
    @SerializedName("cloud_cover") val cloudCover: List<Double>?,
)
