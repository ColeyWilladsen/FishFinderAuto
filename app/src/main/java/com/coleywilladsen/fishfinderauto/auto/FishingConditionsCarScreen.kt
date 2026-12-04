package com.coleywilladsen.fishfinderauto.auto

import android.content.Intent
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.MessageInfo
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.car.app.model.SearchTemplate
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class FishingConditionsCarScreen(
    carContext: CarContext,
    intent: Intent,
) : Screen(carContext), DefaultLifecycleObserver {
    private var searchText = ""
    private var responseMessage: String? = null
    private var isLoading = false
    private var responder: FishingVoiceResponder? = null
    private var responseJob: Job? = null

    init {
        lifecycle.addObserver(this)
        updateIntent(intent)
    }

    fun updateIntent(intent: Intent) {
        responseJob?.cancel()
        responseJob = null
        val request = fishingRequest(intent)
        if (request != null) {
            searchText = intent.data?.getQueryParameter("q").orEmpty()
            submitFishingRequest(request)
        } else {
            searchText = intent.data?.getQueryParameter("q").orEmpty()
            responseMessage = coordinateMessage(intent)
            isLoading = false
            invalidate()
        }
    }

    override fun onDestroy(owner: LifecycleOwner) {
        responseJob?.cancel()
        responder?.shutdown()
        responder = null
    }

    override fun onGetTemplate(): Template = responseMessage?.let(::responseTemplate)
        ?: searchTemplate()

    private fun searchTemplate(): SearchTemplate {
        val callback = object : SearchTemplate.SearchCallback {
            override fun onSearchTextChanged(searchText: String) {
                this@FishingConditionsCarScreen.searchText = searchText
            }

            override fun onSearchSubmitted(searchText: String) {
                this@FishingConditionsCarScreen.searchText = searchText
                val request = FishingIntentParser.parse(searchText)
                if (request == null) {
                    responseMessage = "Try asking: What fish are biting at Mission Bay? " +
                        "Or: What is the best time to go fishing at Mission Bay?"
                    isLoading = false
                    invalidate()
                    getVoiceResponder().speak(
                        "Try asking what fish are biting, or the best time to go fishing, at a location.",
                    )
                } else {
                    submitFishingRequest(request)
                }
            }
        }

        val builder = SearchTemplate.Builder(callback)
            .setSearchHint("Ask a fishing question")
            .setShowKeyboardByDefault(false)
            .setLoading(isLoading)
        if (searchText.isNotBlank()) {
            builder.setInitialSearchText(searchText)
        }
        return builder.build()
    }

    private fun responseTemplate(message: String): Template = NavigationTemplate.Builder()
        .setNavigationInfo(MessageInfo.Builder(message).build())
        .setActionStrip(
            ActionStrip.Builder()
                .addAction(
                    Action.Builder()
                        .setTitle("Ask again")
                        .setOnClickListener {
                            searchText = ""
                            responseMessage = null
                            isLoading = false
                            invalidate()
                        }
                        .build(),
                )
                .build(),
        )
        .build()

    private fun submitFishingRequest(request: FishingIntent) {
        responseMessage = null
        isLoading = true
        invalidate()
        responseJob?.cancel()
        responseJob = lifecycleScope.launch {
            try {
                val voiceResponder = getVoiceResponder()
                val response = voiceResponder.respond(request)
                responseMessage = response
                isLoading = false
                invalidate()
                voiceResponder.speak(response)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                responseMessage =
                    "Unable to get fishing advice: ${exception.message ?: "Please try again."}"
                isLoading = false
                invalidate()
                getVoiceResponder().speak("Sorry, I couldn't get fishing advice for ${request.location}.")
            }
        }
    }

    private fun fishingRequest(intent: Intent): FishingIntent? {
        val uri = intent.data
        if ((intent.action != CarContext.ACTION_NAVIGATE &&
                intent.action != Intent.ACTION_VIEW) ||
            uri?.scheme != "geo"
        ) {
            return null
        }

        val query = uri?.getQueryParameter("q")?.takeIf(String::isNotBlank)
        return query?.let(FishingIntentParser::parse)
    }

    private fun coordinateMessage(intent: Intent): String? {
        val uri = intent.data
        if (uri?.scheme != "geo" || uri.getQueryParameter("q") != null) return null

        val coordinates = uri?.schemeSpecificPart
            ?.substringBefore('?')
            ?.split(',')
            ?.mapNotNull(String::toDoubleOrNull)
        if (coordinates?.size == 2 &&
            coordinates[0] in -90.0..90.0 &&
            coordinates[1] in -180.0..180.0
        ) {
            return "Fishing spot: %.4f, %.4f. Check local fishing and road conditions before setting off."
                .format(coordinates[0], coordinates[1])
        }

        return null
    }

    private fun getVoiceResponder(): FishingVoiceResponder =
        responder ?: FishingVoiceResponder.create(carContext).also { responder = it }
}
