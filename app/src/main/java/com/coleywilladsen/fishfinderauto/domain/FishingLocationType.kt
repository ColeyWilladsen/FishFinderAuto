package com.coleywilladsen.fishfinderauto.domain

import javax.inject.Inject

enum class FishingLocationType {
    FRESHWATER,
    MARINE,
    UNKNOWN,
}

class FishingLocationClassifier @Inject constructor() {
    fun classify(locationName: String): FishingLocationType = when {
        FRESHWATER_TERMS.containsMatchIn(locationName) -> FishingLocationType.FRESHWATER
        MARINE_TERMS.containsMatchIn(locationName) -> FishingLocationType.MARINE
        else -> FishingLocationType.UNKNOWN
    }

    private companion object {
        val FRESHWATER_TERMS = Regex(
            """\b(lake|reservoir|pond|river|stream|creek)\b""",
            RegexOption.IGNORE_CASE,
        )
        val MARINE_TERMS = Regex(
            """\b(bay|harbor|harbour|ocean|sea|coast|beach|cove|marina|pier|inlet|shore|island)\b""",
            RegexOption.IGNORE_CASE,
        )
    }
}
