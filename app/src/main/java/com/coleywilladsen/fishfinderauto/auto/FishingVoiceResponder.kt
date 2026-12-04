package com.coleywilladsen.fishfinderauto.auto

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.coleywilladsen.fishfinderauto.domain.FishingAdviceResult
import com.coleywilladsen.fishfinderauto.domain.GetFishingAdviceUseCase
import com.coleywilladsen.fishfinderauto.services.LocationResolverService
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class FishingVoiceResponder private constructor(
    context: Context,
    private val locationResolver: LocationResolverService,
    private val getFishingAdvice: GetFishingAdviceUseCase,
) {
    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private var pendingSpeech: String? = null

    init {
        textToSpeech = TextToSpeech(context.applicationContext) { status ->
            if (status != TextToSpeech.SUCCESS) {
                Log.e(TAG, "Text-to-speech initialization failed with status $status.")
                return@TextToSpeech
            }

            val languageStatus = textToSpeech?.setLanguage(Locale.US) ?: TextToSpeech.ERROR
            if (languageStatus < TextToSpeech.LANG_AVAILABLE) {
                Log.e(TAG, "Text-to-speech does not support US English (status $languageStatus).")
                return@TextToSpeech
            }

            isReady = true
            pendingSpeech?.let { speech ->
                pendingSpeech = null
                speakNow(speech)
            }
        }
    }

    suspend fun respond(query: FishingIntent): String {
        val location = locationResolver.resolveLocation(query.location)
        val adviceResult = getFishingAdvice(
            location = query.location,
            latitude = location.latitude,
            longitude = location.longitude,
        )
        return responseText(query, adviceResult)
    }

    fun speak(text: String) {
        if (isReady) {
            speakNow(text)
        } else {
            pendingSpeech = text
        }
    }

    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isReady = false
        pendingSpeech = null
    }

    private fun speakNow(text: String) {
        val status = textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
        if (status == TextToSpeech.ERROR) {
            Log.e(TAG, "Text-to-speech could not start the response.")
        }
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun locationResolverService(): LocationResolverService
        fun getFishingAdviceUseCase(): GetFishingAdviceUseCase
    }

    companion object Constants {
        private const val TAG = "FishingVoiceResponder"
        private const val UTTERANCE_ID = "fishing-advice"
        private const val FISHING_WINDOW_HOURS = 2L
        private val SPEECH_TIME_WITH_MINUTES = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
        private val SPEECH_TIME_ON_HOUR = DateTimeFormatter.ofPattern("h a", Locale.US)

        fun create(context: Context): FishingVoiceResponder {
            val dependencies = EntryPointAccessors.fromApplication(
                context.applicationContext,
                Dependencies::class.java,
            )
            return FishingVoiceResponder(
                context = context,
                locationResolver = dependencies.locationResolverService(),
                getFishingAdvice = dependencies.getFishingAdviceUseCase(),
            )
        }

        internal fun responseText(
            query: FishingIntent,
            result: FishingAdviceResult,
        ): String {
            val advice = result.advice
            val selectedTime = LocalDateTime.parse(advice.bestFishingTime)
            return when (query) {
                is FishSpeciesQuery -> listOf(
                    "Gemini fishing advice.",
                    "Fishing score: ${result.score.score} out of 100.",
                    result.score.explanation,
                    "Likely active: ${advice.likelyActiveSpecies.joinToString()}.",
                    "Best time: ${formatTime(selectedTime)}.",
                    advice.spokenExplanation,
                ).joinToString(" ")

                is FishingTimeQuery -> {
                    val windowEnd = selectedTime.plusHours(FISHING_WINDOW_HOURS)
                    "The best fishing window is between ${formatTime(selectedTime)} and " +
                        "${formatTime(windowEnd)}. The fishing score is " +
                        "${result.score.score} out of 100. ${advice.spokenExplanation}"
                }
            }
        }

        private fun formatTime(time: LocalDateTime): String =
            time.format(if (time.minute == 0) SPEECH_TIME_ON_HOUR else SPEECH_TIME_WITH_MINUTES)
    }
}
