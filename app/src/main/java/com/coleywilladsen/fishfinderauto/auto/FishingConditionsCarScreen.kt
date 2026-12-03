package com.coleywilladsen.fishfinderauto.auto

import android.content.Intent
import android.net.Uri
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.navigation.model.MessageInfo
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.car.app.model.Template

class FishingConditionsCarScreen(
    carContext: CarContext,
    intent: Intent,
) : Screen(carContext) {
    private var message = messageFor(intent)

    fun updateIntent(intent: Intent) {
        message = messageFor(intent)
        invalidate()
    }

    override fun onGetTemplate(): Template = NavigationTemplate.Builder()
        .setNavigationInfo(MessageInfo.Builder(message).build())
        .setActionStrip(
            ActionStrip.Builder()
                .addAction(
                    Action.Builder()
                        .setTitle("Done")
                        .setOnClickListener { carContext.finishCarApp() }
                        .build(),
                )
                .build(),
        )
        .build()

    private fun messageFor(intent: Intent): String {
        val uri = intent.data
        if ((intent.action != CarContext.ACTION_NAVIGATE &&
                intent.action != Intent.ACTION_VIEW) ||
            uri?.scheme != "geo"
        ) {
            return "Use your voice assistant to ask for a fishing spot, or enter coordinates on your phone before driving."
        }

        val query = uri?.getQueryParameter("q")?.takeIf(String::isNotBlank)
        if (query != null) {
            when (val fishingIntent = FishingIntentParser.parse(query)) {
                is FishSpeciesQuery ->
                    return "Fish species query for ${fishingIntent.location}."

                is FishingTimeQuery ->
                    return "Best fishing time query for ${fishingIntent.location}."

                null -> Unit
            }
            return "Voice request: $query. Check local fishing and road conditions before setting off."
        }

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

        return "A voice request was received. Enter a fishing spot on your phone before driving."
    }
}
