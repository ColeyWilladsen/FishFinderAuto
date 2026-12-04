package com.coleywilladsen.fishfinderauto.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.coleywilladsen.fishfinderauto.domain.FishingConditions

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
                "Check current sea temperature and wave conditions for a fishing spot.",
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedTextField(
                value = state.latitude,
                onValueChange = viewModel::updateLatitude,
                label = { Text("Latitude") },
                placeholder = { Text("e.g. 47.6062") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.longitude,
                onValueChange = viewModel::updateLongitude,
                label = { Text("Longitude") },
                placeholder = { Text("e.g. -122.3321") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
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
            state.errorMessage?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
            }
            state.conditions?.let { conditions ->
                Spacer(modifier = Modifier.height(8.dp))
                ConditionsSummary(conditions)
            }
        }
    }
}

@Composable
private fun ConditionsSummary(conditions: FishingConditions) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Current marine conditions", style = MaterialTheme.typography.titleLarge)
        Text("Location: ${"%.4f".format(conditions.latitude)}, ${"%.4f".format(conditions.longitude)}")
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
