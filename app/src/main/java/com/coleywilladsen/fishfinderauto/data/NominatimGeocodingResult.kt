package com.coleywilladsen.fishfinderauto.data

import com.google.gson.annotations.SerializedName

data class NominatimGeocodingResult(
    @SerializedName("lat") val latitude: String?,
    @SerializedName("lon") val longitude: String?,
    @SerializedName("address") val address: NominatimAddress?,
)

data class NominatimAddress(
    @SerializedName("state") val state: String?,
    @SerializedName("country_code") val countryCode: String?,
)
