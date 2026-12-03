package com.coleywilladsen.fishfinderauto.auto

sealed interface FishingIntent {
    val location: String
}

data class FishSpeciesQuery(override val location: String) : FishingIntent

data class FishingTimeQuery(override val location: String) : FishingIntent

object FishingIntentParser {
    private val fishSpeciesPattern =
        Regex("^what\\s+fish\\s+are\\s+biting\\s+at\\s+(.+?)\\s*[.!?]*$", RegexOption.IGNORE_CASE)
    private val fishingTimePattern =
        Regex("^what\\s+is\\s+the\\s+best\\s+time\\s+to\\s+go\\s+fishing\\s+at\\s+(.+?)\\s*[.!?]*$", RegexOption.IGNORE_CASE)

    fun parse(phrase: String): FishingIntent? {
        val normalizedPhrase = phrase.trim().replace(Regex("\\s+"), " ")
        val location = fishSpeciesPattern.matchEntire(normalizedPhrase)
            ?.groupValues
            ?.get(1)
            ?.trim()
            ?.takeIf(String::isNotEmpty)
        if (location != null) return FishSpeciesQuery(location)

        val fishingTimeLocation = fishingTimePattern.matchEntire(normalizedPhrase)
            ?.groupValues
            ?.get(1)
            ?.trim()
            ?.takeIf(String::isNotEmpty)
        return fishingTimeLocation?.let(::FishingTimeQuery)
    }
}
