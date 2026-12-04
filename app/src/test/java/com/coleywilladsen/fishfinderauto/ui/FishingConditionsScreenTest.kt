package com.coleywilladsen.fishfinderauto.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FishingConditionsScreenTest {
    @Test
    fun formatBestFishingTime_usesSimpleTwelveHourTime() {
        assertEquals("5:38PM", formatBestFishingTime("2026-12-03T17:38"))
        assertEquals("12:05AM", formatBestFishingTime("2026-12-03T00:05"))
        assertEquals("12:00PM", formatBestFishingTime("2026-12-03T12:00"))
    }
}
