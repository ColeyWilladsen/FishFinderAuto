package com.coleywilladsen.fishfinderauto.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.coleywilladsen.fishfinderauto.domain.FishingConditions
import com.coleywilladsen.fishfinderauto.domain.FishingLocationType
import com.coleywilladsen.fishfinderauto.domain.FishingScore
import com.coleywilladsen.fishfinderauto.domain.GeminiFishingAdvice
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val fishingTimeFormatter = DateTimeFormatter.ofPattern("h:mma", Locale.US)

internal fun formatBestFishingTime(forecastTime: String): String =
    LocalDateTime.parse(forecastTime).format(fishingTimeFormatter)

@Composable
fun FishingConditionsScreen(
    viewModel: FishingConditionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("FishFinderAuto", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Check weather and get a forecast-based fishing recommendation for your spot.",
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedTextField(
                value = state.locationName,
                onValueChange = viewModel::updateLocationName,
                label = { Text("Fishing spot") },
                placeholder = { Text("e.g. Lake Murray, San Diego") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Location data may include © OpenStreetMap contributors (openstreetmap.org/copyright).",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(
                onClick = viewModel::loadConditions,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Get conditions")
            }
            if (state.isLoading) {
                CircularProgressIndicator()
            }
            if (state.locationType == FishingLocationType.FRESHWATER) {
                Text("Freshwater spot detected; marine tide and surf data are skipped.")
            }
            state.errorMessage?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
            }
            state.conditions?.let { conditions ->
                Spacer(modifier = Modifier.height(8.dp))
                ConditionsSummary(conditions, state.locationName)
            }
            val fishingScore = state.fishingScore
            val fishingAdvice = state.fishingAdvice
            if (fishingScore != null && fishingAdvice != null) {
                FishingAdviceSummary(
                    score = fishingScore,
                    advice = fishingAdvice,
                )
            }
        }
    }
}

@Composable
private fun FishingAdviceSummary(
    score: FishingScore,
    advice: GeminiFishingAdvice,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Gemini fishing advice", style = MaterialTheme.typography.titleLarge)
        Text("Fishing score: ${score.score}/100", style = MaterialTheme.typography.titleMedium)
        Text(score.explanation)
        Text("Likely active: ${advice.likelyActiveSpecies.joinToString()}")
        Text("Best time: ${formatBestFishingTime(advice.bestFishingTime)}")
        Text(advice.spokenExplanation)
    }
}

@Composable
private fun ConditionsSummary(conditions: FishingConditions, locationName: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Current marine conditions", style = MaterialTheme.typography.titleLarge)
        Text("Location: $locationName")
        Text("Sea temperature: ${conditions.seaSurfaceTemperatureFahrenheit?.let { "%.1f °F".format(it) } ?: "Unavailable"}")
        Text("Wave height: ${conditions.waveHeightMeters?.let { "%.1f m".format(it) } ?: "Unavailable"}")
        Text("Wave period: ${conditions.wavePeriodSeconds?.let { "%.0f s".format(it) } ?: "Unavailable"}")
        if (conditions.observedAt.isNotBlank()) {
            Text("Updated: ${conditions.observedAt}", style = MaterialTheme.typography.bodySmall)
        }
        Text(
            "Marine forecasts are informational and may not reflect local fishing or safety conditions.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
