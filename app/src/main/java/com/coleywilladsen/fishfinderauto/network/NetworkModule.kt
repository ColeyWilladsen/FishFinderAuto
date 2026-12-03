package com.coleywilladsen.fishfinderauto.network

import com.coleywilladsen.fishfinderauto.services.MarineConditionsService
import com.coleywilladsen.fishfinderauto.services.OpenMeteoForecastService
import com.coleywilladsen.fishfinderauto.services.OpenMeteoGeocodingService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideRetrofit(gson: Gson): Retrofit = Retrofit.Builder()
        .baseUrl("https://marine-api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides
    @Singleton
    fun provideMarineConditionsService(retrofit: Retrofit): MarineConditionsService =
        retrofit.create(MarineConditionsService::class.java)

    @Provides
    @Singleton
    fun provideOpenMeteoGeocodingService(
        gson: Gson,
    ): OpenMeteoGeocodingService = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(OpenMeteoGeocodingService::class.java)

    @Provides
    @Singleton
    fun provideOpenMeteoForecastService(
        gson: Gson,
    ): OpenMeteoForecastService = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(OpenMeteoForecastService::class.java)
}
