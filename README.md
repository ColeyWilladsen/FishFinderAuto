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

The packages live under `app/src/main/java/com/coleywilladsen/fishfinderauto/`. The phone UI uses an MVVM flow to retrieve marine conditions by latitude and longitude from the Open-Meteo Marine API. Temperatures are returned and displayed in Fahrenheit, and hourly forecast wind speed is in mph. `LocationResolverService` first searches Open-Meteo Geocoding, then falls back to OpenStreetMap Nominatim for landmarks and other points of interest; results are restricted to California and successful lookups are cached in memory for 24 hours. Nominatim requests are rate-limited to one per second. Location query text is sent to Nominatim only when Open-Meteo finds no California match. Location data may include © OpenStreetMap contributors; see https://www.openstreetmap.org/copyright. `OpenMeteoRepository` fetches the next eight hourly temperature, wind, precipitation, and cloud-cover forecasts. `NOAARepository` combines nearby CO-OPS tide and water-temperature data with NWS coastal marine forecasts, returning partial results and identifying unavailable sources when NOAA data is missing. `FishingConditionAnalyzer` scores the forecast and marine conditions from 0 to 100 and explains the contributing factors. Retrofit, Gson, Kotlin coroutines, and Hilt are wired into the data path.

The phone screen accepts a fishing spot name only; `LocationResolverService` resolves it to California coordinates. **Get conditions** fetches weather and requests Gemini advice: likely active species, the best forecast hour, and a spoken explanation returned as structured JSON with a 75-word limit. It uses the Gemini Developer API free tier (`gemini-3.5-flash-lite`). Names containing lake, reservoir, pond, river, stream, or creek are classified as freshwater, which skips marine-only data. Names containing coastal terms such as bay, harbor, island, or pier are classified as marine unless a freshwater term is present. Set `GEMINI_API_KEY=your-key` in user-level Gradle properties (on Windows, `%USERPROFILE%\.gradle\gradle.properties`) or in the build environment; do not put it in project files. The key is included in the built app and can be extracted from its APK, so this direct setup is for local development only and the APK must not be distributed. For production, use a server-side proxy. The Gemini free tier may use submitted prompts to improve Google products, so avoid sending data you do not want processed by Google.

Android Auto uses the Car App Library `SearchTemplate` for in-app fishing questions and a `NavigationTemplate` for spoken advice. Open FishFinderAuto, then submit a question such as “What fish are biting at Mission Bay?” using the car host's search input. The system Assistant may provide voice input for this field; otherwise, use the host keyboard. `FishingIntentParser` recognizes fish-species and fishing-time questions and extracts their locations. Direct, unqualified “Okay Google” questions are handled by Google Assistant/Gemini and cannot be intercepted by this app. The app also accepts supported navigation intents (`androidx.car.app.action.NAVIGATE` with `geo:` data), including destination names and coordinates. Registering `VoiceInteractionService` does not replace the default assistant. Media playback is not included.

## Build

Open the project in Android Studio and sync Gradle, or run `gradlew.bat assembleDebug` from Windows with JDK 17+ and Android SDK platform 36 installed.

The Android Auto host validator currently allows all hosts for development. Configure a trusted-host allowlist before distributing a production build. Registering the voice interaction service does not make this app the device's default assistant; the user controls that system setting.
