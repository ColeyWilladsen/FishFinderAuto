package com.coleywilladsen.fishfinderauto.auto

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

class FishFinderCarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = object : Session() {
        private var conditionsScreen: FishingConditionsCarScreen? = null

        override fun onCreateScreen(intent: Intent): FishingConditionsCarScreen =
            FishingConditionsCarScreen(carContext, intent).also { conditionsScreen = it }

        override fun onNewIntent(intent: Intent) {
            conditionsScreen?.updateIntent(intent)
        }
    }
}
