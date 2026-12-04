package com.coleywilladsen.fishfinderauto.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class FishingLocationClassifierTest {
    private val classifier = FishingLocationClassifier()

    @Test
    fun recognizesLakeMurrayAsFreshwater() {
        assertEquals(
            FishingLocationType.FRESHWATER,
            classifier.classify("Lake Murray, San Diego"),
        )
    }

    @Test
    fun recognizesMissionBayAsMarine() {
        assertEquals(
            FishingLocationType.MARINE,
            classifier.classify("Mission Bay, San Diego"),
        )
    }

    @Test
    fun recognizesShelterIslandAsMarine() {
        assertEquals(
            FishingLocationType.MARINE,
            classifier.classify("Shelter Island, California"),
        )
    }

    @Test
    fun leavesUnmarkedPlaceNamesUnknown() {
        assertEquals(
            FishingLocationType.UNKNOWN,
            classifier.classify("San Diego"),
        )
    }
}
