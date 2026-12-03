package com.coleywilladsen.fishfinderauto.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coleywilladsen.fishfinderauto.domain.GetFishingConditionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class FishingConditionsViewModel @Inject constructor(
    private val getFishingConditions: GetFishingConditionsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FishingConditionsUiState())
    val uiState = _uiState.asStateFlow()

    fun updateLatitude(value: String) {
        _uiState.update { it.copy(latitude = value, errorMessage = null) }
    }

    fun updateLongitude(value: String) {
        _uiState.update { it.copy(longitude = value, errorMessage = null) }
    }

    fun loadConditions() {
        val latitude = _uiState.value.latitude.toDoubleOrNull()
        val longitude = _uiState.value.longitude.toDoubleOrNull()
        if (latitude == null || latitude !in -90.0..90.0 ||
            longitude == null || longitude !in -180.0..180.0
        ) {
            _uiState.update {
                it.copy(errorMessage = "Enter a valid latitude (-90 to 90) and longitude (-180 to 180).")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val conditions = getFishingConditions(latitude, longitude)
                _uiState.update { it.copy(isLoading = false, conditions = conditions) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load marine conditions.",
                    )
                }
            }
        }
    }
}
