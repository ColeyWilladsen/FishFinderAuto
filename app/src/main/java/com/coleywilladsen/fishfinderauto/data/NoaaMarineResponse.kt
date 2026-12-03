package com.coleywilladsen.fishfinderauto.data

import com.google.gson.annotations.SerializedName

data class NoaaStationsResponse(
    @SerializedName("stations") val stations: List<NoaaStation>?,
)

data class NoaaStation(
    @SerializedName("id") val id: String?,
    @SerializedName("lat") val latitude: Double?,
    @SerializedName("lng") val longitude: Double?,
)

data class NoaaTidePredictionsResponse(
    @SerializedName("predictions") val predictions: List<NoaaTidePrediction>?,
)

data class NoaaTidePrediction(
    @SerializedName("t") val time: String?,
    @SerializedName("type") val type: String?,
)

data class NoaaWaterTemperatureResponse(
    @SerializedName("data") val data: List<NoaaWaterTemperature>?,
)

data class NoaaWaterTemperature(
    @SerializedName("v") val value: String?,
)

data class NwsPointResponse(
    @SerializedName("properties") val properties: NwsPointProperties?,
)

data class NwsPointProperties(
    @SerializedName("cwa") val office: String?,
    @SerializedName("forecastZone") val forecastZone: String?,
)

data class NwsProductsResponse(
    @SerializedName("@graph") val products: List<NwsProductMetadata>?,
)

data class NwsProductMetadata(
    @SerializedName("id") val id: String?,
)

data class NwsMarineProductResponse(
    @SerializedName("productText") val productText: String?,
)
