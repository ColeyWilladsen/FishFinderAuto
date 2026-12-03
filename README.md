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

The packages live under `app/src/main/java/com/coleywilladsen/fishfinderauto/`. The phone UI uses an MVVM flow to retrieve marine conditions by latitude and longitude from the Open-Meteo Marine API. Retrofit, Gson, Kotlin coroutines, and Hilt are wired into the data path. The Android Auto service provides a driving-safe screen directing users to set up a fishing spot on their phone before driving.

## Build

Open the project in Android Studio and sync Gradle, or run `gradlew.bat assembleDebug` from Windows with JDK 17+ and Android SDK platform 36 installed.

The Android Auto host validator currently allows all hosts for development. Configure a trusted-host allowlist before distributing a production build.
