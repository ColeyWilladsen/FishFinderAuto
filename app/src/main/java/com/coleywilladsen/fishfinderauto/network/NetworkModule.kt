package com.coleywilladsen.fishfinderauto.network

import com.coleywilladsen.fishfinderauto.BuildConfig
import com.coleywilladsen.fishfinderauto.services.GeminiGenerateContentService
import com.coleywilladsen.fishfinderauto.services.MarineConditionsService
import com.coleywilladsen.fishfinderauto.services.NominatimGeocodingService
import com.coleywilladsen.fishfinderauto.services.NoaaCoopsDataService
import com.coleywilladsen.fishfinderauto.services.NoaaCoopsMetadataService
import com.coleywilladsen.fishfinderauto.services.NwsMarineForecastService
import com.coleywilladsen.fishfinderauto.services.OpenMeteoForecastService
import com.coleywilladsen.fishfinderauto.services.OpenMeteoGeocodingService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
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
    fun provideGeminiGenerateContentService(gson: Gson): GeminiGenerateContentService =
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(GeminiGenerateContentService::class.java)

    @Provides
    @Named("geminiApiKey")
    fun provideGeminiApiKey(): String = BuildConfig.GEMINI_API_KEY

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
    fun provideNominatimGeocodingService(gson: Gson): NominatimGeocodingService =
        Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(NominatimGeocodingService::class.java)

    @Provides
    @Singleton
    fun provideOpenMeteoForecastService(
        gson: Gson,
    ): OpenMeteoForecastService = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(OpenMeteoForecastService::class.java)

    @Provides
    @Singleton
    fun provideNoaaCoopsMetadataService(gson: Gson): NoaaCoopsMetadataService = Retrofit.Builder()
        .baseUrl("https://api.tidesandcurrents.noaa.gov/mdapi/prod/webapi/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(NoaaCoopsMetadataService::class.java)

    @Provides
    @Singleton
    fun provideNoaaCoopsDataService(gson: Gson): NoaaCoopsDataService = Retrofit.Builder()
        .baseUrl("https://api.tidesandcurrents.noaa.gov/api/prod/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(NoaaCoopsDataService::class.java)

    @Provides
    @Singleton
    fun provideNwsMarineForecastService(gson: Gson): NwsMarineForecastService =
        Retrofit.Builder()
            .baseUrl("https://api.weather.gov/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(NwsMarineForecastService::class.java)
}
