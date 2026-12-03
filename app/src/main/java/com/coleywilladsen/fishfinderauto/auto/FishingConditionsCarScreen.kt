package com.coleywilladsen.fishfinderauto.auto

import androidx.car.app.Screen
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template

class FishingConditionsCarScreen(carContext: androidx.car.app.CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template = MessageTemplate.Builder(
        "For a safer, distraction-free drive, enter a fishing spot on your phone before setting off.",
    )
        .setTitle("FishFinderAuto")
        .build()
}
