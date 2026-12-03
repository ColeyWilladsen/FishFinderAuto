package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.NwsMarineProductResponse
import com.coleywilladsen.fishfinderauto.data.NwsPointResponse
import com.coleywilladsen.fishfinderauto.data.NwsProductsResponse
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface NwsMarineForecastService {
    @Headers(
        "User-Agent: FishFinderAuto/1.0 (https://github.com/ColeyWilladsen/FishFinderAuto)",
    )
    @GET("points/{latitude},{longitude}")
    suspend fun getPoint(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
    ): NwsPointResponse

    @Headers(
        "User-Agent: FishFinderAuto/1.0 (https://github.com/ColeyWilladsen/FishFinderAuto)",
    )
    @GET("products/types/CWF/locations/{office}")
    suspend fun getCoastalWaterForecasts(
        @Path("office") office: String,
    ): NwsProductsResponse

    @Headers(
        "User-Agent: FishFinderAuto/1.0 (https://github.com/ColeyWilladsen/FishFinderAuto)",
    )
    @GET("products/{id}")
    suspend fun getMarineProduct(
        @Path("id") id: String,
    ): NwsMarineProductResponse
}
