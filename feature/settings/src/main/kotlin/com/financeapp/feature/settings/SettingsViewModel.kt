package com.financeapp.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financeapp.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val defaultCurrency: String = "BRL",
    val isLoading: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val result = settingsRepository.getSettings()
            result.fold(
                onSuccess = { settings ->
                    _uiState.value = SettingsUiState(
                        defaultCurrency = settings.defaultCurrency,
                        isLoading = false
                    )
                },
                onFailure = {
                    _uiState.value = SettingsUiState(isLoading = false)
                }
            )
        }
    }

    fun setCurrency(currencyCode: String) {
        viewModelScope.launch {
            val current = settingsRepository.getSettings().fold(
                onSuccess = { it },
                onFailure = { SettingsRepository.AppSettings() }
            )
            settingsRepository.updateSettings(current.copy(defaultCurrency = currencyCode))
            _uiState.value = _uiState.value.copy(defaultCurrency = currencyCode)
        }
    }
}
