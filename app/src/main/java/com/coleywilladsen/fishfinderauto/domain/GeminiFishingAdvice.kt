package com.coleywilladsen.fishfinderauto.domain

data class GeminiFishingAdvice(
    val likelyActiveSpecies: List<String>,
    val bestFishingTime: String,
    val spokenExplanation: String,
)
