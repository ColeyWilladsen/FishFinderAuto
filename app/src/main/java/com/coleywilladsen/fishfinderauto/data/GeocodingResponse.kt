package com.coleywilladsen.fishfinderauto.data

import com.google.gson.annotations.SerializedName

data class GeocodingResponse(
    @SerializedName("results") val results: List<GeocodingLocation>?,
)

data class GeocodingLocation(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("admin1") val admin1: String?,
    @SerializedName("country_code") val countryCode: String?,
)
