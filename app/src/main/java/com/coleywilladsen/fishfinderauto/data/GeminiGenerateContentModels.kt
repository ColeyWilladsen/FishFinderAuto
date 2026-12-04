package com.coleywilladsen.fishfinderauto.data

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

data class GeminiGenerateContentRequest(
    @SerializedName("systemInstruction")
    val systemInstruction: GeminiContent,
    val contents: List<GeminiContent>,
    @SerializedName("generationConfig")
    val generationConfig: GeminiGenerationConfig,
)

data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null,
)

data class GeminiPart(
    val text: String,
)

data class GeminiGenerationConfig(
    @SerializedName("responseMimeType")
    val responseMimeType: String,
    @SerializedName("responseSchema")
    val responseSchema: JsonObject,
    @SerializedName("maxOutputTokens")
    val maxOutputTokens: Int,
)

data class GeminiGenerateContentResponse(
    val candidates: List<GeminiCandidate>?,
    @SerializedName("promptFeedback")
    val promptFeedback: GeminiPromptFeedback?,
)

data class GeminiCandidate(
    val content: GeminiContent?,
    @SerializedName("finishReason")
    val finishReason: String?,
)

data class GeminiPromptFeedback(
    @SerializedName("blockReason")
    val blockReason: String?,
)
