package com.coleywilladsen.fishfinderauto.services

import com.coleywilladsen.fishfinderauto.data.GeminiGenerateContentRequest
import com.coleywilladsen.fishfinderauto.data.GeminiGenerateContentResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface GeminiGenerateContentService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Header("x-goog-api-key") apiKey: String,
        @Body request: GeminiGenerateContentRequest,
    ): GeminiGenerateContentResponse
}
