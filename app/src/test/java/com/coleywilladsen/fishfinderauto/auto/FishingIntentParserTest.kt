package com.coleywilladsen.fishfinderauto.auto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FishingIntentParserTest {
    @Test
    fun parsesFishSpeciesQueryAndLocation() {
        assertEquals(
            FishSpeciesQuery("San Diego Harbor"),
            FishingIntentParser.parse("What fish are biting at San Diego Harbor"),
        )
    }

    @Test
    fun parsesFishingTimeQueryIgnoringCaseAndPunctuation() {
        assertEquals(
            FishingTimeQuery("Lake Tahoe"),
            FishingIntentParser.parse("WHAT IS THE BEST TIME TO GO FISHING AT Lake Tahoe?"),
        )
    }

    @Test
    fun returnsNullForUnsupportedOrMissingLocation() {
        assertNull(FishingIntentParser.parse("What fish are biting at"))
        assertNull(FishingIntentParser.parse("Find fishing spots near San Diego"))
    }
}
