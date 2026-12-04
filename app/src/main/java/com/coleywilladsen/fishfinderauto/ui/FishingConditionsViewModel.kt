package com.coleywilladsen.fishfinderauto.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coleywilladsen.fishfinderauto.domain.GetFishingAdviceUseCase
import com.coleywilladsen.fishfinderauto.domain.GetFishingConditionsUseCase
import com.coleywilladsen.fishfinderauto.domain.FishingLocationClassifier
import com.coleywilladsen.fishfinderauto.domain.FishingLocationType
import com.coleywilladsen.fishfinderauto.services.LocationResolverService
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
    private val getFishingAdvice: GetFishingAdviceUseCase,
    private val locationClassifier: FishingLocationClassifier,
    private val locationResolver: LocationResolverService,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FishingConditionsUiState())
    val uiState = _uiState.asStateFlow()

    fun updateLocationName(value: String) {
        _uiState.update { it.copy(locationName = value, errorMessage = null) }
    }

    fun loadConditions() {
        val locationName = _uiState.value.locationName.trim()
        if (locationName.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Enter the fishing spot name (for example, Lake Murray).")
            }
            return
        }
        val locationType = locationClassifier.classify(locationName)

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    conditions = null,
                    locationType = locationType,
                    fishingScore = null,
                    fishingAdvice = null,
                    errorMessage = null,
                )
            }
            try {
                val location = locationResolver.resolveLocation(locationName)
                val conditions = if (locationType == FishingLocationType.FRESHWATER) {
                    null
                } else {
                    getFishingConditions(location.latitude, location.longitude)
                }
                _uiState.update { it.copy(conditions = conditions) }
                val adviceResult = getFishingAdvice(
                    location = locationName,
                    latitude = location.latitude,
                    longitude = location.longitude,
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        fishingScore = adviceResult.score,
                        fishingAdvice = adviceResult.advice,
                    )
                }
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
