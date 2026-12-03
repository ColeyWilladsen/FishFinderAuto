package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.NoaaStationsResponse
import com.coleywilladsen.fishfinderauto.data.NoaaTidePredictionsResponse
import com.coleywilladsen.fishfinderauto.data.NoaaWaterTemperatureResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NoaaCoopsMetadataService {
    @GET("stations.json")
    suspend fun getWaterLevelStations(
        @Query("type") type: String = "waterlevels",
    ): NoaaStationsResponse
}

interface NoaaCoopsDataService {
    @GET("datagetter")
    suspend fun getTidePredictions(
        @Query("product") product: String,
        @Query("station") station: String,
        @Query("begin_date") beginDate: String,
        @Query("range") rangeHours: Int,
        @Query("datum") datum: String,
        @Query("time_zone") timeZone: String,
        @Query("units") units: String,
        @Query("interval") interval: String,
        @Query("format") format: String,
    ): NoaaTidePredictionsResponse

    @GET("datagetter")
    suspend fun getLatestWaterTemperature(
        @Query("product") product: String,
        @Query("station") station: String,
        @Query("date") date: String,
        @Query("time_zone") timeZone: String,
        @Query("units") units: String,
        @Query("format") format: String,
    ): NoaaWaterTemperatureResponse
}
