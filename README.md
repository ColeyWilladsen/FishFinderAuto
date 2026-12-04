# FishFinderAuto

An Android fishing-conditions starter app built with Kotlin, Jetpack Compose, and Android Auto.

## Project structure

```text
FishFinderAuto
├── auto
├── data
├── domain
├── network
├── repository
├── services
└── ui
```

The packages live under `app/src/main/java/com/coleywilladsen/fishfinderauto/`. The phone UI uses an MVVM flow to retrieve marine conditions by latitude and longitude from the Open-Meteo Marine API. Temperatures are returned and displayed in Fahrenheit, and hourly forecast wind speed is in mph. `LocationResolverService` resolves spoken place names through Open-Meteo Geocoding, restricts matches to California, and caches successful coordinate lookups in memory for 24 hours. `OpenMeteoRepository` fetches the next eight hourly temperature, wind, precipitation, and cloud-cover forecasts. `NOAARepository` combines nearby CO-OPS tide and water-temperature data with NWS coastal marine forecasts, returning partial results and identifying unavailable sources when NOAA data is missing. `FishingConditionAnalyzer` scores the forecast and marine conditions from 0 to 100 and explains the contributing factors. Retrofit, Gson, Kotlin coroutines, and Hilt are wired into the data path.

Android Auto uses the Car App Library NavigationTemplate and accepts Assistant navigation intents (`androidx.car.app.action.NAVIGATE` with `geo:` data), including destination names and coordinates. `FishingIntentParser` recognizes fish-species and fishing-time questions and extracts their locations. The platform `VoiceInteractionService` and its session service are registered; Android Auto voice requests are handled through the vehicle's Assistant navigation-intent integration. Media playback is not included.

## Build

Open the project in Android Studio and sync Gradle, or run `gradlew.bat assembleDebug` from Windows with JDK 17+ and Android SDK platform 36 installed.

The Android Auto host validator currently allows all hosts for development. Configure a trusted-host allowlist before distributing a production build. Registering the voice interaction service does not make this app the device's default assistant; the user controls that system setting.
