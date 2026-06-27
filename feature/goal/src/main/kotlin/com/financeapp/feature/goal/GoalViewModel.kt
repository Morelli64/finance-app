package com.financeapp.feature.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Goal
import com.financeapp.domain.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

data class GoalCreateUiState(
    val name: String = "",
    val description: String = "",
    val targetAmountText: String = "",
    val selectedType: Goal.GoalType = Goal.GoalType.SAVINGS,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false
)

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalCreateUiState())
    val uiState: StateFlow<GoalCreateUiState> = _uiState.asStateFlow()

    fun setName(value: String) {
        _uiState.value = _uiState.value.copy(name = value, error = null)
    }

    fun setDescription(value: String) {
        _uiState.value = _uiState.value.copy(description = value)
    }

    fun setTargetAmount(value: String) {
        _uiState.value = _uiState.value.copy(targetAmountText = value, error = null)
    }

    fun setType(type: Goal.GoalType) {
        _uiState.value = _uiState.value.copy(selectedType = type)
    }

    fun save() {
        val state = _uiState.value

        if (state.name.isBlank()) {
            _uiState.value = state.copy(error = "Nome é obrigatório")
            return
        }
        if (state.targetAmountText.isBlank()) {
            _uiState.value = state.copy(error = "Valor alvo é obrigatório")
            return
        }

        val targetAmount = try {
            val sanitized = state.targetAmountText.replace(".", "").replace(",", ".")
            Money.fromString(sanitized)
        } catch (e: Exception) {
            _uiState.value = state.copy(error = "Valor inválido")
            return
        }

        _uiState.value = state.copy(isSaving = true, error = null)

        viewModelScope.launch {
            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val goal = Goal(
                name = state.name,
                description = state.description,
                targetAmount = targetAmount,
                currentAmount = Money.ZERO,
                targetDate = null,
                accountId = null,
                type = state.selectedType,
                icon = "savings",
                color = 0xFF9C27B0.toInt(),
                isActive = true,
                isCompleted = false,
                completedAt = null,
                createdAt = now,
                updatedAt = now
            )

            when (val result = goalRepository.insert(goal)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
                }
                is Result.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = result.error.message ?: "Erro ao salvar meta"
                    )
                }
            }
        }
    }
}
